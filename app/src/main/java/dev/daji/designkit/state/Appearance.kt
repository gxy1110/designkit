package dev.daji.designkit.state

import dev.daji.designkit.core.theme.DkColorMode
import dev.daji.designkit.core.theme.DkPaletteStyle
import dev.daji.designkit.core.theme.DkThemeConfig
import dev.daji.designkit.core.theme.DkUiMode

enum class Brightness { System, Light, Dark }

data class Appearance(
    val style: DkUiMode = DkUiMode.Miuix,
    val brightness: Brightness = Brightness.Light,
    val wallpaper: Boolean = false,
    val black: Boolean = false,
    val seed: Int = 0,
    val palette: DkPaletteStyle = DkPaletteStyle.TonalSpot,
    val glass: Boolean = true,
    val reducedMotion: Boolean = false,
    val language: String = "",
) {
    fun isDark(systemDark: Boolean) = when (brightness) {
        Brightness.System -> systemDark
        Brightness.Light -> false
        Brightness.Dark -> true
    }

    fun config(systemDark: Boolean): DkThemeConfig {
        val dark = isDark(systemDark)
        val mode = when {
            wallpaper -> if (dark) DkColorMode.MONET_DARK else DkColorMode.MONET_LIGHT
            dark -> DkColorMode.DARK
            else -> DkColorMode.LIGHT
        }
        return DkThemeConfig(
            colorMode = mode, keyColor = if (wallpaper) 0 else seed,
            paletteStyle = palette, pureBlack = black, reducedMotion = reducedMotion,
        )
    }
}

typealias ChangeAppearance = ((Appearance) -> Appearance) -> Unit
