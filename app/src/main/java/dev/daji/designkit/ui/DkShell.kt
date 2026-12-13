package dev.daji.designkit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import dev.daji.designkit.core.theme.DkUiMode
import dev.daji.designkit.core.theme.LocalDkUiMode

data class DkNavItem(
    val label: String,
    val icon: ImageVector,
)

/**
 * The page shell: large title, optional subtitle, one scrollable content column and an optional
 * bottom bar. It owns the edge-to-edge insets so screens never think about status bars.
 */
@Composable
fun DkScreen(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = dkColors()
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = DkSpacing.page)
                .padding(top = DkSpacing.xl, bottom = DkSpacing.md),
        ) {
            DkText(text = title, style = DkTextStyle.Headline, maxLines = 1)
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(DkSpacing.xs))
                DkText(
                    text = subtitle,
                    style = DkTextStyle.Caption,
                    color = colors.onSurfaceVariant,
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DkSpacing.page)
                .padding(bottom = DkSpacing.xxl),
            content = content,
        )

        bottomBar?.invoke()
    }
}

/**
 * Floating pill navigation bar. It deliberately does not use Material NavigationBar or the Miuix
 * bar: the shape, spacing and selected state are part of the DesignKit identity and stay identical
 * in both design languages.
 */
@Composable
fun DkBottomBar(
    items: List<DkNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = dkColors()
    val shape = RoundedCornerShape(DkRadius.lg)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = DkSpacing.xxl, vertical = DkSpacing.md),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .clip(shape)
                .background(colors.surfaceContainer)
                .border(1.dp, colors.outline.copy(alpha = 0.18f), shape)
                .padding(6.dp),
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(DkRadius.md))
                        .background(if (selected) colors.primaryContainer else colors.surfaceContainer)
                        .clickable { onSelect(index) }
                        .padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    DkIcon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        modifier = Modifier.size(22.dp),
                        tint = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    DkText(
                        text = item.label,
                        style = DkTextStyle.Caption,
                        color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** Small helper for the demo header badge. */
@Composable
fun DkModeBadge(modifier: Modifier = Modifier) {
    val mode = when (LocalDkUiMode.current) {
        DkUiMode.Material -> "Material 3"
        DkUiMode.Miuix -> "Miuix"
    }
    DkStatusTag(text = mode, modifier = modifier)
}
