package dev.daji.designkit.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.daji.designkit.core.theme.DkUiMode
import dev.daji.designkit.core.theme.LocalDkUiMode
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported

data class DkNavItem(
    val label: String,
    val icon: ImageVector,
)

/** Whether the bottom bar should currently be on screen. Published by [DkScreen]. */
val LocalDkBottomBarVisible = staticCompositionLocalOf { true }

/** Page capture used by Miuix glass surfaces; null when the device or theme cannot sample. */
val LocalDkBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

/**
 * The page shell: collapsing large title, one scrollable content column and an optional floating
 * bottom bar. It owns edge-to-edge insets, scroll-driven chrome and the back affordance, so screens
 * never think about status bars, insets or bar visibility.
 */
@Composable
fun DkScreen(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    backContentDescription: String = "Back",
    listState: LazyListState = rememberLazyListState(),
    bottomBar: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = dkColors()
    var barVisible by remember(listState) { mutableStateOf(true) }

    val collapse by remember(listState) {
        derivedStateOf {
            (listState.firstVisibleItemScrollOffset / 240f).coerceIn(0f, 1f)
        }
    }

    LaunchedEffect(listState) {
        var lastAbsolute = 0
        snapshotFlow {
            listState.firstVisibleItemIndex * 100_000 + listState.firstVisibleItemScrollOffset
        }.collect { absolute ->
            val delta = absolute - lastAbsolute
            when {
                absolute < 24 -> barVisible = true
                delta > 30 -> barVisible = false
                delta < -30 -> barVisible = true
            }
            lastAbsolute = absolute
        }
    }

    val mode = LocalDkUiMode.current
    val backdrop = if (mode == DkUiMode.Miuix && isRuntimeShaderSupported()) {
        rememberLayerBackdrop()
    } else {
        null
    }

    CompositionLocalProvider(
        LocalDkBottomBarVisible provides barVisible,
        LocalDkBackdrop provides backdrop,
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.background),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier),
            ) {
                DkTopBar(
                    title = title,
                    subtitle = subtitle,
                    onBack = onBack,
                    backContentDescription = backContentDescription,
                    collapse = collapse,
                )

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(
                        start = DkSpacing.page,
                        end = DkSpacing.page,
                        top = DkSpacing.md,
                        bottom = if (bottomBar != null) 120.dp else DkSpacing.xxl,
                    ),
                ) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            content = content,
                        )
                    }
                }
            }

            if (bottomBar != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                ) {
                    bottomBar()
                }
            }
        }
    }
}

@Composable
private fun DkTopBar(
    title: String,
    subtitle: String?,
    onBack: (() -> Unit)?,
    backContentDescription: String,
    collapse: Float,
) {
    val colors = dkColors()
    val background by animateColorAsState(
        targetValue = lerp(colors.background, colors.surfaceContainer, collapse),
        label = "dk-top-bar-color",
    )
    val barHeight = (76f - 20f * collapse).dp
    val titleSize = (34f - 14f * collapse).sp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(background),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(barHeight)
                .padding(horizontal = DkSpacing.page),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                DkIconButton(
                    imageVector = DkIcons.back,
                    contentDescription = backContentDescription,
                    onClick = onBack,
                    tint = colors.onBackground,
                )
                Spacer(modifier = Modifier.width(DkSpacing.xs))
            }
            DkText(
                text = title,
                modifier = Modifier.weight(1f),
                style = DkTextStyle.Headline,
                fontSize = titleSize,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        AnimatedVisibility(
            visible = subtitle != null && collapse < 0.5f,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            if (subtitle != null) {
                DkText(
                    text = subtitle,
                    modifier = Modifier.padding(
                        start = DkSpacing.page,
                        end = DkSpacing.page,
                        bottom = DkSpacing.sm,
                    ),
                    style = DkTextStyle.Caption,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        DkDivider(color = colors.outline.copy(alpha = 0.14f * collapse))
    }
}

/**
 * Floating navigation bar.
 *
 * In Miuix mode with a working glass backdrop it delegates to Miuix's `GlassNavigationBar`, which
 * owns the liquid-glass material and the sliding indicator. Otherwise it draws DesignKit's own
 * capsule with an animated indicator, so Material and unsupported devices keep the same geometry.
 * The bar slides away while the page scrolls down and returns on scroll up (see [DkScreen]).
 */
@Composable
fun DkBottomBar(
    items: List<DkNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    glass: Boolean = true,
) {
    val visible = LocalDkBottomBarVisible.current
    val backdrop = LocalDkBackdrop.current
    val useGlass = glass &&
        LocalDkUiMode.current == DkUiMode.Miuix &&
        backdrop != null &&
        isRuntimeShaderSupported()

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
    ) {
        if (useGlass) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DkSpacing.xxl, vertical = DkSpacing.md),
                contentAlignment = Alignment.Center,
            ) {
                GlassNavigationBar(
                    items.map { GlassNavigationItem(it.icon, it.label, it.label) },
                    selectedIndex,
                    onSelect,
                    backdrop,
                    Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth(),
                )
            }
        } else {
            DkCapsuleBottomBar(
                items = items,
                selectedIndex = selectedIndex,
                onSelect = onSelect,
            )
        }
    }
}

@Composable
private fun DkCapsuleBottomBar(
    items: List<DkNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val colors = dkColors()
    val shape = RoundedCornerShape(DkRadius.lg)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, colors.background),
                ),
            )
            .padding(horizontal = DkSpacing.xxl, vertical = DkSpacing.md),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .height(64.dp)
                .clip(shape)
                .background(colors.surfaceContainer.copy(alpha = 0.94f))
                .border(1.dp, colors.outline.copy(alpha = 0.18f), shape)
                .padding(6.dp),
        ) {
            val count = items.size.coerceAtLeast(1)
            val itemWidth = (maxWidth - 12.dp) / count
            val indicatorX by animateDpAsState(
                targetValue = itemWidth * selectedIndex.toFloat(),
                animationSpec = spring(),
                label = "dk-bottom-bar-indicator",
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorX)
                    .width(itemWidth)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(DkRadius.md))
                    .background(colors.primaryContainer),
            )

            Row(modifier = Modifier.fillMaxSize()) {
                items.forEachIndexed { index, item ->
                    val selected = index == selectedIndex
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { onSelect(index) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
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
}
