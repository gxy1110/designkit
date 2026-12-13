package dev.daji.designkit

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import dev.daji.designkit.catalog.CatalogDetailContent
import dev.daji.designkit.catalog.CatalogScreen
import dev.daji.designkit.catalog.dkCatalogEntry
import dev.daji.designkit.core.theme.DkColorMode
import dev.daji.designkit.core.theme.DkPaletteStyle
import dev.daji.designkit.core.theme.DkTheme
import dev.daji.designkit.core.theme.DkThemeConfig
import dev.daji.designkit.core.theme.DkUiMode
import dev.daji.designkit.core.theme.FallbackSeedColor
import dev.daji.designkit.navigation.DkRoute
import dev.daji.designkit.navigation.rememberDkNavigator
import dev.daji.designkit.screens.AboutScreen
import dev.daji.designkit.screens.HomeScreen
import dev.daji.designkit.screens.SettingsScreen
import dev.daji.designkit.ui.DkBottomBar
import dev.daji.designkit.ui.DkCard
import dev.daji.designkit.ui.DkEmptyState
import dev.daji.designkit.ui.DkIcons
import dev.daji.designkit.ui.DkNavItem
import dev.daji.designkit.ui.DkScreen
import java.util.Locale

private const val PREFS = "designkit"
private const val KEY_LANGUAGE = "language"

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
}

@Composable
private fun DesignKitApp(
    languageTag: String,
    onLanguageChange: (String) -> Unit,
) {
    var uiMode by rememberSaveable { mutableStateOf(DkUiMode.Miuix) }
    var dark by rememberSaveable { mutableStateOf(false) }
    var keyColor by rememberSaveable { mutableIntStateOf(FallbackSeedColor.toArgb()) }
    var paletteStyle by rememberSaveable { mutableStateOf(DkPaletteStyle.TonalSpot) }
    val navigator = rememberDkNavigator()

    BackHandler(enabled = navigator.canGoBack) {
        navigator.pop()
    }

    val config = DkThemeConfig(
        colorMode = if (dark) DkColorMode.DARK else DkColorMode.LIGHT,
        keyColor = keyColor,
        paletteStyle = paletteStyle,
    )

    DkTheme(uiMode = uiMode, config = config) {
        val navItems = listOf(
            DkNavItem(label = stringResource(R.string.nav_home), icon = DkIcons.home),
            DkNavItem(label = stringResource(R.string.nav_catalog), icon = DkIcons.catalog),
            DkNavItem(label = stringResource(R.string.nav_settings), icon = DkIcons.settings),
            DkNavItem(label = stringResource(R.string.nav_about), icon = DkIcons.about),
        )
        val tabRoutes = listOf(
            DkRoute.Home,
            DkRoute.Catalog,
            DkRoute.Settings,
            DkRoute.About,
        )
        val selectedTab = tabRoutes.indexOf(navigator.root).coerceAtLeast(0)
        val route = navigator.current
        val component = (route as? DkRoute.Component)?.let { dkCatalogEntry(it.id) }
        val routeKey = when (route) {
            is DkRoute.Component -> "component:${route.id}"
            else -> route.toString()
        }
        val scrollStates = remember { mutableMapOf<String, LazyListState>() }
        val listState = scrollStates.getOrPut(routeKey) { LazyListState() }

        val title = when (route) {
            DkRoute.Home -> stringResource(R.string.title_home)
            DkRoute.Catalog -> stringResource(R.string.title_catalog)
            DkRoute.Settings -> stringResource(R.string.title_settings)
            DkRoute.About -> stringResource(R.string.title_about)
            is DkRoute.Component -> component?.name ?: stringResource(R.string.title_component)
        }
        val subtitle = when (route) {
            DkRoute.Home -> stringResource(R.string.subtitle_home)
            DkRoute.Catalog -> stringResource(R.string.subtitle_catalog)
            DkRoute.Settings -> stringResource(R.string.subtitle_settings)
            DkRoute.About -> stringResource(R.string.subtitle_about)
            is DkRoute.Component -> stringResource(R.string.subtitle_component)
        }
        DkScreen(
            title = title,
            subtitle = subtitle,
            onBack = if (navigator.canGoBack) ({ navigator.pop() }) else null,
            backContentDescription = stringResource(R.string.back),
            listState = listState,
            bottomBar = if (!navigator.canGoBack) {
                {
                    DkBottomBar(
                        items = navItems,
                        selectedIndex = selectedTab,
                        onSelect = { navigator.selectTab(tabRoutes[it]) },
                    )
                }
            } else {
                null
            },
        ) {
            when (route) {
                DkRoute.Home -> HomeScreen(
                    onOpenCatalog = { navigator.selectTab(DkRoute.Catalog) },
                    onOpenSettings = { navigator.selectTab(DkRoute.Settings) },
                )

                DkRoute.Catalog -> CatalogScreen(
                    onOpenComponent = { navigator.push(DkRoute.Component(it)) },
                )

                DkRoute.Settings -> SettingsScreen(
                    uiMode = uiMode,
                    onUiModeChange = { uiMode = it },
                    dark = dark,
                    onDarkChange = { dark = it },
                    keyColor = keyColor,
                    onKeyColorChange = { keyColor = it },
                    paletteStyle = paletteStyle,
                    onPaletteStyleChange = { paletteStyle = it },
                    languageTag = languageTag,
                    onLanguageChange = onLanguageChange,
                    onOpenAbout = { navigator.push(DkRoute.About) },
                )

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
            }
        }
    }
}
