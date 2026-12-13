package dev.daji.designkit

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.daji.designkit.catalog.CatalogDetailContent
import dev.daji.designkit.catalog.CatalogPagerScreen
import dev.daji.designkit.catalog.CatalogScreen
import dev.daji.designkit.catalog.dkCatalogEntry
import dev.daji.designkit.core.theme.DkColorMode
import dev.daji.designkit.core.theme.DkPaletteStyle
import dev.daji.designkit.core.theme.DkTheme
import dev.daji.designkit.core.theme.DkThemeConfig
import dev.daji.designkit.core.theme.DkUiMode
import dev.daji.designkit.core.theme.FallbackSeedColor
import dev.daji.designkit.navigation.DkRoute
import dev.daji.designkit.navigation.DkScrollPositions
import dev.daji.designkit.navigation.DkScrollPositionsSaver
import dev.daji.designkit.navigation.rememberDkNavigator
import dev.daji.designkit.screens.AboutScreen
import dev.daji.designkit.screens.HomeScreen
import dev.daji.designkit.screens.SettingsScreen
import dev.daji.designkit.ui.DkBottomBar
import dev.daji.designkit.ui.DkCard
import dev.daji.designkit.ui.DkChromeState
import dev.daji.designkit.ui.DkEmptyState
import dev.daji.designkit.ui.DkIcons
import dev.daji.designkit.ui.DkNavItem
import dev.daji.designkit.ui.DkScreen
import dev.daji.designkit.ui.LocalDkBackdrop
import dev.daji.designkit.ui.LocalDkBottomBarVisible
import dev.daji.designkit.ui.dkColors
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import java.util.Locale

private const val PREFS = "designkit"
private const val KEY_LANGUAGE = "language"
private const val KEY_GLASS = "glass_bottom_bar"

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val language = newBase.getSharedPreferences(PREFS, MODE_PRIVATE)
            .getString(KEY_LANGUAGE, null)
        super.attachBaseContext(
            if (language == null) newBase else newBase.withLocale(language),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DesignKitApp(
                languageTag = currentLanguageTag(),
                onLanguageChange = { setLanguage(it) },
                glassBar = glassBarEnabled(),
                onGlassBarChange = { setGlassBar(it) },
            )
        }
    }

    private fun Context.withLocale(tag: String): Context {
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        val configuration = Configuration(resources.configuration)
        configuration.setLocale(locale)
        return createConfigurationContext(configuration)
    }

    private fun currentLanguageTag(): String {
        val saved = getSharedPreferences(PREFS, MODE_PRIVATE)
            .getString(KEY_LANGUAGE, null)
        if (saved != null) return saved
        val systemLanguage = resources.configuration.locales[0].language
        return if (systemLanguage == "zh") "zh-CN" else "en"
    }

    private fun setLanguage(tag: String) {
        getSharedPreferences(PREFS, MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, tag)
            .apply()
        recreate()
    }

    private fun glassBarEnabled(): Boolean =
        getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean(KEY_GLASS, true)

    private fun setGlassBar(enabled: Boolean) {
        getSharedPreferences(PREFS, MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_GLASS, enabled)
            .apply()
    }
}

private val TabRoutes = listOf(
    DkRoute.Home,
    DkRoute.Catalog,
    DkRoute.Settings,
    DkRoute.About,
)

private fun routeKey(route: DkRoute): String = when (route) {
    is DkRoute.Component -> "component:${route.id}"
    else -> route.toString()
}

@Composable
private fun DesignKitApp(
    languageTag: String,
    onLanguageChange: (String) -> Unit,
    glassBar: Boolean,
    onGlassBarChange: (Boolean) -> Unit,
) {
    var uiMode by rememberSaveable { mutableStateOf(DkUiMode.Miuix) }
    var dark by rememberSaveable { mutableStateOf(false) }
    var keyColor by rememberSaveable { mutableIntStateOf(FallbackSeedColor.toArgb()) }
    var paletteStyle by rememberSaveable { mutableStateOf(DkPaletteStyle.TonalSpot) }
    var glass by rememberSaveable { mutableStateOf(glassBar) }

    val navigator = rememberDkNavigator()
    val pagerState = rememberPagerState(pageCount = { TabRoutes.size })
    val scope = rememberCoroutineScope()
    val chromeState = remember { DkChromeState() }
    val scrollPositions = rememberSaveable(saver = DkScrollPositionsSaver) {
        DkScrollPositions()
    }
    val backdrop = if (glass && isRuntimeShaderSupported()) rememberLayerBackdrop() else null

    val config = DkThemeConfig(
        colorMode = if (dark) DkColorMode.DARK else DkColorMode.LIGHT,
        keyColor = keyColor,
        paletteStyle = paletteStyle,
    )

    // A settled swipe updates the navigation root; selecting a tab animates the pager and lets the
    // settle effect update the root, so the back stack never grows for tab switches.
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            val route = TabRoutes[page]
            if (navigator.root != route) navigator.selectTab(route)
            chromeState.bottomBarVisible = true
        }
    }

    fun goToTab(index: Int) {
        scope.launch { pagerState.animateScrollToPage(index) }
    }

    BackHandler(enabled = navigator.canGoBack || pagerState.currentPage != 0) {
        if (navigator.canGoBack) {
            navigator.pop()
        } else {
            scope.launch { pagerState.animateScrollToPage(0) }
        }
    }

    DkTheme(uiMode = uiMode, config = config) {
        val colors = dkColors()
        val navItems = listOf(
            DkNavItem(label = stringResource(R.string.nav_home), icon = DkIcons.home),
            DkNavItem(label = stringResource(R.string.nav_catalog), icon = DkIcons.catalog),
            DkNavItem(label = stringResource(R.string.nav_settings), icon = DkIcons.settings),
            DkNavItem(label = stringResource(R.string.nav_about), icon = DkIcons.about),
        )
        val route = navigator.current

        CompositionLocalProvider(
            LocalDkBackdrop provides backdrop,
            LocalDkBottomBarVisible provides chromeState.bottomBarVisible,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background),
            ) {
                val captureBackdrop = backdrop != null && chromeState.bottomBarVisible
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (captureBackdrop) {
                                Modifier.layerBackdrop(backdrop!!)
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    if (navigator.canGoBack) {
                        SecondaryPage(
                            route = route,
                            scrollPositions = scrollPositions,
                            onBack = { navigator.pop() },
                        )
                    } else {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize(),
                            beyondViewportPageCount = 0,
                        ) { page ->
                            TabPage(
                                page = page,
                                route = TabRoutes[page],
                                scrollPositions = scrollPositions,
                                chromeState = chromeState,
                                uiMode = uiMode,
                                onUiModeChange = { uiMode = it },
                                dark = dark,
                                onDarkChange = { dark = it },
                                keyColor = keyColor,
                                onKeyColorChange = { keyColor = it },
                                paletteStyle = paletteStyle,
                                onPaletteStyleChange = { paletteStyle = it },
                                glassBar = glass,
                                onGlassBarChange = {
                                    glass = it
                                    onGlassBarChange(it)
                                },
                                languageTag = languageTag,
                                onLanguageChange = onLanguageChange,
                                onOpenCatalog = { goToTab(1) },
                                onOpenSettings = { goToTab(2) },
                                onOpenComponent = { navigator.push(DkRoute.Component(it)) },
                                onOpenAbout = { navigator.push(DkRoute.About) },
                            )
                        }
                    }
                }

                if (!navigator.canGoBack) {
                    DkBottomBar(
                        items = navItems,
                        selectedIndex = pagerState.currentPage,
                        pageOffset = pagerState.currentPage + pagerState.currentPageOffsetFraction,
                        onSelect = ::goToTab,
                        glass = glass,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
        }
    }
}

@Composable
private fun TabPage(
    page: Int,
    route: DkRoute,
    scrollPositions: DkScrollPositions,
    chromeState: DkChromeState,
    uiMode: DkUiMode,
    onUiModeChange: (DkUiMode) -> Unit,
    dark: Boolean,
    onDarkChange: (Boolean) -> Unit,
    keyColor: Int,
    onKeyColorChange: (Int) -> Unit,
    paletteStyle: DkPaletteStyle,
    onPaletteStyleChange: (DkPaletteStyle) -> Unit,
    glassBar: Boolean,
    onGlassBarChange: (Boolean) -> Unit,
    languageTag: String,
    onLanguageChange: (String) -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenComponent: (String) -> Unit,
    onOpenAbout: () -> Unit,
) {
    val title = when (page) {
        0 -> stringResource(R.string.title_home)
        1 -> stringResource(R.string.title_catalog)
        2 -> stringResource(R.string.title_settings)
        else -> stringResource(R.string.title_about)
    }
    val subtitle = when (page) {
        0 -> stringResource(R.string.subtitle_home)
        1 -> stringResource(R.string.subtitle_catalog)
        2 -> stringResource(R.string.subtitle_settings)
        else -> stringResource(R.string.subtitle_about)
    }
    val listState = rememberRouteListState(routeKey(route), scrollPositions)

    if (route == DkRoute.Catalog) {
        CatalogPagerScreen(
            title = title,
            subtitle = subtitle,
            listState = listState,
            chromeState = chromeState,
            onOpenComponent = onOpenComponent,
        )
        return
    }

    DkScreen(
        title = title,
        subtitle = subtitle,
        listState = listState,
        chromeState = chromeState,
        contentBottomPadding = 120.dp,
    ) {
        when (route) {
            DkRoute.Home -> HomeScreen(
                onOpenCatalog = onOpenCatalog,
                onOpenSettings = onOpenSettings,
            )

            DkRoute.Settings -> SettingsScreen(
                uiMode = uiMode,
                onUiModeChange = onUiModeChange,
                dark = dark,
                onDarkChange = onDarkChange,
                keyColor = keyColor,
                onKeyColorChange = onKeyColorChange,
                paletteStyle = paletteStyle,
                onPaletteStyleChange = onPaletteStyleChange,
                glassBar = glassBar,
                onGlassBarChange = onGlassBarChange,
                languageTag = languageTag,
                onLanguageChange = onLanguageChange,
                onOpenAbout = onOpenAbout,
            )

            else -> AboutScreen()
        }
    }
}

@Composable
private fun SecondaryPage(
    route: DkRoute,
    scrollPositions: DkScrollPositions,
    onBack: () -> Unit,
) {
    val component = (route as? DkRoute.Component)?.let { dkCatalogEntry(it.id) }
    val title = when (route) {
        DkRoute.About -> stringResource(R.string.title_about)
        is DkRoute.Component -> component?.name ?: stringResource(R.string.title_component)
        else -> stringResource(R.string.title_component)
    }
    val subtitle = when (route) {
        DkRoute.About -> stringResource(R.string.subtitle_about)
        else -> stringResource(R.string.subtitle_component)
    }
    val listState = rememberRouteListState(routeKey(route), scrollPositions)

    DkScreen(
        title = title,
        subtitle = subtitle,
        onBack = onBack,
        backContentDescription = stringResource(R.string.back),
        listState = listState,
        contentBottomPadding = 0.dp,
    ) {
        when (route) {
            DkRoute.About -> AboutScreen()
            is DkRoute.Component -> if (component != null) {
                CatalogDetailContent(component)
            } else {
                DkCard {
                    DkEmptyState(
                        title = stringResource(R.string.component_not_found),
                        description = stringResource(R.string.component_not_found_desc),
                        icon = DkIcons.search,
                    )
                }
            }

            else -> Unit
        }
    }
}

@Composable
private fun rememberRouteListState(
    key: String,
    positions: DkScrollPositions,
): LazyListState {
    val saved = positions[key]
    val listState = remember(key) {
        LazyListState(
            firstVisibleItemIndex = saved?.first ?: 0,
            firstVisibleItemScrollOffset = saved?.second ?: 0,
        )
    }
    LaunchedEffect(key, listState) {
        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }.collect { position -> positions[key] = position }
    }
    DisposableEffect(key, listState) {
        onDispose {
            positions[key] =
                listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }
    }
    return listState
}
