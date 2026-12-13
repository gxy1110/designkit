package dev.daji.designkit.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.daji.designkit.core.theme.DkColorMode
import dev.daji.designkit.core.theme.DkKeyColors
import dev.daji.designkit.core.theme.DkPaletteStyle
import dev.daji.designkit.core.theme.DkUiMode
import dev.daji.designkit.core.theme.FallbackSeedColor
import dev.daji.designkit.ui.DkArrowRow
import dev.daji.designkit.ui.DkButton
import dev.daji.designkit.ui.DkButtonVariant
import dev.daji.designkit.ui.DkCard
import dev.daji.designkit.ui.DkColorSwatches
import dev.daji.designkit.ui.DkDivider
import dev.daji.designkit.ui.DkEmptyState
import dev.daji.designkit.ui.DkIcon
import dev.daji.designkit.ui.DkIcons
import dev.daji.designkit.ui.DkRow
import dev.daji.designkit.ui.DkScreen
import dev.daji.designkit.ui.DkSection
import dev.daji.designkit.ui.DkSegmented
import dev.daji.designkit.ui.DkSpacing
import dev.daji.designkit.ui.DkStatusTag
import dev.daji.designkit.ui.DkSwitch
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
            text = "DesignKit",
            style = DkTextStyle.Headline,
            color = colors.onPrimaryContainer,
        )
        Spacer(modifier = Modifier.height(DkSpacing.sm))
        DkText(
            text = "One screen, two design languages. Material 3 Expressive and Miuix share the same tokens, components and page code.",
            style = DkTextStyle.Body,
            color = colors.onPrimaryContainer.copy(alpha = 0.85f),
        )
        Spacer(modifier = Modifier.height(DkSpacing.lg))
        Row(horizontalArrangement = Arrangement.spacedBy(DkSpacing.sm)) {
            DkStatusTag(text = "2 styles", color = colors.onPrimaryContainer)
            DkStatusTag(text = "1 codebase", color = colors.onPrimaryContainer)
        }
    }

    Spacer(modifier = Modifier.height(DkSpacing.md))
    Row(horizontalArrangement = Arrangement.spacedBy(DkSpacing.md)) {
        StatCard(value = "12+", label = "Components", modifier = Modifier.weight(1f))
        StatCard(value = "7", label = "Color modes", modifier = Modifier.weight(1f))
    }
    Spacer(modifier = Modifier.height(DkSpacing.sm))
    Row(horizontalArrangement = Arrangement.spacedBy(DkSpacing.md)) {
        StatCard(value = "10", label = "Palette styles", modifier = Modifier.weight(1f))
        StatCard(value = "24dp", label = "Card radius", modifier = Modifier.weight(1f))
    }

    DkSection(title = "WHAT'S INSIDE") {
        DkCard(contentPadding = PaddingValues(0.dp)) {
            InfoRow(
                title = "Dual design languages",
                summary = "Swap Material and Miuix at runtime, no screen rewrite",
                tag = "Built in",
            )
            DkDivider()
            InfoRow(
                title = "Design tokens",
                summary = "Spacing, radius, type and colour roles in one place",
                tag = "Tokens",
            )
            DkDivider()
            InfoRow(
                title = "Component library",
                summary = "Cards, rows, buttons, switches, tags and navigation",
                tag = "Dk*",
            )
        }
    }

    DkSection(title = "QUICK ACTIONS") {
        DkCard(contentPadding = PaddingValues(0.dp)) {
            DkArrowRow(
                title = "Open component gallery",
                summary = "Every Dk component rendered in the current style",
                leadingIcon = DkIcons.catalog,
                onClick = onOpenCatalog,
            )
            DkDivider()
            DkArrowRow(
                title = "Tune the theme",
                summary = "Style, dark mode, seed colour and palette",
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
        DkText(text = label, style = DkTextStyle.Caption, color = colors.onSurfaceVariant)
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
fun CatalogScreen() {
    val colors = dkColors()
    var notifications by remember { mutableStateOf(true) }
    var analytics by remember { mutableStateOf(false) }

    DkSection(title = "BUTTONS") {
        DkCard {
            DkText(
                text = "Three emphasis levels, identical shape and motion.",
                style = DkTextStyle.Caption,
                color = colors.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(DkSpacing.md))
            Column(verticalArrangement = Arrangement.spacedBy(DkSpacing.sm)) {
                DkButton(
                    text = "Primary action",
                    onClick = {},
                    leadingIcon = DkIcons.check,
                    modifier = Modifier.fillMaxWidth(),
                )
                DkButton(
                    text = "Tonal action",
                    onClick = {},
                    variant = DkButtonVariant.Tonal,
                    modifier = Modifier.fillMaxWidth(),
                )
                DkButton(
                    text = "Text action",
                    onClick = {},
                    variant = DkButtonVariant.Text,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    DkSection(title = "CONTROLS") {
        DkCard(contentPadding = PaddingValues(0.dp)) {
            DkSwitchRow(
                title = "Notifications",
                summary = "Show a badge on the home screen",
                checked = notifications,
                onCheckedChange = { notifications = it },
            )
            DkDivider()
            DkSwitchRow(
                title = "Usage analytics",
                summary = "Off by default, always opt-in",
                checked = analytics,
                onCheckedChange = { analytics = it },
            )
        }
    }

    DkSection(title = "STATUS") {
        DkCard {
            Row(horizontalArrangement = Arrangement.spacedBy(DkSpacing.sm)) {
                DkStatusTag(text = "Active")
                DkStatusTag(text = "Synced", color = colors.primary)
                DkStatusTag(text = "Error", color = colors.error)
            }
            Spacer(modifier = Modifier.height(DkSpacing.md))
            DkText(
                text = "Tags use a 14% tint of the tone colour, so they follow the palette instead of hard-coded green/red.",
                style = DkTextStyle.Caption,
                color = colors.onSurfaceVariant,
            )
        }
    }

    DkSection(title = "ROWS") {
        DkCard(contentPadding = PaddingValues(0.dp)) {
            DkRow(
                title = "Arrow row",
                summary = "Navigation affordance",
                leadingIcon = DkIcons.star,
                onClick = {},
            )
            DkDivider()
            DkRow(
                title = "Plain row",
                summary = "No chevron when nothing happens",
                leadingIcon = DkIcons.person,
            )
        }
    }

    DkSection(title = "EMPTY STATE") {
        DkCard {
            DkEmptyState(
                title = "Nothing here yet",
                description = "Lists should explain the empty case instead of showing blank space.",
                icon = DkIcons.star,
            )
        }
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
    onOpenAbout: () -> Unit,
) {
    val colors = dkColors()

    DkSection(title = "APPEARANCE") {
        DkCard {
            DkText(text = "UI style", style = DkTextStyle.Label)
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
                text = "The same screen source renders through either theme.",
                style = DkTextStyle.Caption,
                color = colors.onSurfaceVariant,
            )
        }

        DkCard(contentPadding = PaddingValues(0.dp)) {
            DkSwitchRow(
                title = "Dark mode",
                summary = "Independent of the system setting",
                checked = dark,
                onCheckedChange = onDarkChange,
            )
        }

        DkCard {
            DkText(text = "Seed colour", style = DkTextStyle.Label)
            Spacer(modifier = Modifier.height(DkSpacing.md))
            DkColorSwatches(
                colorsList = DkKeyColors,
                selected = keyColor,
                onSelect = onKeyColorChange,
            )
            Spacer(modifier = Modifier.height(DkSpacing.md))
            DkText(
                text = "Material and Miuix both derive their full scheme from this seed.",
                style = DkTextStyle.Caption,
                color = colors.onSurfaceVariant,
            )
        }

        DkCard {
            DkText(text = "Palette style", style = DkTextStyle.Label)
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

    DkSection(title = "TOKENS") {
        DkCard(contentPadding = PaddingValues(0.dp)) {
            TokenRow("Page gutter", "24dp")
            DkDivider()
            TokenRow("Card radius", "24dp")
            DkDivider()
            TokenRow("Spacing step", "4dp")
            DkDivider()
            TokenRow("Minimum touch target", "48dp")
        }
    }

    DkSection(title = "INFO") {
        DkCard(contentPadding = PaddingValues(0.dp)) {
            DkArrowRow(
                title = "About DesignKit",
                summary = "Version, credits and license",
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
        trailing = { DkText(text = value, style = DkTextStyle.Caption, color = dkColors().primary) },
    )
}

@Composable
fun AboutScreen() {
    val colors = dkColors()

    DkCard(contentPadding = PaddingValues(DkSpacing.xl)) {
        DkText(text = "DesignKit", style = DkTextStyle.Headline)
        Spacer(modifier = Modifier.height(DkSpacing.xs))
        DkText(text = "Version 0.1.0 · template", style = DkTextStyle.Caption, color = colors.onSurfaceVariant)
        Spacer(modifier = Modifier.height(DkSpacing.md))
        DkText(
            text = "A dual-style Android UI foundation extracted from the SukiSU Nova manager, with every root, kernel and module feature removed.",
            style = DkTextStyle.Body,
            color = colors.onSurface,
        )
        Spacer(modifier = Modifier.height(DkSpacing.md))
        Row(horizontalArrangement = Arrangement.spacedBy(DkSpacing.sm)) {
            DkStatusTag(text = "Material 3")
            DkStatusTag(text = "Miuix")
        }
    }

    DkSection(title = "BUILT WITH") {
        DkCard(contentPadding = PaddingValues(0.dp)) {
            TechRow("Jetpack Compose", "UI runtime")
            DkDivider()
            TechRow("Material 3 Expressive", "Design language A")
            DkDivider()
            TechRow("Miuix 0.9.5", "Design language B")
            DkDivider()
            TechRow("Material Color Utilities", "Palette generation")
        }
    }

    DkSection(title = "LICENSE") {
        DkCard {
            DkText(
                text = "GPL-3.0-or-later",
                style = DkTextStyle.Subtitle,
                color = colors.primary,
            )
            Spacer(modifier = Modifier.height(DkSpacing.xs))
            DkText(
                text = "DesignKit is derived from SukiSU Nova (GPL-3.0-or-later). If you ship it inside an application, that application must comply with the GPL. The SukiSU artwork is not part of this template.",
                style = DkTextStyle.Caption,
                color = colors.onSurfaceVariant,
            )
        }
    }

    DkSection(title = "ACKNOWLEDGEMENTS") {
        DkCard(contentPadding = PaddingValues(0.dp)) {
            TechRow("SukiSU Nova", "Source of the reference UI")
            DkDivider()
            TechRow("KernelSU", "Original project lineage")
            DkDivider()
            TechRow("Miuix", "Miuix design language")
        }
    }
}

@Composable
private fun TechRow(name: String, role: String) {
    DkRow(
        title = name,
        summary = role,
        trailing = { DkIcon(DkIcons.check, tint = dkColors().primary, modifier = Modifier.size(DkSpacing.lg)) },
    )
}
