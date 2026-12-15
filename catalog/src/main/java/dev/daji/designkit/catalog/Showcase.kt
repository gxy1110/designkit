package dev.daji.designkit.catalog

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.daji.designkit.core.theme.DkKeyColors
import dev.daji.designkit.core.theme.DkPaletteStyle
import dev.daji.designkit.ui.DkArrowRow
import dev.daji.designkit.ui.DkBottomBar
import dev.daji.designkit.ui.DkBottomSheet
import dev.daji.designkit.ui.DkButton
import dev.daji.designkit.ui.DkLoadingIndicator
import dev.daji.designkit.ui.DkButtonVariant
import dev.daji.designkit.ui.DkCard
import dev.daji.designkit.ui.DkColorSwatches
import dev.daji.designkit.ui.DkDialog
import dev.daji.designkit.ui.DkDropdown
import dev.daji.designkit.ui.DkEmptyState
import dev.daji.designkit.ui.DkGroupItem
import dev.daji.designkit.ui.DkIconButton
import dev.daji.designkit.ui.DkIcons
import dev.daji.designkit.ui.DkMotion
import dev.daji.designkit.ui.DkNavItem
import dev.daji.designkit.ui.DkRow
import dev.daji.designkit.ui.DkScreen
import dev.daji.designkit.ui.DkSearchBar
import dev.daji.designkit.ui.DkSearchableDropdown
import dev.daji.designkit.ui.DkSection
import dev.daji.designkit.ui.DkSegmented
import dev.daji.designkit.ui.DkSlider
import dev.daji.designkit.ui.DkSpacing
import dev.daji.designkit.ui.DkStatusTag
import dev.daji.designkit.ui.DkSwitch
import dev.daji.designkit.ui.DkSwitchRow
import dev.daji.designkit.ui.DkTabRow
import dev.daji.designkit.ui.DkText
import dev.daji.designkit.ui.DkTextField
import dev.daji.designkit.ui.DkTextStyle
import dev.daji.designkit.ui.dkColors
import kotlin.math.roundToInt

/** Live examples keep their state local. Trying a control never changes the host's preferences. */
@Composable
internal fun ComponentPreview(id: String) {
    key(id) {
        when (id) {
            "screen", "bottom-bar" -> NavigationPreview()
            "card" -> ExpandableCard()
            "section" -> DkSection(title = stringResource(R.string.section_controls)) {
                TogglePreview()
            }
            "group-item" -> Column {
                val labels = listOf(R.string.showcase_notifications, R.string.showcase_sounds, R.string.showcase_vibrate)
                labels.forEachIndexed { index, label ->
                    var checked by rememberSaveable { mutableStateOf(index != 1) }
                    DkGroupItem(index = index, count = labels.size) {
                        DkSwitchRow(stringResource(label), checked, { checked = it })
                    }
                }
            }
            "button" -> ButtonCounter()
            "switch" -> {
                var enabled by rememberSaveable { mutableStateOf(true) }
                DkCard(contentPadding = PaddingValues(0.dp)) {
                    DkRow(stringResource(R.string.showcase_notifications), trailing = {
                        DkSwitch(enabled, onCheckedChange = { enabled = it })
                    })
                }
            }
            "switch-row" -> TogglePreview()
            "segmented", "tab-row" -> ChoicePreview(segmented = id == "segmented")
            "slider" -> SliderPreview()
            "swatches" -> {
                var selected by rememberSaveable { mutableIntStateOf(DkKeyColors.first()) }
                DkCard {
                    DkColorSwatches(DkKeyColors, selected, { selected = it })
                    Spacer(Modifier.height(DkSpacing.sm))
                    DkText("#%06X".format(selected and 0xFFFFFF), style = DkTextStyle.Caption)
                }
            }
            "text-field" -> {
                var value by rememberSaveable { mutableStateOf("") }
                DkTextField(
                    value = value,
                    onValueChange = { value = it },
                    placeholder = stringResource(R.string.showcase_input_placeholder),
                    leadingIcon = DkIcons.person,
                )
            }
            "search-bar" -> {
                var query by rememberSaveable { mutableStateOf("") }
                DkSearchBar(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = stringResource(R.string.showcase_search_placeholder),
                    clearContentDescription = stringResource(R.string.catalog_clear_search),
                )
                val matches = DkCatalog.filter { it.name.contains(query.trim(), ignoreCase = true) }
                DkText(
                    text = matches.take(3).joinToString { it.name }.ifEmpty { stringResource(R.string.showcase_no_match) },
                    style = DkTextStyle.Caption,
                )
            }
            "dropdown" -> {
                var style by rememberSaveable { mutableStateOf(DkPaletteStyle.TonalSpot.name) }
                DkDropdown(
                    label = stringResource(R.string.showcase_select_label),
                    selected = style,
                    options = DkPaletteStyle.entries.map { it.name },
                    onSelect = { style = it },
                )
            }
            "searchable-dropdown" -> {
                val sections = DkCatalogSection.entries.map { stringResource(it.labelRes) }
                var selected by rememberSaveable { mutableIntStateOf(0) }
                DkSearchableDropdown(
                    label = stringResource(R.string.showcase_searchable_label),
                    selected = sections[selected],
                    options = sections,
                    maxVisibleOptions = 4,
                    onSelect = { selected = sections.indexOf(it) },
                    placeholder = stringResource(R.string.showcase_search_section),
                    clearContentDescription = stringResource(R.string.catalog_clear_search),
                    emptyText = stringResource(R.string.showcase_no_match),
                )
            }
            "dialog" -> DialogPreview()
            "bottom-sheet", "arrow-row" -> SheetPreview(asRow = id == "arrow-row")
            "status-tag" -> DkCard(modifier = Modifier.fillMaxWidth()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(DkSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(DkSpacing.sm),
                ) {
                    DkStatusTag(stringResource(R.string.showcase_active))
                    DkStatusTag(stringResource(R.string.showcase_synced), color = dkColors().onSurfaceVariant)
                    DkStatusTag(stringResource(R.string.showcase_error), color = dkColors().error)
                }
            }
            "empty-state" -> DkCard {
                DkEmptyState(
                    title = stringResource(R.string.showcase_empty_title),
                    description = stringResource(R.string.showcase_empty_desc),
                    icon = DkIcons.star,
                )
            }
            "code-block" -> Unit // Its own source is the live example.
            "row" -> DkCard(contentPadding = PaddingValues(0.dp)) {
                DkRow(
                    title = stringResource(R.string.showcase_plain_title),
                    summary = stringResource(R.string.showcase_plain_summary),
                    leadingIcon = DkIcons.person,
                )
            }
            else -> ExtraPreview(id)
        }
    }
}

@Composable
private fun ExpandableCard() {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val colors = dkColors()
    DkCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = colors.primaryContainer,
        onClick = { expanded = !expanded },
    ) {
        DkText(
            text = stringResource(if (expanded) R.string.showcase_collapse else R.string.showcase_expand),
            style = DkTextStyle.Subtitle,
            color = colors.onPrimaryContainer,
        )
        AnimatedVisibility(expanded) {
            DkText(stringResource(R.string.showcase_card_body), color = colors.onPrimaryContainer)
        }
    }
}

@Composable
private fun TogglePreview() {
    var checked by rememberSaveable { mutableStateOf(true) }
    DkCard(contentPadding = PaddingValues(0.dp)) {
        DkSwitchRow(
            title = stringResource(R.string.showcase_notifications),
            summary = stringResource(R.string.showcase_notifications_summary),
            checked = checked,
            onCheckedChange = { checked = it },
        )
    }
}

@Composable
private fun ButtonCounter() {
    var count by rememberSaveable { mutableIntStateOf(0) }
    var enabled by rememberSaveable { mutableStateOf(true) }
    var loading by rememberSaveable { mutableStateOf(false) }
    var icon by rememberSaveable { mutableStateOf(false) }
    var fill by rememberSaveable { mutableStateOf(false) }
    var label by rememberSaveable { mutableStateOf("") }
    var variant by rememberSaveable { mutableStateOf(DkButtonVariant.Primary) }
    val styles = listOf(R.string.lab_primary, R.string.lab_tonal, R.string.lab_text).map { stringResource(it) }
    DkCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DkSpacing.sm),
        ) {
            AnimatedContent(targetState = count, label = "counter") {
                DkText(it.toString(), style = DkTextStyle.Title)
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(DkSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(DkSpacing.sm),
            ) {
                if (loading) DkLoadingIndicator() else DkButton(
                    text = label.ifBlank { stringResource(R.string.showcase_add) }, onClick = { count++ },
                    modifier = if (fill) Modifier.fillMaxWidth() else Modifier,
                    variant = variant, enabled = enabled, leadingIcon = if (icon) DkIcons.star else null,
                )
                DkButton(
                    text = stringResource(R.string.showcase_subtract),
                    onClick = { count-- },
                    variant = DkButtonVariant.Tonal,
                )
                DkButton(
                    text = stringResource(R.string.showcase_reset),
                    onClick = { count = 0 },
                    variant = DkButtonVariant.Text,
                    enabled = count != 0,
                )
            }
            DkTextField(label, { label = it }, placeholder = stringResource(R.string.lab_label))
            DkSegmented(DkButtonVariant.entries, variant, { variant = it }) { styles[it.ordinal] }
            Column {
                DkSwitchRow(stringResource(R.string.lab_enabled), enabled, { enabled = it })
                DkSwitchRow(stringResource(R.string.lab_loading), loading, { loading = it })
                DkSwitchRow(stringResource(R.string.lab_icon), icon, { icon = it })
                DkSwitchRow(stringResource(R.string.lab_full), fill, { fill = it })
            }
        }
    }
}

@Composable
private fun ChoicePreview(segmented: Boolean) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val labels = listOf(R.string.showcase_day, R.string.showcase_week, R.string.showcase_month)
        .map { stringResource(it) }
    val descriptions = listOf(R.string.showcase_day_desc, R.string.showcase_week_desc, R.string.showcase_month_desc)
    DkCard {
        if (segmented) {
            DkSegmented(labels.indices.toList(), selected = tab, onSelect = { tab = it }, label = { labels[it] })
        } else {
            DkTabRow(tabs = labels, selectedIndex = tab, onSelect = { tab = it })
        }
        Spacer(Modifier.height(DkSpacing.sm))
        Crossfade(targetState = tab, animationSpec = tween(DkMotion.Short), label = "period") {
            DkText(stringResource(descriptions[it]), style = DkTextStyle.Caption)
        }
    }
}

@Composable
private fun SliderPreview() {
    var opacity by rememberSaveable { mutableFloatStateOf(0.65f) }
    DkCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DkText(stringResource(R.string.showcase_slider_label), modifier = Modifier.weight(1f))
            DkText("${(opacity * 100).roundToInt()}%", style = DkTextStyle.Label)
        }
        DkSlider(value = opacity, onValueChange = { opacity = it })
    }
}

@Composable
private fun DialogPreview() {
    var visible by rememberSaveable { mutableStateOf(false) }
    var saved by rememberSaveable { mutableStateOf(false) }
    DkButton(
        text = stringResource(if (saved) R.string.showcase_remove else R.string.showcase_save),
        onClick = { visible = true },
        leadingIcon = if (saved) DkIcons.check else DkIcons.star,
    )
    DkDialog(
        visible = visible,
        title = stringResource(if (saved) R.string.showcase_confirm_remove else R.string.showcase_confirm_save),
        message = stringResource(R.string.showcase_dialog_message),
        confirmLabel = stringResource(R.string.showcase_dialog_confirm),
        dismissLabel = stringResource(R.string.showcase_dialog_dismiss),
        onConfirm = {
            saved = !saved
            visible = false
        },
        onDismiss = { visible = false },
    )
}

@Composable
private fun SheetPreview(asRow: Boolean) {
    var visible by rememberSaveable { mutableStateOf(false) }
    val label = stringResource(R.string.showcase_open_sheet)
    if (asRow) {
        DkCard(contentPadding = PaddingValues(0.dp)) {
            DkArrowRow(title = label, leadingIcon = DkIcons.settings, onClick = { visible = true })
        }
    } else {
        DkButton(text = label, onClick = { visible = true })
    }
    DkBottomSheet(
        visible = visible,
        onDismiss = { visible = false },
        title = stringResource(R.string.showcase_sheet_heading),
    ) {
        DkText(stringResource(R.string.showcase_sheet_body), style = DkTextStyle.Caption)
        Spacer(Modifier.height(DkSpacing.lg))
        DkButton(
            text = stringResource(R.string.showcase_close),
            onClick = { visible = false },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** A separate window gives the example its own top bar, insets and glass capture layer. */
@Composable
private fun NavigationPreview() {
    var visible by rememberSaveable { mutableStateOf(false) }
    DkButton(
        text = stringResource(R.string.showcase_open_preview),
        onClick = { visible = true },
        leadingIcon = catalogIcon("screen"),
    )
    if (!visible) return

    Dialog(
        onDismissRequest = { visible = false },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        val sections = listOf(DkCatalogSection.Controls, DkCatalogSection.Inputs, DkCatalogSection.Lists)
        val icons = listOf("slider", "text-field", "group-item")
        val tabs = sections.mapIndexed { index, section ->
            DkNavItem(stringResource(section.labelRes), catalogIcon(icons[index]))
        }
        var page by rememberSaveable { mutableIntStateOf(0) }
        var glass by rememberSaveable { mutableStateOf(true) }
        val states = sections.map { rememberLazyListState() }
        val entries = DkCatalog.filter { it.section == sections[page] }
        DkScreen(
            title = tabs[page].label,
            actions = {
                DkIconButton(
                    imageVector = DkIcons.close,
                    contentDescription = stringResource(R.string.showcase_close),
                    onClick = { visible = false },
                )
            },
            listState = states[page],
            captureBackdrop = glass,
            bottomBar = {
                DkBottomBar(
                    items = tabs,
                    selectedIndex = page,
                    onSelect = { page = it },
                    glass = glass,
                )
            },
            lazyContent = {
                item(key = "glass") {
                    DkCard(contentPadding = PaddingValues(0.dp)) {
                        DkSwitchRow(
                            title = stringResource(R.string.showcase_glass),
                            checked = glass,
                            onCheckedChange = { glass = it },
                        )
                    }
                }
                entries.forEach { entry ->
                    item(key = entry.id) {
                        DkSection(title = stringResource(entry.titleRes)) {
                            ComponentPreview(entry.id)
                        }
                    }
                }
            },
        )
    }
}
