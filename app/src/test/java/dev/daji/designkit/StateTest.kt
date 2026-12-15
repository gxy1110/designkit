package dev.daji.designkit

import androidx.datastore.preferences.core.*
import dev.daji.designkit.core.theme.*
import dev.daji.designkit.data.AppearancePreferences
import dev.daji.designkit.navigation.*
import dev.daji.designkit.state.*
import org.junit.Assert.*
import org.junit.Test

class StateTest {
    @Test fun oldPreferencesAndInvalidValues() {
        val migrated = mutablePreferencesOf(
            stringPreferencesKey("language") to "zh-CN", booleanPreferencesKey("glass_bottom_bar") to false,
            stringPreferencesKey("palette") to "removed", intPreferencesKey("seed") to 334,
        )
        assertEquals(Appearance(language = "zh-CN", glass = false), AppearancePreferences.read(migrated))
    }

    @Test fun appearanceRoundTrip() {
        val value = Appearance(DkUiMode.Material, Brightness.System, true, true,
            0xff55aa11.toInt(), DkPaletteStyle.Neutral, false, true, "en")
        val p = mutablePreferencesOf()
        AppearancePreferences.write(p, value)
        assertEquals(value, AppearancePreferences.read(p))
    }

    @Test fun wallpaperTemporarilyOverridesSeed() {
        val value = Appearance(brightness = Brightness.System, wallpaper = true, seed = -1)
        assertEquals(DkColorMode.MONET_DARK, value.config(true).colorMode)
        assertEquals(DkColorMode.MONET_LIGHT, value.config(false).colorMode)
        assertEquals(0, value.config(false).keyColor)
        assertEquals(-1, value.copy(wallpaper = false).config(true).keyColor)
        assertFalse(value.copy(brightness = Brightness.Light).isDark(true))
        assertTrue(value.copy(brightness = Brightness.Dark).isDark(false))
    }

    @Test fun rootAndReplacementDetail() {
        val nav = DkNavigator(DkRoute.Home)
        nav.selectTab(DkRoute.Catalog)
        nav.showDetail(DkRoute.Component("card"))
        nav.showDetail(DkRoute.Component("button"))
        val restored = DkNavigator.fromKeys(nav.stack.map { it.key })
        assertEquals(DkRoute.Component("button"), restored.current)
        assertTrue(restored.pop())
        assertEquals(DkRoute.Catalog, restored.current)
        assertFalse(restored.pop())
    }

    @Test fun rootAndSecondaryAboutDoNotCollide() {
        val positions = DkScrollPositions()
        positions["about"] = 0 to 41
        positions["detail:about"] = 1 to 12
        val restored = DkScrollPositions.decode(positions.encode() + listOf("bad|-1|6", "missing|1", "foo|x|0"))
        assertEquals(0 to 41, restored["about"])
        assertEquals(1 to 12, restored["detail:about"])
        assertNull(restored["bad"])
        assertNull(restored["foo"])
    }

    @Test fun recoverNavigation() {
        assertEquals(DkRoute.Home, DkNavigator.fromKeys(emptyList()).root)
        assertEquals(DkRoute.Home, DkRoute.fromKey("retired"))
        listOf(DkRoute.Tokens, DkRoute.Example("Search"), DkRoute.Settings, DkRoute.About).forEach {
            assertEquals(it, DkRoute.fromKey(it.key))
        }
    }
}
