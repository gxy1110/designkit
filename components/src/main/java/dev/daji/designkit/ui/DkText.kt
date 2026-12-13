package dev.daji.designkit.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import dev.daji.designkit.core.theme.DkUiMode
import dev.daji.designkit.core.theme.LocalDkUiMode
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.Text as MiuixText

/** Type roles shared by both design languages. */
enum class DkTextStyle {
    Headline,
    Title,
    Subtitle,
    Body,
    Label,
    Caption,
}

/**
 * The only text primitive screens should use. It maps one role onto Material typography or
 * Miuix text styles, so switching [LocalDkUiMode] never changes a screen's own source.
 */
@Composable
fun DkText(
    text: String,
    modifier: Modifier = Modifier,
    style: DkTextStyle = DkTextStyle.Body,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    val colors = dkColors()
    val resolved = if (color == Color.Unspecified) {
        when (style) {
            DkTextStyle.Caption -> colors.onSurfaceVariant
            DkTextStyle.Label -> colors.primary
            else -> colors.onBackground
        }
    } else {
        color
    }

    when (LocalDkUiMode.current) {
        DkUiMode.Material -> Text(
            text = text,
            modifier = modifier,
            color = resolved,
            style = when (style) {
                DkTextStyle.Headline -> MaterialTheme.typography.headlineLarge
                DkTextStyle.Title -> MaterialTheme.typography.titleLarge
                DkTextStyle.Subtitle -> MaterialTheme.typography.titleMedium
                DkTextStyle.Body -> MaterialTheme.typography.bodyLarge
                DkTextStyle.Label -> MaterialTheme.typography.labelLarge
                DkTextStyle.Caption -> MaterialTheme.typography.bodySmall
            },
            maxLines = maxLines,
            overflow = overflow,
        )

        DkUiMode.Miuix -> MiuixText(
            text = text,
            modifier = modifier,
            color = resolved,
            fontSize = when (style) {
                DkTextStyle.Headline -> 34.sp
                DkTextStyle.Title -> 22.sp
                DkTextStyle.Subtitle -> 17.sp
                DkTextStyle.Body -> 15.sp
                DkTextStyle.Label -> 13.sp
                DkTextStyle.Caption -> 12.sp
            },
            fontWeight = when (style) {
                DkTextStyle.Headline -> FontWeight.Bold
                DkTextStyle.Title -> FontWeight.SemiBold
                DkTextStyle.Subtitle -> FontWeight.Medium
                else -> FontWeight.Normal
            },
            maxLines = maxLines,
            overflow = overflow,
        )
    }
}

/** Icon primitive so a screen passes a vector and never imports the platform icon twice. */
@Composable
fun DkIcon(
    imageVector: ImageVector,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    val resolvedTint = if (tint == Color.Unspecified) {
        when (LocalDkUiMode.current) {
            DkUiMode.Material -> androidx.compose.material3.LocalContentColor.current
            DkUiMode.Miuix -> top.yukonga.miuix.kmp.theme.LocalContentColor.current
        }
    } else {
        tint
    }

    when (LocalDkUiMode.current) {
        DkUiMode.Material -> Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            modifier = modifier.size(DkSize.icon),
            tint = resolvedTint,
        )

        DkUiMode.Miuix -> MiuixIcon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            modifier = modifier.size(DkSize.icon),
            tint = resolvedTint,
        )
    }
}

/** Hairline divider that reads correctly on both surfaces. */
@Composable
fun DkDivider(modifier: Modifier = Modifier, color: Color = dkColors().outline.copy(alpha = 0.18f)) {
    when (LocalDkUiMode.current) {
        DkUiMode.Material -> androidx.compose.material3.HorizontalDivider(modifier = modifier, color = color)
        DkUiMode.Miuix -> top.yukonga.miuix.kmp.basic.HorizontalDivider(modifier = modifier, color = color)
    }
}

/** Straightforward Material icon set used by the demo shell. */
object DkIcons {
    val home = Icons.Filled.Home
    val catalog = Icons.Filled.List
    val settings = Icons.Filled.Settings
    val about = Icons.Filled.Info
    val search = Icons.Filled.Search
    val star = Icons.Filled.Star
    val favorite = Icons.Filled.Favorite
    val check = Icons.Filled.Check
    val person = Icons.Filled.Person
    val warning = Icons.Filled.Warning
}
