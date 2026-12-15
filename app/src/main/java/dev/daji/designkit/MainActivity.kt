package dev.daji.designkit

import android.content.res.Configuration
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import dev.daji.designkit.data.AppearancePreferences
import dev.daji.designkit.data.appearanceStore
import java.io.IOException
import java.util.Locale
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val settings = appearanceStore.data.catch { cause ->
            if (cause !is IOException) throw cause
            Toast.makeText(this@MainActivity, R.string.settings_read_error, Toast.LENGTH_LONG).show()
            emit(emptyPreferences())
        }.map(AppearancePreferences::read)
        setContent {
            val saved by settings.collectAsStateWithLifecycle(initialValue = null)
            val appearance = saved ?: return@setContent
            val system = LocalConfiguration.current
            val language = appearance.language.ifEmpty {
                if (system.locales[0].language == "zh") "zh-CN" else "en"
            }
            val localized = remember(system, language) {
                val config = Configuration(system).apply { setLocale(Locale.forLanguageTag(language)) }
                createConfigurationContext(config).resources
            }
            CompositionLocalProvider(
                LocalConfiguration provides localized.configuration,
                LocalResources provides localized,
            ) {
                DesignKitApp(appearance, language) { change ->
                    lifecycleScope.launch {
                        try {
                            // Read and update in one transaction, including rapid successive edits.
                            appearanceStore.edit { p ->
                                AppearancePreferences.write(p, change(AppearancePreferences.read(p)))
                            }
                        } catch (_: IOException) {
                            Toast.makeText(this@MainActivity, localized.getString(R.string.settings_write_error), Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
    }
}
