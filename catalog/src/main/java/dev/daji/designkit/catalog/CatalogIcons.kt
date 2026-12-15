package dev.daji.designkit.catalog

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import dev.daji.designkit.ui.DkIcons
import dev.daji.designkit.ui.DkSize

// Small silhouettes of the controls, drawn on the same 24-unit grid. DkRow supplies the tint.
private val componentIcons by lazy {
    mapOf(
        "screen" to "M8 2.5H16Q19 2.5 19 5.5V18.5Q19 21.5 16 21.5H8Q5 21.5 5 18.5V5.5Q5 2.5 8 2.5Z M10 18H14",
        "card" to "M6 5H18Q22 5 22 9V15Q22 19 18 19H6Q2 19 2 15V9Q2 5 6 5Z M6 10H12 M6 14H17",
        "section" to "M3 4H11 M6 9H18Q21 9 21 12V17Q21 20 18 20H6Q3 20 3 17V12Q3 9 6 9Z",
        "button" to "M8 6H16A6 6 0 0 1 16 18H8A6 6 0 0 1 8 6Z M9 12H15",
        "switch" to "M8 6H16A6 6 0 0 1 16 18H8A6 6 0 0 1 8 6Z M13.7 12A2.3 2.3 0 1 0 18.3 12A2.3 2.3 0 1 0 13.7 12",
        "segmented" to "M8 6H16A6 6 0 0 1 16 18H8A6 6 0 0 1 8 6Z M12 6V18 M6 12H8 M16 12H18",
        "slider" to "M2.5 12H10 M18 12H21.5 M10 12A4 4 0 1 0 18 12A4 4 0 1 0 10 12",
        "swatches" to "M4 5H10V17A3 3 0 0 1 4 17Z M10 9L15 4L19 8L9 19 M15 14H21V20H7 M7 16.5V17",
        "text-field" to "M3 6H15 M9 6V18 M6 18H12 M19 4V20",
        "dropdown" to "M3 6H21 M6 11H18 M9 16L12 19L15 16",
        "searchable-dropdown" to "M2 9A6 6 0 1 0 14 9A6 6 0 1 0 2 9 M12.5 13.5L16 17 M16 7L19 10L22 7",
        "dialog" to "M6 4H18Q21 4 21 7V15Q21 18 18 18H12L7 21V18H6Q3 18 3 15V7Q3 4 6 4Z M7 9H17 M7 13H12",
        "bottom-sheet" to "M3 5V17Q3 20 6 20H18Q21 20 21 17V5 M3 14Q3 10 7 10H17Q21 10 21 14 M10 14H14",
        "status-tag" to "M8 6H16A6 6 0 0 1 16 18H8A6 6 0 0 1 8 6Z M7 12H7.5 M11 12H17",
        "empty-state" to "M3 13L7 5H17L21 13V17Q21 20 18 20H6Q3 20 3 17Z M3 13H8L10 15.5H14L16 13H21",
        "code-block" to "M7 7L2 12L7 17 M17 7L22 12L17 17 M14 4L10 20",
        "group-item" to "M7 3H17Q21 3 21 7V17Q21 21 17 21H7Q3 21 3 17V7Q3 3 7 3Z M3 9H21 M3 15H21",
        "row" to "M4 7H20 M4 12H20 M4 17H12",
        "switch-row" to "M3 10H8 M3 14H6 M14 8H18A4 4 0 0 1 18 16H14A4 4 0 0 1 14 8Z M18 12H18.2",
        "arrow-row" to "M3 10H12 M3 14H8 M17 8L21 12L17 16",
        "tab-row" to "M3 9H8 M11 9H14 M17 9H21 M3 15H8",
        "bottom-bar" to "M7 12H17A4.5 4.5 0 0 1 17 21H7A4.5 4.5 0 0 1 7 12Z M7 16.5H7.2 M12 16.5H12.2 M17 16.5H17.2 M4 4H20 M4 8H11",
    ).mapValues { (id, path) ->
        ImageVector.Builder(id, DkSize.icon, DkSize.icon, 24f, 24f)
            .addPath(
                pathData = PathParser().parsePathString(path).toNodes(),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }
}

internal fun catalogIcon(id: String): ImageVector = when (id) {
    "search-bar" -> DkIcons.search
    "checkbox" -> DkIcons.check
    "checkbox-row" -> DkIcons.catalog
    "radio-button" -> DkIcons.check
    "radio-row" -> DkIcons.catalog
    "filter-chip" -> DkIcons.search
    "chip-group" -> DkIcons.check
    "multi-select" -> DkIcons.catalog
    "form-field" -> DkIcons.person
    "password-field" -> DkIcons.person
    "number-field" -> DkIcons.person
    "text-area" -> DkIcons.person
    "color-picker" -> DkIcons.palette
    "progress-bar" -> DkIcons.about
    "loading-indicator" -> DkIcons.about
    "skeleton" -> DkIcons.about
    "badge" -> DkIcons.favorite
    "banner" -> DkIcons.about
    "warning-card" -> DkIcons.warning
    "result-state" -> DkIcons.about
    "error-state" -> DkIcons.warning
    "snackbar" -> DkIcons.about
    "expandable-card" -> DkIcons.home
    "avatar" -> DkIcons.person
    "navigation-rail" -> DkIcons.dock
    "bottom-action-bar" -> DkIcons.dock
    "floating-action-button" -> DkIcons.star
    "menu" -> DkIcons.catalog
    else -> componentIcons[id] ?: DkIcons.catalog
}
