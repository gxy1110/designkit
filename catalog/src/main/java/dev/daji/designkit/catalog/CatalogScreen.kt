package dev.daji.designkit.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.daji.designkit.ui.DkButton
import dev.daji.designkit.ui.DkButtonVariant
import dev.daji.designkit.ui.DkCard
import dev.daji.designkit.ui.DkDivider
import dev.daji.designkit.ui.DkEmptyState
import dev.daji.designkit.ui.DkIcon
import dev.daji.designkit.ui.DkIcons
import dev.daji.designkit.ui.DkRow
import dev.daji.designkit.ui.DkSection
import dev.daji.designkit.ui.DkSpacing
import dev.daji.designkit.ui.DkStatusTag
import dev.daji.designkit.ui.DkSwitchRow
import dev.daji.designkit.ui.DkText
import dev.daji.designkit.ui.DkTextStyle
import dev.daji.designkit.ui.dkColors

/**
 * The component gallery. It is a separate module on purpose: a host app can ship the
 * `:catalog` only in debug builds without pulling the demo screens into release.
 */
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
