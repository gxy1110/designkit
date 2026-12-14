package dev.daji.designkit

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults.flingBehavior
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import dev.daji.designkit.catalog.CatalogDetailContent
import dev.daji.designkit.catalog.CatalogPagerScreen
import dev.daji.designkit.catalog.dkCatalogEntry
import dev.daji.designkit.core.theme.DkColorMode
import dev.daji.designkit.core.theme.DkPaletteStyle
import dev.daji.designkit.core.theme.DkTheme
import dev.daji.designkit.core.theme.DkThemeConfig
import dev.daji.designkit.core.theme.DkUiMode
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
import dev.daji.designkit.ui.DkIconButton
import dev.daji.designkit.ui.DkIcons
import dev.daji.designkit.ui.DkMotion
import dev.daji.designkit.ui.DkNavItem
import dev.daji.designkit.ui.DkScreen
import dev.daji.designkit.ui.LocalDkBackdrop
import dev.daji.designkit.ui.LocalDkBottomBarVisible
import dev.daji.designkit.ui.dkColors
import java.util.Locale
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec

private const val PREFS = "designkit"
private const val KEY_LANGUAGE = "language"
private const val KEY_GLASS = "glass_bottom_bar"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        setContent {
            val system = LocalConfiguration.current
            var language by remember {
                val default = if (system.locales[0].language == "zh") "zh-CN" else "en"
                mutableStateOf(prefs.getString(KEY_LANGUAGE, null) ?: default)
            }
            // Change only the resource configuration. Keep the window, scroll positions
            // and glass capture layers alive, and leave the process locale untouched.
            val localized = remember(system, language) {
                val config = Configuration(system).apply { setLocale(Locale.forLanguageTag(language)) }
                createConfigurationContext(config).resources
            }
            CompositionLocalProvider(
                LocalConfiguration provides localized.configuration,
                LocalResources provides localized,
            ) {
                DesignKitApp(
                    languageTag = language,
                    onLanguageChange = {
                        language = it
                        prefs.edit().putString(KEY_LANGUAGE, it).apply()
                    },
                    glassBar = prefs.getBoolean(KEY_GLASS, true),
                    onGlassBarChange = { prefs.edit().putBoolean(KEY_GLASS, it).apply() },
                )
            }
        }
    }
}

private val TabRoutes = listOf(
    DkRoute.Home,
    DkRoute.Catalog,
    DkRoute.Settings,
    DkRoute.About,
)

@Composable
private fun DesignKitApp(
    languageTag: String,
    onLanguageChange: (String) -> Unit,
    glassBar: Boolean,
    onGlassBarChange: (Boolean) -> Unit,
) {
    var uiMode by rememberSaveable { mutableStateOf(DkUiMode.Miuix) }
    var dark by rememberSaveable { mutableStateOf(false) }
    var keyColor by rememberSaveable { mutableIntStateOf(0) }
    var paletteStyle by rememberSaveable { mutableStateOf(DkPaletteStyle.TonalSpot) }
    var glass by rememberSaveable { mutableStateOf(glassBar) }

    val navigator = rememberDkNavigator()
    val pagerState = rememberPagerState(pageCount = { TabRoutes.size })
    val scope = rememberCoroutineScope()
    val rootState = rememberSaveableStateHolder()
    val catalogQuery = rememberSaveable { mutableStateOf("") }
    var requestedTab by remember { mutableStateOf<Int?>(null) }
    // Only the active page controls the visible dock, even during a fling on an adjacent page.
    val tabChrome = remember { TabRoutes.map { DkChromeState() } }
    val chromeState = tabChrome[pagerState.currentPage]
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
            if (!navigator.canGoBack && navigator.root != route) navigator.selectTab(route)
            tabChrome[page].bottomBarVisible = true
        }
    }

    fun goToTab(index: Int) {
        if (requestedTab == index || (pagerState.settledPage == index && !pagerState.isScrollInProgress)) return
        requestedTab = index
        tabChrome[index].bottomBarVisible = true
        chromeState.bottomBarVisible = true
        scope.launch {
            try {
                pagerState.animateScrollToPage(index, animationSpec = PagerNavigationSpringSpec)
            } finally {
                if (requestedTab == index) requestedTab = null
            }
        }
    }

    BackHandler(enabled = navigator.canGoBack || pagerState.currentPage != 0) {
        if (navigator.canGoBack) {
            chromeState.bottomBarVisible = true
            navigator.pop()
        } else goToTab(0)
    }

    DkTheme(uiMode = uiMode, config = config) {
        val colors = dkColors()
        val navItems = listOf(
            DkNavItem(label = stringResource(R.string.nav_home), icon = DkIcons.home),
            DkNavItem(label = stringResource(R.string.nav_catalog), icon = DkIcons.catalog),
            DkNavItem(label = stringResource(R.string.nav_settings), icon = DkIcons.settings),
            DkNavItem(label = stringResource(R.string.nav_about), icon = DkIcons.about),
        )
        val detail = navigator.current.takeIf { navigator.canGoBack }
        AnimatedContent(
            targetState = detail,
            transitionSpec = {
                val forward = targetState != null
                val direction = if (forward) AnimatedContentTransitionScope.SlideDirection.Start
                    else AnimatedContentTransitionScope.SlideDirection.End
                val enter = slideIntoContainer(direction, tween(DkMotion.Medium)) {
                    if (forward) it / 4 else it / 10
                } + fadeIn(tween(200))
                val exit = slideOutOfContainer(direction, tween(DkMotion.Medium)) {
                    if (forward) it / 10 else it / 4
                } + fadeOut(tween(DkMotion.Short))
                enter togetherWith exit
            },
            modifier = Modifier.fillMaxSize().background(colors.background),
            label = "DesignKit detail",
        ) { screen ->
            if (screen != null) {
                SecondaryPage(
                    route = screen,
                    scrollPositions = scrollPositions,
                    onBack = {
                        chromeState.bottomBarVisible = true
                        navigator.pop()
                    },
                )
            } else {
                rootState.SaveableStateProvider("tabs") {
                    Box(Modifier.fillMaxSize()) {
                        HorizontalPager(
                            state = pagerState,
                            flingBehavior = flingBehavior(
                                state = pagerState,
                                snapAnimationSpec = PagerNavigationSpringSpec,
                            ),
                            modifier = Modifier.fillMaxSize()
                                .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier)
                                .background(colors.background),
                            key = { TabRoutes[it].key },
                        ) { page ->
                            TabPage(
                                page = page,
                                route = TabRoutes[page],
                                scrollPositions = scrollPositions,
                                chromeState = tabChrome[page],
                                catalogQuery = catalogQuery,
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

                        CompositionLocalProvider(
                            LocalDkBackdrop provides backdrop,
                            LocalDkBottomBarVisible provides (chromeState.bottomBarVisible && !WindowInsets.isImeVisible),
                        ) {
                            PagerDock(
                                pagerState, requestedTab, navItems, ::goToTab, glass,
                                Modifier.align(Alignment.BottomCenter),
                            )
                        }
                    }
                }
            }
        }
    }
}

// Only this small scope reads the fractional position on every swipe frame.
// A tap animates directly to its destination, skipping intermediate tab selections.
@Composable
private fun PagerDock(
    pager: PagerState,
    requested: Int?,
    items: List<DkNavItem>,
    onSelect: (Int) -> Unit,
    glass: Boolean,
    modifier: Modifier,
) {
    DkBottomBar(
        items = items,
        selectedIndex = requested ?: pager.currentPage,
        pageOffset = requested?.toFloat() ?: (pager.currentPage + pager.currentPageOffsetFraction),
        onSelect = onSelect,
        glass = glass,
        modifier = modifier,
    )
}

@Composable
private fun TabPage(
    page: Int,
    route: DkRoute,
    scrollPositions: DkScrollPositions,
    chromeState: DkChromeState,
    catalogQuery: MutableState<String>,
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
    val listState = rememberRouteListState(route.key, scrollPositions)

    if (route == DkRoute.Catalog) {
        CatalogPagerScreen(
            title = title,
            subtitle = "",
            query = catalogQuery.value,
            onQueryChange = { catalogQuery.value = it },
            listState = listState,
            chromeState = chromeState,
            onOpenComponent = onOpenComponent,
        )
        return
    }

    DkScreen(
        title = title,
        listState = listState,
        chromeState = chromeState,
        actions = if (route == DkRoute.Home) {
            {
                DkIconButton(
                    imageVector = DkIcons.palette,
                    contentDescription = stringResource(R.string.row_theme_title),
                    onClick = onOpenSettings,
                    tint = dkColors().onBackground,
                )
            }
        } else null,
    ) {
        when (route) {
            DkRoute.Home -> HomeScreen(
                dark = dark,
                onDarkChange = onDarkChange,
                glassBar = glassBar,
                onGlassBarChange = onGlassBarChange,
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
    val listState = rememberRouteListState("detail:${route.key}", scrollPositions)

    DkScreen(
        title = title,
        onBack = onBack,
        backContentDescription = stringResource(R.string.back),
        listState = listState,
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
