package dev.daji.designkit.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported

/**
 * Floating navigation bar.
 *
 * Glass mode delegates to [DkLiquidBottomBar], the 1:1 SukiSU `FloatingBottomBar` port: damped drag
 * physics, 1.2x press scale, lens indicator, edge stroke and contact shadow. Solid mode keeps the
 * same geometry, per-item press scale and no ripple (the bar owns the gesture; items are semantics
 * only), which fixes both the grey press square and the old centre drift.
 */
@Composable
fun DkBottomBar(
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
    val shape = CircleShape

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
            Box(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(shape)
                    .then(
                        if (glassActive) {
                            Modifier
                        } else {
                            Modifier
                                .background(colors.surfaceContainer)
                                .border(1.dp, colors.outline.copy(alpha = 0.18f), shape)
                        },
                    ),
            ) {
                if (glassActive) {
                    DkLiquidBottomBar(
                        selectedIndex = selectedIndex,
                        onSelected = onSelect,
                        backdrop = backdrop,
                        tabsCount = items.size,
                        accentColor = colors.primary,
                        tabContentColor = colors.onSurfaceVariant,
                        surfaceContainer = colors.surfaceContainer,
                        isDark = colors.background.luminance() < 0.4f,
                        modifier = Modifier.fillMaxWidth(),
                    ) { activateTab ->
                        items.forEachIndexed { index, item ->
                            DkFloatingBarItem(
                                selected = index == selectedIndex,
                                onClick = { activateTab(index) },
                                icon = item.icon,
                                label = item.label,
                                selectedColor = colors.primary,
                                unselectedColor = colors.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    DkSolidBottomBar(
                        items = items,
                        selectedIndex = selectedIndex,
                        onSelect = onSelect,
                        pageOffset = pageOffset,
                    )
                }
            }
        }
    }
}

@Composable
private fun DkSolidBottomBar(
    items: List<DkNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    pageOffset: Float,
) {
    val colors = dkColors()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val count = items.size
        val slot = maxWidth / count
        var pressedIndex by remember { mutableStateOf(-1) }

        Box(
            modifier = Modifier
                .offset(x = slot * pageOffset)
                .width(slot)
                .fillMaxHeight()
                .padding(4.dp)
                .clip(CircleShape)
                .background(colors.primaryContainer),
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(items.size) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        down.consume()
                        pressedIndex = ((down.position.x / size.width) * items.size)
                            .toInt()
                            .coerceIn(0, items.lastIndex)
                        var lastX = down.position.x
                        drag(down.id) { change ->
                            lastX = change.position.x
                            pressedIndex = ((lastX / size.width) * items.size)
                                .toInt()
                                .coerceIn(0, items.lastIndex)
                            change.consume()
                        }
                        pressedIndex = -1
                        onSelect(
                            ((lastX / size.width) * items.size)
                                .toInt()
                                .coerceIn(0, items.lastIndex),
                        )
                    }
                },
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val scale by animateFloatAsState(
                    targetValue = if (pressedIndex == index) 1.2f else 1f,
                    animationSpec = spring(),
                    label = "dk-bar-item-scale",
                )
                val contentColor = if (selected) {
                    colors.onPrimaryContainer
                } else {
                    colors.onSurfaceVariant
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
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
