package dev.daji.designkit.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.daji.designkit.BuildConfig
import dev.daji.designkit.R
import dev.daji.designkit.catalog.DkCatalog
import dev.daji.designkit.core.theme.DkPaletteStyle
import dev.daji.designkit.core.theme.DkUiMode
import dev.daji.designkit.core.theme.LocalDkThemeConfig
import dev.daji.designkit.core.theme.LocalDkUiMode
import dev.daji.designkit.ui.DkArrowRow
import dev.daji.designkit.ui.DkCard
import dev.daji.designkit.ui.DkCardPress
import dev.daji.designkit.ui.DkGroupItem
import dev.daji.designkit.ui.DkIcons
import dev.daji.designkit.ui.DkRadius
import dev.daji.designkit.ui.DkSection
import dev.daji.designkit.ui.DkSpacing
import dev.daji.designkit.ui.DkText
import dev.daji.designkit.ui.DkTextStyle
import dev.daji.designkit.ui.dkColors
import dev.daji.designkit.ui.DkLayout
import dev.daji.designkit.ui.DkOpacity
import dev.daji.designkit.ui.DkDisplayType
import dev.daji.designkit.state.Appearance
import dev.daji.designkit.state.ChangeAppearance

@Composable
fun HomeScreen(
    appearance: Appearance,
    change: ChangeAppearance,
    onOpenCatalog: () -> Unit,
    onOpenSettings: () -> Unit,
    onExample: (String) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val compact = maxWidth / LocalDensity.current.fontScale < 310.dp
        val material = LocalDkUiMode.current == DkUiMode.Material
        Column {
            StatusCard(onOpenSettings, compact)
            Spacer(Modifier.height(DkSpacing.md))
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(if (material) DkSpacing.sm else DkSpacing.md),
            ) {
                StatCard(
                    DkCatalog.size,
                    stringResource(if (compact) R.string.nav_catalog else R.string.stats_components),
                    onOpenCatalog, Modifier.weight(1f).fillMaxHeight(),
                )
                StatCard(
                    DkPaletteStyle.entries.size, stringResource(R.string.stats_palette_styles),
                    onOpenSettings, Modifier.weight(1f).fillMaxHeight(),
                )
            }
        }
    }
    DkSection(stringResource(R.string.section_quick_actions)) {
        StyleSelector(appearance, change)
        Column {
            AppearanceSwitches(appearance, change, count = 3)
            DkGroupItem(2, 3) {
                DkArrowRow(
                    title = stringResource(R.string.row_theme_title),
                    leadingIcon = DkIcons.palette,
                    onClick = onOpenSettings,
                )
            }
        }
    }
    DkSection(stringResource(R.string.examples)) {
        Column {
            Sample.entries.forEachIndexed { index, sample ->
                DkGroupItem(index, Sample.entries.size) {
                    DkArrowRow(stringResource(sample.title), { onExample(sample.name) }, leadingIcon = sample.icon)
                }
            }
        }
    }
}

// Follows the native status card geometry in SukiSU's HomeMiuix and HomeMaterial.
// Both the badge and the subtitle report the actual configuration of this preview.
@Composable
private fun StatusCard(onClick: () -> Unit, compact: Boolean) {
    val colors = dkColors()
    val material = LocalDkUiMode.current == DkUiMode.Material
    val config = LocalDkThemeConfig.current
    val native = !material && config.keyColor == 0 && !config.colorMode.isMonet
    val container = when {
        material -> colors.primary
        native -> colors.positiveContainer
        else -> colors.primaryContainer
    }
    val foreground = when {
        material -> colors.onPrimary
        native -> colors.onPositiveContainer
        else -> colors.onPrimaryContainer
    }
    val accent = if (native) colors.positive else colors.primary
    DkCard(
        onClick = onClick,
        press = DkCardPress.Tilt,
        containerColor = container,
        cornerRadius = if (material) DkRadius.hero else DkRadius.lg,
        contentPadding = PaddingValues(0.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = DkLayout.statusHeight)
                .drawBehind {
                    if (material) drawRings(foreground.copy(alpha = 0.18f))
                    else {
                        // Keep the checkmark outside the text column as font scale increases.
                        val decorationScale = ((size.width - DkLayout.statusInset.toPx() - 180.dp.toPx() * fontScale) / 124.dp.toPx())
                            .coerceIn(0f, 1f)
                        if (decorationScale > 0.4f) scale(decorationScale, pivot = Offset(size.width, size.height)) {
                            drawCheck(if (native) colors.positiveDecoration else accent.copy(alpha = 0.8f))
                        }
                    }
                }
                .padding(DkLayout.statusInset),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(DkSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(DkSpacing.xs),
            ) {
                Badge(
                    if (material) "Material 3" else "Miuix",
                    if (native) accent else foreground,
                    if (native && !colors.isDark) colors.onPrimary else container,
                )
                Badge(
                    stringResource(if (colors.isDark) R.string.mode_dark else R.string.mode_light),
                    foreground.copy(alpha = 0.09f),
                    foreground,
                )
            }
            Column {
                Spacer(Modifier.height(DkSpacing.md))
                DkText(
                    text = stringResource(R.string.app_name),
                    style = DkTextStyle.Headline,
                    color = foreground,
                    fontWeight = if (material) FontWeight.Black else FontWeight.Bold,
                    fontSize = DkDisplayType.hero,
                    lineHeight = DkDisplayType.heroLine,
                )
                Spacer(Modifier.height(DkSpacing.xs))
                DkText(
                    text = stringResource(
                        if (compact) R.string.home_hero_compact else R.string.home_hero_desc,
                        BuildConfig.VERSION_NAME,
                    ),
                    fontFamily = FontFamily.Monospace,
                    style = DkTextStyle.Body,
                    color = foreground.copy(alpha = DkOpacity.Secondary),
                    fontSize = DkDisplayType.detail,
                )
            }
        }
    }
}

@Composable
private fun Badge(text: String, background: Color, foreground: Color) {
    DkText(
        text, style = DkTextStyle.Caption,
        color = foreground, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.background(background, CircleShape)
            .padding(horizontal = DkSpacing.md, vertical = DkSpacing.xs),
    )
}

private fun DrawScope.drawRings(tint: Color) {
    val center = Offset(size.width - 36.dp.toPx(), 32.dp.toPx())
    val stroke = 2.dp.toPx()
    drawCircle(tint, 112.dp.toPx(), center, style = Stroke(stroke))
    drawCircle(tint, 84.dp.toPx(), center, style = Stroke(
        width = stroke,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 8.dp.toPx())),
    ))
    drawCircle(tint, 56.dp.toPx(), center, style = Stroke(stroke))
    drawCircle(tint, 18.dp.toPx(), center)
}

private fun DrawScope.drawCheck(tint: Color) {
    val center = Offset(size.width - 48.dp.toPx(), size.height - 44.dp.toPx())
    val stroke = 12.dp.toPx()
    val vertex = center + Offset(-9.dp.toPx(), 18.dp.toPx())
    drawCircle(tint, 58.dp.toPx(), center, style = Stroke(stroke))
    drawLine(tint, center + Offset(-29.dp.toPx(), -2.dp.toPx()), vertex, stroke, StrokeCap.Round)
    drawLine(tint, vertex, center + Offset(28.dp.toPx(), -19.dp.toPx()), stroke, StrokeCap.Round)
}

@Composable
private fun StatCard(value: Int, label: String, onClick: () -> Unit, modifier: Modifier) {
    val material = LocalDkUiMode.current == DkUiMode.Material
    DkCard(
        modifier = modifier,
        onClick = onClick,
        press = DkCardPress.Sink,
        cornerRadius = DkRadius.tile,
        contentPadding = PaddingValues(0.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().heightIn(min = DkLayout.tileHeight).padding(DkLayout.tileInset),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            DkText(
                value.toString(), style = DkTextStyle.Title, color = dkColors().onSurface,
                fontSize = DkDisplayType.metric, lineHeight = 32.sp,
                fontWeight = if (material) FontWeight.ExtraBold else FontWeight.Bold,
            )
            DkText(label, style = DkTextStyle.Caption, fontSize = DkDisplayType.detail)
        }
    }
}
