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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.daji.designkit.ui.DkBottomSheet
import dev.daji.designkit.ui.DkButton
import dev.daji.designkit.ui.DkButtonVariant
import dev.daji.designkit.ui.DkCard
import dev.daji.designkit.ui.DkDialog
import dev.daji.designkit.ui.DkDivider
import dev.daji.designkit.ui.DkDropdown
import dev.daji.designkit.ui.DkEmptyState
import dev.daji.designkit.ui.DkIcons
import dev.daji.designkit.ui.DkRow
import dev.daji.designkit.ui.DkSearchableDropdown
import dev.daji.designkit.ui.DkSection
import dev.daji.designkit.ui.DkSlider
import dev.daji.designkit.ui.DkSpacing
import dev.daji.designkit.ui.DkStatusTag
import dev.daji.designkit.ui.DkSwitchRow
import dev.daji.designkit.ui.DkTabRow
import dev.daji.designkit.ui.DkText
import dev.daji.designkit.ui.DkTextField
import dev.daji.designkit.ui.DkTextStyle
import dev.daji.designkit.ui.dkColors
import kotlin.math.roundToInt

internal val showcaseSections: List<@Composable () -> Unit> = listOf(
    { ShowcaseButtons() },
    { ShowcaseControls() },
    { ShowcaseInputs() },
    { ShowcaseTabs() },
    { ShowcaseSelect() },
    { ShowcaseSearchable() },
    { ShowcaseSlider() },
    { ShowcaseSheet() },
    { ShowcaseStatus() },
    { ShowcaseRows() },
)

@Composable
internal fun ShowcaseSections() {
    showcaseSections.forEach { section -> section() }
}

@Composable
internal fun ShowcaseButtons() {
    val colors = dkColors()
    DkSection(title = stringResource(R.string.showcase_buttons_title)) {
        DkCard {
            DkText(
                text = stringResource(R.string.showcase_buttons_desc),
                style = DkTextStyle.Caption,
                color = colors.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(DkSpacing.md))
            Column(verticalArrangement = Arrangement.spacedBy(DkSpacing.sm)) {
                DkButton(
                    text = stringResource(R.string.showcase_primary),
                    onClick = {},
                    leadingIcon = DkIcons.check,
                    modifier = Modifier.fillMaxWidth(),
                )
                DkButton(
                    text = stringResource(R.string.showcase_tonal),
                    onClick = {},
                    variant = DkButtonVariant.Tonal,
                    modifier = Modifier.fillMaxWidth(),
                )
                DkButton(
                    text = stringResource(R.string.showcase_text),
                    onClick = {},
                    variant = DkButtonVariant.Text,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
internal fun ShowcaseControls() {
    var notifications by remember { mutableStateOf(true) }
    var analytics by remember { mutableStateOf(false) }

    DkSection(title = stringResource(R.string.showcase_controls_title)) {
        DkCard(contentPadding = PaddingValues(0.dp)) {
            DkSwitchRow(
                title = stringResource(R.string.showcase_notifications_title),
                summary = stringResource(R.string.showcase_notifications_summary),
                checked = notifications,
                onCheckedChange = { notifications = it },
            )
            DkDivider()
            DkSwitchRow(
                title = stringResource(R.string.showcase_analytics_title),
                summary = stringResource(R.string.showcase_analytics_summary),
                checked = analytics,
                onCheckedChange = { analytics = it },
            )
        }
    }
}

@Composable
internal fun ShowcaseInputs() {
    var text by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }

    DkSection(title = stringResource(R.string.showcase_inputs_title)) {
        DkCard {
            DkTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = stringResource(R.string.showcase_input_placeholder),
            )
            Spacer(modifier = Modifier.height(DkSpacing.md))
            DkButton(
                text = stringResource(R.string.showcase_open_dialog),
                onClick = { showDialog = true },
            )
        }
    }

    DkDialog(
        visible = showDialog,
        title = stringResource(R.string.showcase_dialog_title),
        message = stringResource(R.string.showcase_dialog_message),
        confirmLabel = stringResource(R.string.showcase_dialog_confirm),
        dismissLabel = stringResource(R.string.showcase_dialog_dismiss),
        onConfirm = { showDialog = false },
        onDismiss = { showDialog = false },
    )
}

@Composable
internal fun ShowcaseTabs() {
    var tab by remember { mutableStateOf(0) }
    val tabs = listOf(
        stringResource(R.string.showcase_tab_overview),
        stringResource(R.string.showcase_tab_details),
        stringResource(R.string.showcase_tab_activity),
    )

    DkSection(title = stringResource(R.string.showcase_tabs_title)) {
        DkCard {
            DkTabRow(tabs = tabs, selectedIndex = tab, onSelect = { tab = it })
            Spacer(modifier = Modifier.height(DkSpacing.sm))
            DkText(
                text = stringResource(R.string.showcase_tab_body),
                style = DkTextStyle.Caption,
                color = dkColors().onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun ShowcaseSelect() {
    var style by remember { mutableStateOf("TonalSpot") }

    DkSection(title = stringResource(R.string.showcase_select_title)) {
        DkDropdown(
            label = stringResource(R.string.showcase_select_label),
            selected = style,
            options = listOf("TonalSpot", "Vibrant", "Expressive", "Rainbow"),
            onSelect = { style = it },
        )
    }
}

@Composable
internal fun ShowcaseSearchable() {
    val options = listOf(
        stringResource(R.string.section_foundation),
        stringResource(R.string.section_controls),
        stringResource(R.string.section_inputs),
        stringResource(R.string.section_feedback),
        stringResource(R.string.section_lists),
        stringResource(R.string.section_navigation),
    )
    var selected by remember { mutableStateOf(options.first()) }

    DkSection(title = stringResource(R.string.showcase_searchable_title)) {
        DkSearchableDropdown(
            label = stringResource(R.string.showcase_searchable_label),
            selected = selected,
            options = options,
            onSelect = { selected = it },
            placeholder = stringResource(R.string.showcase_search_placeholder),
            emptyText = stringResource(R.string.showcase_no_match),
        )
    }
}

@Composable
internal fun ShowcaseSlider() {
    var opacity by remember { mutableStateOf(0.35f) }

    DkSection(title = stringResource(R.string.showcase_slider_title)) {
        DkCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                DkText(
                    text = stringResource(R.string.showcase_slider_label),
                    style = DkTextStyle.Label,
                )
                DkText(
                    text = "${(opacity * 100).roundToInt()}%",
                    style = DkTextStyle.Caption,
                    color = dkColors().primary,
                )
            }
            Spacer(modifier = Modifier.height(DkSpacing.sm))
            DkSlider(
                value = opacity,
                onValueChange = { opacity = it },
                valueRange = 0f..1f,
            )
        }
    }
}

@Composable
internal fun ShowcaseSheet() {
    var showSheet by remember { mutableStateOf(false) }

    DkSection(title = stringResource(R.string.showcase_sheet_title)) {
        DkCard {
            DkButton(
                text = stringResource(R.string.showcase_open_sheet),
                onClick = { showSheet = true },
            )
        }
    }

    DkBottomSheet(
        visible = showSheet,
        onDismiss = { showSheet = false },
        title = stringResource(R.string.showcase_sheet_heading),
    ) {
        DkText(
            text = stringResource(R.string.showcase_sheet_body),
            style = DkTextStyle.Caption,
            color = dkColors().onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(DkSpacing.lg))
        DkButton(
            text = stringResource(R.string.showcase_sheet_close),
            onClick = { showSheet = false },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun ShowcaseStatus() {    val colors = dkColors()

    DkSection(title = stringResource(R.string.showcase_status_title)) {
        DkCard {
            Row(horizontalArrangement = Arrangement.spacedBy(DkSpacing.sm)) {
                DkStatusTag(text = stringResource(R.string.showcase_active))
                DkStatusTag(text = stringResource(R.string.showcase_synced), color = colors.primary)
                DkStatusTag(text = stringResource(R.string.showcase_error), color = colors.error)
            }
            Spacer(modifier = Modifier.height(DkSpacing.md))
            DkText(
                text = stringResource(R.string.showcase_status_desc),
                style = DkTextStyle.Caption,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun ShowcaseRows() {
    DkSection(title = stringResource(R.string.showcase_rows_title)) {
        DkCard(contentPadding = PaddingValues(0.dp)) {
            DkRow(
                title = stringResource(R.string.showcase_arrow_title),
                summary = stringResource(R.string.showcase_arrow_summary),
                leadingIcon = DkIcons.star,
                onClick = {},
            )
            DkDivider()
            DkRow(
                title = stringResource(R.string.showcase_plain_title),
                summary = stringResource(R.string.showcase_plain_summary),
                leadingIcon = DkIcons.person,
            )
        }
    }

    DkSection(title = stringResource(R.string.showcase_empty_section)) {
        DkCard {
            DkEmptyState(
                title = stringResource(R.string.showcase_empty_title),
                description = stringResource(R.string.showcase_empty_desc),
                icon = DkIcons.star,
            )
        }
    }
}
