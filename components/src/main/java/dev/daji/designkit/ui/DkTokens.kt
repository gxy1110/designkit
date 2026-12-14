package dev.daji.designkit.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.daji.designkit.core.theme.DkUiMode
import dev.daji.designkit.core.theme.LocalDkUiMode

/** The 4dp-based spacing scale. Every margin, gap and padding in DesignKit comes from here. */
object DkSpacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp
    val huge = 48.dp

    /** Horizontal page gutter used by every screen. */
    val page
        @Composable get() = if (LocalDkUiMode.current == DkUiMode.Miuix) md else lg
}

/** Corner radii. Cards are deliberately softer than the Material defaults. */
object DkRadius {
    val sm = 12.dp
    val md = 18.dp
    val lg = 24.dp
    val xl = 32.dp
    val hero = 28.dp
    val tile = 22.dp
    val pill = 100.dp
}

/** Fixed component sizes. */
object DkSize {
    val minTouchTarget = 48.dp
    val icon = 24.dp
    val smallIcon = 18.dp
    val bottomBar = 64.dp
    val swatch = 30.dp
}

/** Motion durations, in milliseconds. */
object DkMotion {
    const val Short = 150
    const val Medium = 280
    const val Long = 450
}
