package dev.daji.designkit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button as MaterialButton
import androidx.compose.material3.Card as MaterialCard
import androidx.compose.material3.CardDefaults as MaterialCardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Switch as MaterialSwitch
import androidx.compose.material3.Text as MaterialText
import androidx.compose.material3.TextButton as MaterialTextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import dev.daji.designkit.core.theme.DkUiMode
import dev.daji.designkit.core.theme.LocalDkUiMode
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.basic.Text as MiuixText

/**
 * The standard DesignKit surface. One API, two implementations: Material 3 cards and Miuix
 * cards share the same 24dp radius and internal padding, so a screen never branches on style.
 */
@Composable
fun DkCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = Color.Unspecified,
    contentPadding: PaddingValues = PaddingValues(DkSpacing.lg),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = dkColors()
    val background = if (containerColor == Color.Unspecified) colors.surfaceContainer else containerColor
    val shape = RoundedCornerShape(DkRadius.lg)

    when (LocalDkUiMode.current) {
        DkUiMode.Material -> MaterialCard(
            modifier = modifier.then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
            ),
            shape = shape,
            colors = MaterialCardDefaults.cardColors(containerColor = background),
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }

        DkUiMode.Miuix -> MiuixCard(
            modifier = modifier,
            cornerRadius = DkRadius.lg,
            insideMargin = PaddingValues(0.dp),
            colors = MiuixCardDefaults.defaultColors(color = background),
            onClick = onClick,
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

/** A titled group of cards/rows. The label is the only place a screen should use the accent. */
@Composable
fun DkSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = DkSpacing.xxl),
    ) {
        DkText(
            text = title,
            modifier = Modifier.padding(start = DkSpacing.xs, bottom = DkSpacing.sm),
            style = DkTextStyle.Label,
            maxLines = 1,
        )
        Column(verticalArrangement = Arrangement.spacedBy(DkSpacing.md), content = content)
    }
}

enum class DkButtonVariant { Primary, Tonal, Text }

/** Standard action button. */
@Composable
fun DkButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: DkButtonVariant = DkButtonVariant.Primary,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    val colors = dkColors()

    when (LocalDkUiMode.current) {
        DkUiMode.Material -> {
            val content: @Composable RowScope.() -> Unit = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DkSpacing.sm),
                ) {
                    if (leadingIcon != null) {
                        DkIcon(leadingIcon, modifier = Modifier.size(DkSize.smallIcon))
                    }
                    MaterialText(text = text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            when (variant) {
                DkButtonVariant.Primary -> MaterialButton(
                    onClick = onClick,
                    modifier = modifier,
                    enabled = enabled,
                    content = content,
                )

                DkButtonVariant.Tonal -> FilledTonalButton(
                    onClick = onClick,
                    modifier = modifier,
                    enabled = enabled,
                    content = content,
                )

                DkButtonVariant.Text -> MaterialTextButton(
                    onClick = onClick,
                    modifier = modifier,
                    enabled = enabled,
                    content = content,
                )
            }
        }

        DkUiMode.Miuix -> when (variant) {
            DkButtonVariant.Primary -> MiuixButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                colors = MiuixButtonDefaults.buttonColorsPrimary(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DkSpacing.sm),
                ) {
                    if (leadingIcon != null) {
                        DkIcon(
                            leadingIcon,
                            modifier = Modifier.size(DkSize.smallIcon),
                            tint = colors.onPrimary,
                        )
                    }
                    MiuixText(
                        text = text,
                        color = colors.onPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                    )
                }
            }

            DkButtonVariant.Tonal -> MiuixButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                colors = MiuixButtonDefaults.buttonColors(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DkSpacing.sm),
                ) {
                    if (leadingIcon != null) {
                        DkIcon(
                            leadingIcon,
                            modifier = Modifier.size(DkSize.smallIcon),
                            tint = colors.primary,
                        )
                    }
                    MiuixText(
                        text = text,
                        color = colors.primary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                    )
                }
            }

            // Miuix has no true text-only button: its TextButton always paints a neutral
            // secondaryVariant pill. A plain clickable label keeps the "text" emphasis.
            DkButtonVariant.Text -> Box(
                modifier = modifier
                    .defaultMinSize(minHeight = DkSize.minTouchTarget)
                    .clip(RoundedCornerShape(DkRadius.pill))
                    .clickable(enabled = enabled, onClick = onClick)
                    .padding(horizontal = DkSpacing.lg, vertical = DkSpacing.sm),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DkSpacing.sm),
                ) {
                    if (leadingIcon != null) {
                        DkIcon(
                            leadingIcon,
                            modifier = Modifier.size(DkSize.smallIcon),
                            tint = if (enabled) colors.primary else colors.onSurfaceVariant,
                        )
                    }
                    MiuixText(
                        text = text,
                        color = if (enabled) colors.primary else colors.onSurfaceVariant,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun DkSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    when (LocalDkUiMode.current) {
        DkUiMode.Material -> MaterialSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled,
        )

        DkUiMode.Miuix -> MiuixSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled,
        )
    }
}

/**
 * Capsule slider drawn by DesignKit so both design languages get the same round thumb and pill
 * track (Material 3 Expressive's default thumb is a vertical bar, which reads very differently
 * next to Miuix). Gestures, RTL and accessibility progress semantics are handled here.
 */
@Composable
fun DkSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val colors = dkColors()
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    var widthPx by remember { mutableIntStateOf(1) }

    val span = (valueRange.endInclusive - valueRange.start).takeIf { it > 0f } ?: 1f
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val rtl = layoutDirection == LayoutDirection.Rtl

    fun valueAt(x: Float): Float {
        val rawFraction = (x / widthPx.toFloat()).coerceIn(0f, 1f)
        val logical = if (rtl) 1f - rawFraction else rawFraction
        return if (steps > 0) {
            val intervals = steps + 1
            val snapped = (logical * intervals).roundToInt().toFloat() / intervals
            valueRange.start + snapped * span
        } else {
            valueRange.start + logical * span
        }
    }

    val thumbSize = 22.dp
    val trackHeight = 8.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .onSizeChanged { widthPx = it.width }
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(value, valueRange, steps)
                if (enabled) {
                    setProgress { target ->
                        onValueChange(target.coerceIn(valueRange.start, valueRange.endInclusive))
                        onValueChangeFinished?.invoke()
                        true
                    }
                }
            }
            .pointerInput(enabled, valueRange, steps, layoutDirection) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    onValueChange(valueAt(down.position.x))
                    drag(down.id) { change ->
                        onValueChange(valueAt(change.position.x))
                        change.consume()
                    }
                    onValueChangeFinished?.invoke()
                }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .clip(CircleShape)
                .background(colors.surfaceContainerHigh),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction)
                .height(trackHeight)
                .clip(CircleShape)
                .background(if (enabled) colors.primary else colors.onSurfaceVariant.copy(alpha = 0.35f)),
        )

        val visualFraction = if (rtl) 1f - fraction else fraction
        val thumbOffset = with(density) {
            (widthPx * visualFraction).toDp()
        } - thumbSize / 2
        Box(
            modifier = Modifier
                .offset(x = thumbOffset.coerceAtLeast(0.dp))
                .size(thumbSize)
                .clip(CircleShape)
                .background(colors.surface)
                .border(
                    width = 3.dp,
                    color = if (enabled) colors.primary else colors.onSurfaceVariant.copy(alpha = 0.4f),
                    shape = CircleShape,
                ),
        )
    }
}

/** Small capsule that communicates a state, following the current key colour. */
@Composable
fun DkStatusTag(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = dkColors().primary,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(DkRadius.pill))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = DkSpacing.md, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color),
        )
        DkText(text = text, style = DkTextStyle.Caption, color = color, maxLines = 1)
    }
}

/** Pill selector. Used for binary/multi-state settings instead of a dropdown. */
@Composable
fun <T> DkSegmented(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    label: (T) -> String,
) {
    val colors = dkColors()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DkRadius.pill))
            .background(colors.surfaceContainerHigh)
            .padding(4.dp),
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(DkRadius.pill))
                    .background(if (isSelected) colors.surface else Color.Transparent)
                    .clickable { onSelect(option) }
                    .padding(vertical = DkSpacing.sm),
                contentAlignment = Alignment.Center,
            ) {
                DkText(
                    text = label(option),
                    style = DkTextStyle.Label,
                    color = if (isSelected) colors.primary else colors.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

/** Horizontal seed-colour picker. */
@Composable
fun DkColorSwatches(
    colorsList: List<Int>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = dkColors()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(DkSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        colorsList.forEach { argb ->
            val isSelected = argb == selected
            Box(
                modifier = Modifier
                    .size(DkSize.swatch)
                    .clip(CircleShape)
                    .background(Color(argb))
                    .border(
                        width = if (isSelected) 3.dp else 1.dp,
                        color = if (isSelected) colors.primary else colors.outline.copy(alpha = 0.35f),
                        shape = CircleShape,
                    )
                    .clickable { onSelect(argb) },
            )
        }
    }
}

/** Empty state used by list pages. */
@Composable
fun DkEmptyState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Filled.Star,
) {
    val colors = dkColors()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = DkSpacing.xxxl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(colors.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            DkIcon(icon, tint = colors.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.height(DkSpacing.md))
        DkText(text = title, style = DkTextStyle.Subtitle, color = colors.onSurface)
        Spacer(modifier = Modifier.height(DkSpacing.xs))
        DkText(
            text = description,
            style = DkTextStyle.Caption,
            color = colors.onSurfaceVariant,
        )
    }
}
