package dev.daji.designkit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import dev.daji.designkit.core.theme.DkColorMode
import dev.daji.designkit.core.theme.DkPaletteStyle
import dev.daji.designkit.core.theme.DkTheme
import dev.daji.designkit.core.theme.DkThemeConfig
import dev.daji.designkit.core.theme.DkUiMode
import dev.daji.designkit.core.theme.FallbackSeedColor
import dev.daji.designkit.catalog.CatalogScreen
import dev.daji.designkit.screens.AboutScreen
import dev.daji.designkit.screens.HomeScreen
import dev.daji.designkit.screens.SettingsScreen
import dev.daji.designkit.ui.DkBottomBar
import dev.daji.designkit.ui.DkIcons
import dev.daji.designkit.ui.DkNavItem
import dev.daji.designkit.ui.DkScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { DesignKitApp() }
    }
}

@Composable
private fun DesignKitApp() {
    var uiMode by rememberSaveable { mutableStateOf(DkUiMode.Miuix) }
    var dark by rememberSaveable { mutableStateOf(false) }
    var keyColor by rememberSaveable { mutableIntStateOf(FallbackSeedColor.toArgb()) }
    var paletteStyle by rememberSaveable { mutableStateOf(DkPaletteStyle.TonalSpot) }
    var page by rememberSaveable { mutableIntStateOf(0) }

    val config = DkThemeConfig(
        colorMode = if (dark) DkColorMode.DARK else DkColorMode.LIGHT,
        keyColor = keyColor,
        paletteStyle = paletteStyle,
    )

    DkTheme(uiMode = uiMode, config = config) {
        val navItems = listOf(
            DkNavItem(label = "Home", icon = DkIcons.home),
            DkNavItem(label = "Catalog", icon = DkIcons.catalog),
            DkNavItem(label = "Settings", icon = DkIcons.settings),
            DkNavItem(label = "About", icon = DkIcons.about),
        )
        val title = when (page) {
            0 -> "Home"
            1 -> "Catalog"
            2 -> "Settings"
            else -> "About"
        }
        val subtitle = when (page) {
            0 -> "DesignKit, two design languages, one source"
            1 -> "Every Dk component rendered in the active style"
            2 -> "Theme, tokens and navigation"
            else -> "Version, credits and license"
        }

        DkScreen(
            title = title,
            subtitle = subtitle,
            bottomBar = {
                DkBottomBar(
                    items = navItems,
                    selectedIndex = page,
                    onSelect = { page = it },
                )
            },
        ) {
            when (page) {
                0 -> HomeScreen(
                    onOpenCatalog = { page = 1 },
                    onOpenSettings = { page = 2 },
                )

                1 -> CatalogScreen()
                2 -> SettingsScreen(
                    uiMode = uiMode,
                    onUiModeChange = { uiMode = it },
                    dark = dark,
                    onDarkChange = { dark = it },
                    keyColor = keyColor,
                    onKeyColorChange = { keyColor = it },
                    paletteStyle = paletteStyle,
                    onPaletteStyleChange = { paletteStyle = it },
                    onOpenAbout = { page = 3 },
                )

                else -> AboutScreen()
            }
        }
    }
}
