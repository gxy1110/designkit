package dev.daji.designkit.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.daji.designkit.R
import dev.daji.designkit.core.theme.*
import dev.daji.designkit.state.*
import dev.daji.designkit.ui.*
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported

@Composable
internal fun StyleSelector(appearance: Appearance, change: ChangeAppearance) {
    DkSegmented(
        DkUiMode.entries, appearance.style, { style -> change { it.copy(style = style) } },
        label = { if (it == DkUiMode.Material) "Material 3" else "Miuix" },
    )
}

@Composable
internal fun AppearanceSwitches(appearance: Appearance, change: ChangeAppearance, count: Int = 2) {
    DkGroupItem(0, count) {
        DkSwitchRow(
            title = stringResource(R.string.settings_dark_mode), leadingIcon = DkIcons.night,
            checked = LocalDkDark.current,
            summary = if (appearance.brightness == Brightness.System) stringResource(R.string.follow_system) else null,
            onCheckedChange = { dark ->
                change { it.copy(brightness = if (dark) Brightness.Dark else Brightness.Light) }
            },
        )
    }
    GlassSwitch(1, count, appearance, change)
}

@Composable
private fun GlassSwitch(index: Int, count: Int, appearance: Appearance, change: ChangeAppearance) {
    val supported = isRuntimeShaderSupported()
    DkGroupItem(index, count) {
        DkSwitchRow(
            title = stringResource(R.string.settings_glass_bar),
            summary = if (supported) null else stringResource(R.string.settings_glass_unavailable),
            leadingIcon = DkIcons.dock, checked = appearance.glass && supported,
            onCheckedChange = { enabled -> change { it.copy(glass = enabled) } }, enabled = supported,
        )
    }
}

@Composable
fun SettingsScreen(
    appearance: Appearance, change: ChangeAppearance, languageTag: String,
    onOpenAbout: () -> Unit, onTokens: () -> Unit,
) {
    val modeNames = listOf(R.string.follow_system, R.string.mode_light, R.string.mode_dark).map { stringResource(it) }
    val supported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    DkCard {
        DkText(stringResource(R.string.settings_ui_style), style = DkTextStyle.Subtitle)
        Spacer(Modifier.height(DkSpacing.md))
        StyleSelector(appearance, change)
        Spacer(Modifier.height(DkSpacing.md))
        DkSegmented(Brightness.entries, appearance.brightness, { value -> change { it.copy(brightness = value) } }) {
            modeNames[it.ordinal]
        }
    }
    Spacer(Modifier.height(DkSpacing.md))
    DkGroupItem(0, 3) {
        DkSwitchRow(stringResource(R.string.black), appearance.black, { value -> change { it.copy(black = value) } },
            summary = stringResource(R.string.black_hint), leadingIcon = DkIcons.night)
    }
    GlassSwitch(1, 3, appearance, change)
    DkGroupItem(2, 3) {
        DkSwitchRow(stringResource(R.string.motion), appearance.reducedMotion,
            { value -> change { it.copy(reducedMotion = value) } }, summary = stringResource(R.string.motion_hint))
    }

    DkSection(stringResource(R.string.settings_section_appearance)) {
        DkGroupItem(0, 1) {
            DkSwitchRow(stringResource(R.string.wallpaper), appearance.wallpaper && supported,
                { value -> change { it.copy(wallpaper = value) } }, enabled = supported,
                summary = if (supported) null else stringResource(R.string.wallpaper_hint))
        }
        DkCard {
            if (!appearance.wallpaper || !supported) {
                DkText(stringResource(R.string.settings_seed_colour), style = DkTextStyle.Subtitle)
                DkColorPicker(appearance.seed, { color -> change { it.copy(seed = color, wallpaper = false) } })
                Spacer(Modifier.height(DkSpacing.sm))
                DkText(stringResource(if (appearance.style == DkUiMode.Miuix && appearance.seed == 0)
                    R.string.settings_native else R.string.settings_seed_desc), style = DkTextStyle.Caption)
            }
            val colors = dkColors()
            Row(Modifier.fillMaxWidth().padding(top = DkSpacing.md), horizontalArrangement = Arrangement.spacedBy(DkSpacing.xs)) {
                listOf(colors.primary, colors.primaryContainer, colors.secondaryContainer, colors.surfaceContainerHigh).forEach {
                    Box(Modifier.weight(1f).height(DkSpacing.xxl).background(it, CircleShape))
                }
            }
        }
        DkDropdown(
            label = stringResource(R.string.settings_palette_style),
            selected = appearance.palette.name, options = DkPaletteStyle.entries.map { it.name },
            onSelect = { name -> change {
                it.copy(seed = if (!it.wallpaper && it.seed == 0) DkKeyColors.first() else it.seed,
                    palette = DkPaletteStyle.valueOf(name))
            } },
        )
    }
    DkSection(stringResource(R.string.settings_section_info)) {
        val languages = mapOf("en" to stringResource(R.string.language_english), "zh-CN" to stringResource(R.string.language_chinese))
        DkCard {
            DkText(stringResource(R.string.settings_language), style = DkTextStyle.Subtitle)
            Spacer(Modifier.height(DkSpacing.sm))
            DkSegmented(languages.keys.toList(), languageTag, { lang -> change { it.copy(language = lang) } }) {
                languages.getValue(it)
            }
        }
        Column {
            DkGroupItem(0, 2) {
                DkArrowRow(stringResource(R.string.settings_section_tokens), onTokens, leadingIcon = DkIcons.palette)
            }
            DkGroupItem(1, 2) {
                DkArrowRow(stringResource(R.string.settings_about), onOpenAbout,
                    summary = stringResource(R.string.settings_about_summary), leadingIcon = DkIcons.about)
            }
        }
        DkButton(stringResource(R.string.reset_appearance), {
            change { Appearance(language = it.language) }
        }, modifier = Modifier.fillMaxWidth(), variant = DkButtonVariant.Tonal)
    }
}

@Composable
internal fun TokensContent() {
    DkCard(contentPadding = PaddingValues(0.dp)) {
        TokenRow(stringResource(R.string.token_page_gutter), "${DkSpacing.page.value.toInt()} dp")
        TokenRow(stringResource(R.string.token_card_radius), "${DkRadius.lg.value.toInt()} dp")
        TokenRow(stringResource(R.string.token_spacing_step), "${DkSpacing.xs.value.toInt()} dp")
        TokenRow(stringResource(R.string.token_touch_target), "${DkSize.minTouchTarget.value.toInt()} dp")
    }
    DkSection(stringResource(R.string.typography)) {
        DkCard { DkTextStyle.entries.forEach { DkText(it.name, style = it, modifier = Modifier.padding(vertical = DkSpacing.xs)) } }
    }
}

@Composable
private fun TokenRow(name: String, value: String) {
    DkRow(
        title = name,
        trailing = {
            DkText(
                text = value,
                style = DkTextStyle.Caption,
                color = dkColors().primary,
            )
        },
    )
}
