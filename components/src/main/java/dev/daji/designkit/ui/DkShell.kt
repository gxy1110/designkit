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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.daji.designkit.core.theme.DkUiMode
import dev.daji.designkit.core.theme.LocalDkUiMode
import dev.daji.designkit.ui.liquid.lens
import dev.daji.designkit.ui.liquid.vibrancy
import kotlinx.coroutines.flow.distinctUntilChanged
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.blur
import top.yukonga.miuix.kmp.blur.drawBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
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
 * Shared chrome state for pager layouts: every tab page updates the same visibility flag so the
 * single floating bar outside the pager can hide/show with whichever page is scrolling.
 */
@Stable
class DkChromeState {
    var bottomBarVisible by mutableStateOf(true)
}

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
    chromeState: DkChromeState? = null,
    contentBottomPadding: Dp? = null,
    lazyContent: (LazyListScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val colors = dkColors()
    val chrome = chromeState ?: remember { DkChromeState() }

    LaunchedEffect(listState) {
        var lastAbsolute = 0
        snapshotFlow {
            listState.firstVisibleItemIndex * 100_000 + listState.firstVisibleItemScrollOffset
        }.collect { absolute ->
            val delta = absolute - lastAbsolute
            when {
                absolute < 24 -> chrome.bottomBarVisible = true
                delta > 30 -> chrome.bottomBarVisible = false
                delta < -30 -> chrome.bottomBarVisible = true
            }
            lastAbsolute = absolute
        }
    }

    val providedBackdrop = LocalDkBackdrop.current
    val ownBackdrop = if (providedBackdrop == null && isRuntimeShaderSupported()) {
        rememberLayerBackdrop()
    } else {
        null
    }
    val backdrop = providedBackdrop ?: ownBackdrop

    CompositionLocalProvider(
        LocalDkBottomBarVisible provides chrome.bottomBarVisible,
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
                        .then(if (ownBackdrop != null) Modifier.layerBackdrop(ownBackdrop) else Modifier),
                ) {
                DkTopBar(
                    title = title,
                    subtitle = subtitle,
                    onBack = onBack,
                    backContentDescription = backContentDescription,
                    listState = listState,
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
                        bottom = contentBottomPadding
                            ?: if (bottomBar != null) 120.dp else DkSpacing.xxl,
                    ),
                ) {
                    if (lazyContent != null) {
                        lazyContent()
                    } else {
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                content = content,
                            )
                        }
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
    listState: LazyListState,
) {
    // Read scroll in the draw/layer phase only. If this value is read during composition, every
    // scroll frame recomposes the header and the page slot, which is what made scrolling lag.
    val collapse = remember(listState) {
        derivedStateOf {
            (listState.firstVisibleItemScrollOffset / 240f).coerceIn(0f, 1f)
        }
    }
    var showSubtitle by remember(listState) { mutableStateOf(true) }
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemScrollOffset >= 120 }
            .distinctUntilChanged()
            .collect { collapsed -> showSubtitle = !collapsed }
    }
    val colors = dkColors()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawRect(
                    lerp(colors.background, colors.surfaceContainer, collapse.value),
                )
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(76.dp)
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
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        val c = collapse.value
                        val scale = 1f - 0.4f * c
                        scaleX = scale
                        scaleY = scale
                        transformOrigin = TransformOrigin(0f, 0.5f)
                    },
                style = DkTextStyle.Headline,
                fontSize = 34.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        AnimatedVisibility(
            visible = subtitle != null && showSubtitle,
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

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .drawBehind {
                    drawRect(colors.outline.copy(alpha = 0.14f * collapse.value))
                },
        )
    }
}

/**
 * Floating navigation bar, ported from SukiSU's `FloatingBottomBar`:
 * - equal-width slots keep the indicator and labels centred;
 * - the bar owns one gesture handler and the items only expose semantics, so no ripple square;
 * - liquid glass comes from `drawBackdrop` + vibrancy/lens when [glass] and a backdrop exist;
 * - the capsule follows [pageOffset] continuously, so a pager swipe moves it with the finger.
 */
@Composable
@Suppress("unused")
fun DkBottomBarLegacy(
    items: List<DkNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    glass: Boolean = true,
    pageOffset: Float = selectedIndex.toFloat(),
) {
    if (items.isEmpty()) return

    val colors = dkColors()
    val visible = LocalDkBottomBarVisible.current
    val backdrop = LocalDkBackdrop.current
    val glassActive = glass && backdrop != null && isRuntimeShaderSupported()

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = DkSpacing.xxl, vertical = DkSpacing.md),
            contentAlignment = Alignment.Center,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(CircleShape)
                    .then(
                        if (glassActive) {
                            Modifier.drawBackdrop(
                                backdrop = backdrop,
                                shape = { CircleShape },
                                effects = {
                                    padding = maxOf(padding, 40.dp.toPx())
                                    vibrancy()
                                    blur(4.dp.toPx(), 4.dp.toPx())
                                    lens(
                                        refractionHeight = 20.dp.toPx(),
                                        refractionAmount = 20.dp.toPx(),
                                    )
                                },
                                onDrawSurface = {
                                    drawRect(colors.surfaceContainer.copy(alpha = 0.42f))
                                },
                            )
                        } else {
                            Modifier.background(colors.surfaceContainer)
                        },
                    )
                    .border(1.dp, colors.outline.copy(alpha = 0.18f), CircleShape),
            ) {
                val count = items.size
                val slot = maxWidth / count
                var widthPx by remember { mutableStateOf(1) }
                var dragX by remember { mutableStateOf<Float?>(null) }

                val activeOffset = dragX?.let { x ->
                    (x / widthPx * count - 0.5f).coerceIn(0f, (count - 1).toFloat())
                } ?: pageOffset

                Box(
                    modifier = Modifier
                        .offset(x = slot * activeOffset)
                        .width(slot)
                        .fillMaxHeight()
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(
                            if (glassActive) {
                                colors.primary.copy(alpha = 0.18f)
                            } else {
                                colors.primaryContainer
                            },
                        ),
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .onSizeChanged { widthPx = it.width }
                        .pointerInput(items.size) {
                            awaitEachGesture {
                                val down = awaitFirstDown()
                                down.consume()
                                var lastX = down.position.x
                                drag(down.id) { change ->
                                    lastX = change.position.x
                                    dragX = lastX
                                    change.consume()
                                }
                                val target = ((lastX / size.width) * items.size)
                                    .toInt()
                                    .coerceIn(0, items.lastIndex)
                                dragX = null
                                onSelect(target)
                            }
                        },
                ) {
                    items.forEachIndexed { index, item ->
                        val selected = index == selectedIndex
                        val contentColor = when {
                            !selected -> colors.onSurfaceVariant
                            glassActive -> colors.primary
                            else -> colors.onPrimaryContainer
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .semantics(mergeDescendants = true) {
                                    role = Role.Tab
                                    this.selected = selected
                                    contentDescription = item.label
                                    onClick {
                                        onSelect(index)
                                        true
                                    }
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            DkIcon(
                                imageVector = item.icon,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                                tint = contentColor,
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            DkText(
                                text = item.label,
                                style = DkTextStyle.Caption,
                                color = contentColor,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}
