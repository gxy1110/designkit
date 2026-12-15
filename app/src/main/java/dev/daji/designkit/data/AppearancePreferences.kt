package dev.daji.designkit.data

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dev.daji.designkit.core.theme.DkPaletteStyle
import dev.daji.designkit.core.theme.DkUiMode
import dev.daji.designkit.state.Appearance
import dev.daji.designkit.state.Brightness

internal val Context.appearanceStore by preferencesDataStore(
    name = "appearance",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
    produceMigrations = { context ->
        listOf(SharedPreferencesMigration(context, "designkit", setOf("language", "glass_bottom_bar")))
    },
)

internal object AppearancePreferences {
    private val style = stringPreferencesKey("style")
    private val brightness = stringPreferencesKey("brightness")
    private val wallpaper = booleanPreferencesKey("wallpaper")
    private val black = booleanPreferencesKey("black")
    private val seed = intPreferencesKey("seed")
    private val palette = stringPreferencesKey("palette")
    private val glass = booleanPreferencesKey("glass_bottom_bar")
    private val reduced = booleanPreferencesKey("reduced_motion")
    private val language = stringPreferencesKey("language")

    fun read(p: Preferences): Appearance {
        val defaults = Appearance()
        return Appearance(
            style = DkUiMode.entries.find { it.name == p[style] } ?: defaults.style,
            brightness = Brightness.entries.find { it.name == p[brightness] } ?: defaults.brightness,
            wallpaper = p[wallpaper] ?: defaults.wallpaper,
            black = p[black] ?: defaults.black,
            seed = p[seed]?.takeIf { it ushr 24 == 255 } ?: 0,
            palette = DkPaletteStyle.entries.find { it.name == p[palette] } ?: defaults.palette,
            glass = p[glass] ?: defaults.glass,
            reducedMotion = p[reduced] ?: defaults.reducedMotion,
            language = p[language]?.takeIf { it == "en" || it == "zh-CN" }.orEmpty(),
        )
    }

    fun write(p: MutablePreferences, value: Appearance) {
        p[style] = value.style.name
        p[brightness] = value.brightness.name
        p[wallpaper] = value.wallpaper
        p[black] = value.black
        p[seed] = value.seed
        p[palette] = value.palette.name
        p[glass] = value.glass
        p[reduced] = value.reducedMotion
        p[language] = value.language
    }
}
