package dev.daji.designkit.catalog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.daji.designkit.ui.*

@Composable
internal fun ExtraPreview(id: String) {
    when (id) {
        "checkbox" -> {
            var checked by rememberSaveable { mutableStateOf(false) }
            DkCheckbox(checked, { checked = it }, stringResource(R.string.showcase_notifications))
        }
        "checkbox-row" -> {
            var checked by rememberSaveable { mutableStateOf(true) }
            DkCheckboxRow(stringResource(R.string.showcase_notifications), checked, { checked = it })
        }
        "radio-button" -> {
            val items = listOf(stringResource(R.string.showcase_day), stringResource(R.string.showcase_week))
            var index by rememberSaveable { mutableIntStateOf(0) }
            Row(Modifier.selectableGroup()) {
                items.forEachIndexed { i, title ->
                    DkRadioButton(index == i, { index = i }, title)
                    DkText(title, Modifier.align(Alignment.CenterVertically))
                }
            }
        }
        "radio-row" -> {
            val items = listOf(stringResource(R.string.showcase_day), stringResource(R.string.showcase_week))
            var index by rememberSaveable { mutableIntStateOf(0) }
            Column(Modifier.selectableGroup()) {
                items.forEachIndexed { i, title ->
                    DkGroupItem(i, items.size) {
                        DkRadioRow(title, index == i, { index = i })
                    }
                }
            }
        }
        "filter-chip" -> {
            var active by rememberSaveable { mutableStateOf(false) }
            DkFilterChip(stringResource(R.string.showcase_active), active, { active = !active })
        }
        "chip-group" -> {
            val items = listOf(stringResource(R.string.showcase_day), stringResource(R.string.showcase_week), stringResource(R.string.showcase_month))
            var index by rememberSaveable { mutableIntStateOf(0) }
            DkChipGroup(items.indices.toList(), index, { index = it }) { items[it] }
        }
        "multi-select" -> {
            val items = listOf(stringResource(R.string.showcase_day), stringResource(R.string.showcase_week), stringResource(R.string.showcase_month))
            var ids by rememberSaveable { mutableStateOf(listOf(0)) }
            DkMultiSelect(items.indices.toList(), ids.toSet(), { ids = it.toList() }) { items[it] }
        }
        "form-field" -> {
            var value by rememberSaveable { mutableStateOf("") }
            DkFormField(stringResource(R.string.lab_name), value, { value = it },
                errorText = if (value.length == 1) stringResource(R.string.lab_short) else null)
        }
        "password-field" -> {
            var draft by remember { mutableStateOf("") }
            DkPasswordField(draft, { draft = it }, stringResource(R.string.lab_password))
        }
        "number-field" -> {
            var value by rememberSaveable { mutableStateOf("25") }
            DkNumberField(value, { value = it }, 0..100)
        }
        "text-area" -> {
            var notes by rememberSaveable { mutableStateOf("") }
            DkTextArea(notes, { notes = it }, stringResource(R.string.lab_notes))
        }
        "color-picker" -> {
            var seed by rememberSaveable { mutableIntStateOf(0) }
            DkColorPicker(seed, { seed = it })
        }
        "progress-bar" -> {
            var value by rememberSaveable { mutableFloatStateOf(0.6f) }
            DkProgressBar(value)
            DkSlider(value, { value = it })
        }
        "loading-indicator" -> {
            DkLoadingIndicator()
        }
        "skeleton" -> {
            DkSkeleton(lines = 3)
        }
        "badge" -> {
            DkBadge(count = 128)
        }
        "banner" -> {
            DkBanner(stringResource(R.string.showcase_notifications), stringResource(R.string.lab_saved))
        }
        "warning-card" -> {
            DkWarningCard(stringResource(R.string.showcase_no_match))
        }
        "result-state" -> {
            DkResultState(stringResource(R.string.lab_saved), stringResource(R.string.showcase_notifications), success = true)
        }
        "error-state" -> {
            var done by rememberSaveable { mutableStateOf(false) }
            if (done) DkResultState(stringResource(R.string.lab_saved), stringResource(R.string.showcase_notifications), true)
            else DkErrorState(stringResource(R.string.showcase_error), stringResource(R.string.showcase_no_match), stringResource(R.string.lab_retry), { done = true })
        }
        "snackbar" -> {
            var visible by rememberSaveable { mutableStateOf(true) }
            if (visible) DkSnackbar(stringResource(R.string.lab_saved), { visible = false })
            else DkButton(stringResource(R.string.lab_save), { visible = true })
        }
        "expandable-card" -> {
            var open by rememberSaveable { mutableStateOf(false) }
            DkExpandableCard(stringResource(R.string.showcase_notifications), open, { open = it }) {
                DkText(stringResource(R.string.lab_notes))
            }
        }
        "avatar" -> {
            DkAvatar("DesignKit")
        }
        "navigation-rail" -> {
            val items = listOf(DkNavItem(stringResource(R.string.showcase_day), DkIcons.home), DkNavItem(stringResource(R.string.showcase_week), DkIcons.catalog))
            var page by rememberSaveable { mutableIntStateOf(0) }
            DkNavigationRail(items, page, { page = it }, Modifier.height(288.dp))
        }
        "bottom-action-bar" -> {
            var done by rememberSaveable { mutableStateOf(false) }
            DkBottomActionBar(if (done) stringResource(R.string.lab_saved) else stringResource(R.string.lab_save), { done = true }, enabled = !done) {
                DkButton(stringResource(R.string.lab_reset), { done = false }, variant = DkButtonVariant.Text)
            }
        }
        "floating-action-button" -> {
            var saved by rememberSaveable { mutableStateOf(false) }
            DkFloatingActionButton(if (saved) DkIcons.check else DkIcons.star, stringResource(R.string.lab_save), { saved = !saved })
        }
        "menu" -> {
            var open by rememberSaveable { mutableStateOf(false) }
            Box {
                DkButton(stringResource(R.string.lab_open), { open = true })
                DkMenu(open, { open = false }) {
                    DkRow(stringResource(R.string.lab_close), onClick = { open = false }, showArrow = false)
                }
            }
        }
        else -> error("Missing preview for $id")
    }
}
