package dev.daji.designkit.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.daji.designkit.R
import dev.daji.designkit.core.theme.DkKeyColors
import dev.daji.designkit.core.theme.DkPaletteStyle
import dev.daji.designkit.core.theme.DkUiMode
import dev.daji.designkit.ui.DkArrowRow
import dev.daji.designkit.ui.DkCard
import dev.daji.designkit.ui.DkColorSwatches
import dev.daji.designkit.ui.DkDivider
import dev.daji.designkit.ui.DkIcon
import dev.daji.designkit.ui.DkIcons
import dev.daji.designkit.ui.DkRow
import dev.daji.designkit.ui.DkSection
import dev.daji.designkit.ui.DkSegmented
import dev.daji.designkit.ui.DkSpacing
import dev.daji.designkit.ui.DkStatusTag
import dev.daji.designkit.ui.DkSwitchRow
import dev.daji.designkit.ui.DkText
import dev.daji.designkit.ui.DkTextStyle
import dev.daji.designkit.ui.dkColors

@Composable
fun HomeScreen(
    onOpenCatalog: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val colors = dkColors()

    DkCard(
        containerColor = colors.primaryContainer,
        contentPadding = PaddingValues(DkSpacing.xl),
    ) {
        DkText(
            text = stringResource(R.string.home_hero_title),
            style = DkTextStyle.Headline,
            color = colors.onPrimaryContainer,
        )
        Spacer(modifier = Modifier.height(DkSpacing.sm))
        DkText(
            text = stringResource(R.string.home_hero_desc),
            style = DkTextStyle.Body,
            color = colors.onPrimaryContainer.copy(alpha = 0.85f),
        )
        Spacer(modifier = Modifier.height(DkSpacing.lg))
        Row(horizontalArrangement = Arrangement.spacedBy(DkSpacing.sm)) {
            DkStatusTag(text = stringResource(R.string.home_tag_styles), color = colors.onPrimaryContainer)
            DkStatusTag(text = stringResource(R.string.home_tag_codebase), color = colors.onPrimaryContainer)
        }
    }

    Spacer(modifier = Modifier.height(DkSpacing.md))
    Row(horizontalArrangement = Arrangement.spacedBy(DkSpacing.md)) {
        StatCard(value = "12+", label = stringResource(R.string.stats_components), modifier = Modifier.weight(1f))
        StatCard(value = "7", label = stringResource(R.string.stats_color_modes), modifier = Modifier.weight(1f))
    }
    Spacer(modifier = Modifier.height(DkSpacing.sm))
    Row(horizontalArrangement = Arrangement.spacedBy(DkSpacing.md)) {
        StatCard(value = "10", label = stringResource(R.string.stats_palette_styles), modifier = Modifier.weight(1f))
        StatCard(value = "24dp", label = stringResource(R.string.stats_card_radius), modifier = Modifier.weight(1f))
    }

    DkSection(title = stringResource(R.string.section_whats_inside)) {
        DkCard(contentPadding = PaddingValues(0.dp)) {
            InfoRow(
                title = stringResource(R.string.row_dual_title),
                summary = stringResource(R.string.row_dual_summary),
                tag = stringResource(R.string.tag_built_in),
            )
            DkDivider()
            InfoRow(
                title = stringResource(R.string.row_tokens_title),
                summary = stringResource(R.string.row_tokens_summary),
                tag = stringResource(R.string.tag_tokens),
            )
            DkDivider()
            InfoRow(
                title = stringResource(R.string.row_library_title),
                summary = stringResource(R.string.row_library_summary),
                tag = stringResource(R.string.tag_dk),
            )
        }
    }

    DkSection(title = stringResource(R.string.section_quick_actions)) {
        DkCard(contentPadding = PaddingValues(0.dp)) {
            DkArrowRow(
                title = stringResource(R.string.row_gallery_title),
                summary = stringResource(R.string.row_gallery_summary),
                leadingIcon = DkIcons.catalog,
                onClick = onOpenCatalog,
            )
            DkDivider()
            DkArrowRow(
                title = stringResource(R.string.row_theme_title),
                summary = stringResource(R.string.row_theme_summary),
                leadingIcon = DkIcons.settings,
                onClick = onOpenSettings,
            )
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier) {
    val colors = dkColors()
    DkCard(modifier = modifier, contentPadding = PaddingValues(DkSpacing.lg)) {
        DkText(text = value, style = DkTextStyle.Title, color = colors.primary)
        DkText(text = label, style = DkTextStyle.Caption, color = colors.onSurfaceVariant, maxLines = 1)
    }
}

@Composable
private fun InfoRow(title: String, summary: String, tag: String) {
    DkRow(
        title = title,
        summary = summary,
        trailing = { DkStatusTag(text = tag) },
    )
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

    DkSection(title = stringResource(R.string.settings_section_appearance)) {
        DkCard {
            DkText(text = stringResource(R.string.settings_ui_style), style = DkTextStyle.Label)
            Spacer(modifier = Modifier.height(DkSpacing.sm))
            DkSegmented(
                options = DkUiMode.entries,
                selected = uiMode,
                onSelect = onUiModeChange,
                label = {
                    when (it) {
                        DkUiMode.Material -> "Material"
                        DkUiMode.Miuix -> "Miuix"
                    }
                },
            )
            Spacer(modifier = Modifier.height(DkSpacing.md))
            DkText(
                text = stringResource(R.string.settings_ui_style_desc),
                style = DkTextStyle.Caption,
                color = colors.onSurfaceVariant,
            )
        }

        DkCard(contentPadding = PaddingValues(0.dp)) {
            DkSwitchRow(
                title = stringResource(R.string.settings_dark_mode),
                summary = stringResource(R.string.settings_dark_mode_summary),
                checked = dark,
                onCheckedChange = onDarkChange,
            )
        }

        DkCard(contentPadding = PaddingValues(0.dp)) {
            DkSwitchRow(
                title = stringResource(R.string.settings_glass_bar),
                summary = stringResource(R.string.settings_glass_bar_summary),
                checked = glassBar,
                onCheckedChange = onGlassBarChange,
            )
        }

        DkCard {
            DkText(text = stringResource(R.string.settings_seed_colour), style = DkTextStyle.Label)
            Spacer(modifier = Modifier.height(DkSpacing.md))
            DkColorSwatches(
                colorsList = DkKeyColors,
                selected = keyColor,
                onSelect = onKeyColorChange,
            )
            Spacer(modifier = Modifier.height(DkSpacing.md))
            DkText(
                text = stringResource(R.string.settings_seed_desc),
                style = DkTextStyle.Caption,
                color = colors.onSurfaceVariant,
            )
        }

        DkCard {
            DkText(text = stringResource(R.string.settings_palette_style), style = DkTextStyle.Label)
            Spacer(modifier = Modifier.height(DkSpacing.sm))
            val styles = listOf(
                DkPaletteStyle.TonalSpot,
                DkPaletteStyle.Vibrant,
                DkPaletteStyle.Expressive,
                DkPaletteStyle.Rainbow,
            )
            DkSegmented(
                options = styles,
                selected = if (paletteStyle in styles) paletteStyle else DkPaletteStyle.TonalSpot,
                onSelect = onPaletteStyleChange,
                label = { it.name },
            )
        }
    }

    DkSection(title = stringResource(R.string.settings_section_tokens)) {
        DkCard(contentPadding = PaddingValues(0.dp)) {
            TokenRow(stringResource(R.string.token_page_gutter), "24dp")
            DkDivider()
            TokenRow(stringResource(R.string.token_card_radius), "24dp")
            DkDivider()
            TokenRow(stringResource(R.string.token_spacing_step), "4dp")
            DkDivider()
            TokenRow(stringResource(R.string.token_touch_target), "48dp")
        }
    }

    DkSection(title = stringResource(R.string.settings_section_info)) {
        DkCard {
            DkText(text = stringResource(R.string.settings_language), style = DkTextStyle.Label)
            Spacer(modifier = Modifier.height(DkSpacing.sm))
            DkSegmented(
                options = listOf("en", "zh-CN"),
                selected = if (languageTag == "zh-CN") "zh-CN" else "en",
                onSelect = onLanguageChange,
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
            text = "DesignKit",
            style = DkTextStyle.Headline,
            color = colors.onPrimaryContainer,
        )
        Spacer(modifier = Modifier.height(DkSpacing.xs))
        DkText(
            text = stringResource(R.string.about_version),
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
        Row(horizontalArrangement = Arrangement.spacedBy(DkSpacing.sm)) {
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
            TechRow("Miuix 0.9.5", stringResource(R.string.role_design_b))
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
