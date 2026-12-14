package dev.daji.designkit.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.daji.designkit.BuildConfig
import dev.daji.designkit.R
import dev.daji.designkit.core.theme.DkKeyColors
import dev.daji.designkit.core.theme.DkPaletteStyle
import dev.daji.designkit.core.theme.DkUiMode
import dev.daji.designkit.ui.DkArrowRow
import dev.daji.designkit.ui.DkButton
import dev.daji.designkit.ui.DkButtonVariant
import dev.daji.designkit.ui.DkCard
import dev.daji.designkit.ui.DkColorSwatches
import dev.daji.designkit.ui.DkDivider
import dev.daji.designkit.ui.DkDropdown
import dev.daji.designkit.ui.DkGroupItem
import dev.daji.designkit.ui.DkIcon
import dev.daji.designkit.ui.DkIcons
import dev.daji.designkit.ui.DkRadius
import dev.daji.designkit.ui.DkRow
import dev.daji.designkit.ui.DkSection
import dev.daji.designkit.ui.DkSegmented
import dev.daji.designkit.ui.DkSize
import dev.daji.designkit.ui.DkSpacing
import dev.daji.designkit.ui.DkStatusTag
import dev.daji.designkit.ui.DkSwitchRow
import dev.daji.designkit.ui.DkText
import dev.daji.designkit.ui.DkTextStyle
import dev.daji.designkit.ui.dkColors
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported

@Composable
internal fun AppearanceSwitches(
    dark: Boolean,
    onDarkChange: (Boolean) -> Unit,
    glassBar: Boolean,
    onGlassBarChange: (Boolean) -> Unit,
    count: Int = 2,
) {
    DkGroupItem(0, count) {
        DkSwitchRow(
            title = stringResource(R.string.settings_dark_mode),
            leadingIcon = DkIcons.night,
            checked = dark,
            onCheckedChange = onDarkChange,
        )
    }
    val supported = isRuntimeShaderSupported()
    DkGroupItem(1, count) {
        DkSwitchRow(
            title = stringResource(R.string.settings_glass_bar),
            summary = if (supported) null else stringResource(R.string.settings_glass_unavailable),
            leadingIcon = DkIcons.dock,
            checked = glassBar && supported,
            onCheckedChange = onGlassBarChange,
            enabled = supported,
        )
    }
}

@Composable
fun SettingsScreen(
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
    onOpenAbout: () -> Unit,
) {
    val colors = dkColors()
    val languageLabels = mapOf(
        "en" to stringResource(R.string.language_english),
        "zh-CN" to stringResource(R.string.language_chinese),
    )

    DkCard {
        DkText(text = stringResource(R.string.settings_ui_style), style = DkTextStyle.Subtitle)
        Spacer(Modifier.height(DkSpacing.md))
        DkSegmented(
            options = DkUiMode.entries,
            selected = uiMode,
            onSelect = onUiModeChange,
            label = { if (it == DkUiMode.Material) "Material 3" else "Miuix" },
        )
    }
    Spacer(Modifier.height(DkSpacing.md))
    AppearanceSwitches(dark, onDarkChange, glassBar, onGlassBarChange)
    DkSection(title = stringResource(R.string.settings_section_appearance)) {
        DkCard {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                DkText(
                    text = stringResource(R.string.settings_seed_colour),
                    modifier = Modifier.weight(1f),
                    style = DkTextStyle.Subtitle,
                )
                DkButton(
                    text = stringResource(R.string.settings_reset),
                    variant = DkButtonVariant.Text,
                    enabled = keyColor != 0 || paletteStyle != DkPaletteStyle.TonalSpot,
                    onClick = {
                        onKeyColorChange(0)
                        onPaletteStyleChange(DkPaletteStyle.TonalSpot)
                    },
                )
            }
            DkColorSwatches(
                colorsList = DkKeyColors,
                selected = keyColor,
                onSelect = onKeyColorChange,
            )
            Spacer(Modifier.height(DkSpacing.sm))
            DkText(
                text = stringResource(
                    if (uiMode == DkUiMode.Miuix && keyColor == 0) R.string.settings_native
                    else R.string.settings_seed_desc,
                ),
                style = DkTextStyle.Caption,
                color = colors.onSurfaceVariant,
            )
        }
        DkDropdown(
            label = stringResource(R.string.settings_palette_style),
            selected = paletteStyle.name,
            options = DkPaletteStyle.entries.map { it.name },
            onSelect = {
                if (keyColor == 0) onKeyColorChange(DkKeyColors.first())
                onPaletteStyleChange(DkPaletteStyle.valueOf(it))
            },
        )
    }
    DkSection(title = stringResource(R.string.settings_section_tokens)) {
        DkCard(contentPadding = PaddingValues(0.dp)) {
            TokenRow(stringResource(R.string.token_page_gutter), "${DkSpacing.page.value.toInt()} dp")
            DkDivider()
            TokenRow(stringResource(R.string.token_card_radius), "${DkRadius.lg.value.toInt()} dp")
            DkDivider()
            TokenRow(stringResource(R.string.token_spacing_step), "${DkSpacing.xs.value.toInt()} dp")
            DkDivider()
            TokenRow(stringResource(R.string.token_touch_target), "${DkSize.minTouchTarget.value.toInt()} dp")
        }
    }

    DkSection(title = stringResource(R.string.settings_section_info)) {
        DkCard {
            DkText(text = stringResource(R.string.settings_language), style = DkTextStyle.Label)
            Spacer(modifier = Modifier.height(DkSpacing.sm))
            DkSegmented(
                options = listOf("en", "zh-CN"),
                selected = if (languageTag == "zh-CN") "zh-CN" else "en",
                onSelect = { if (it != languageTag) onLanguageChange(it) },
                label = { languageLabels.getValue(it) },
            )
            Spacer(modifier = Modifier.height(DkSpacing.sm))
            DkText(
                text = stringResource(R.string.settings_language_summary),
                style = DkTextStyle.Caption,
                color = colors.onSurfaceVariant,
            )
        }

        DkCard(contentPadding = PaddingValues(0.dp)) {
            DkArrowRow(
                title = stringResource(R.string.settings_about),
                summary = stringResource(R.string.settings_about_summary),
                leadingIcon = DkIcons.about,
                onClick = onOpenAbout,
            )
        }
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

@Composable
fun AboutScreen() {
    val colors = dkColors()

    DkCard(
        containerColor = colors.primaryContainer,
        contentPadding = PaddingValues(DkSpacing.xl),
    ) {
        DkText(
            text = stringResource(R.string.app_name),
            style = DkTextStyle.Headline,
            color = colors.onPrimaryContainer,
        )
        Spacer(modifier = Modifier.height(DkSpacing.xs))
        DkText(
            text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
            style = DkTextStyle.Caption,
            color = colors.onPrimaryContainer.copy(alpha = 0.7f),
        )
        Spacer(modifier = Modifier.height(DkSpacing.md))
        DkText(
            text = stringResource(R.string.about_desc),
            style = DkTextStyle.Body,
            color = colors.onPrimaryContainer,
        )
        Spacer(modifier = Modifier.height(DkSpacing.md))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(DkSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(DkSpacing.xs),
        ) {
            DkStatusTag(text = "Material 3", color = colors.onPrimaryContainer)
            DkStatusTag(text = "Miuix", color = colors.onPrimaryContainer)
        }
    }

    DkSection(title = stringResource(R.string.section_built_with)) {
        DkCard(contentPadding = PaddingValues(0.dp)) {
            TechRow("Jetpack Compose", stringResource(R.string.role_runtime))
            DkDivider()
            TechRow("Material 3 Expressive", stringResource(R.string.role_design_a))
            DkDivider()
            TechRow("Miuix", stringResource(R.string.role_design_b))
            DkDivider()
            TechRow("Material Color Utilities", stringResource(R.string.role_palette))
        }
    }

    DkSection(title = stringResource(R.string.section_license)) {
        DkCard {
            DkText(
                text = stringResource(R.string.license_name),
                style = DkTextStyle.Subtitle,
                color = colors.primary,
            )
            Spacer(modifier = Modifier.height(DkSpacing.xs))
            DkText(
                text = stringResource(R.string.license_body),
                style = DkTextStyle.Caption,
                color = colors.onSurfaceVariant,
            )
        }
    }

    DkSection(title = stringResource(R.string.section_acknowledgements)) {
        DkCard(contentPadding = PaddingValues(0.dp)) {
            TechRow("SukiSU Nova", stringResource(R.string.role_reference))
            DkDivider()
            TechRow("KernelSU", stringResource(R.string.role_lineage))
            DkDivider()
            TechRow("Miuix", stringResource(R.string.role_miuix))
        }
    }
}

@Composable
private fun TechRow(name: String, role: String) {
    DkRow(
        title = name,
        summary = role,
        trailing = {
            DkIcon(
                imageVector = DkIcons.check,
                tint = dkColors().primary,
                modifier = Modifier.size(DkSpacing.lg),
            )
        },
    )
}
