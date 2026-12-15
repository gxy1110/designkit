package dev.daji.designkit.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import dev.daji.designkit.R
import dev.daji.designkit.catalog.DkCatalog
import dev.daji.designkit.catalog.DkCatalogSection
import dev.daji.designkit.ui.*

internal enum class Sample(val title: Int, val icon: ImageVector) {
    Search(R.string.sample_list, DkIcons.search),
    Form(R.string.sample_form, DkIcons.person),
    Detail(R.string.sample_detail, DkIcons.catalog),
}

@Composable
internal fun SampleContent(sample: Sample) {
    when (sample) {
        Sample.Search -> Unit // Search owns its lazy page.
        Sample.Form -> EditExample()
        Sample.Detail -> DetailExample()
    }
}

@Composable
internal fun SearchExample(title: String, back: String, list: LazyListState, onBack: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var section by rememberSaveable { mutableStateOf<DkCatalogSection?>(null) }
    val labels = DkCatalogSection.entries.associateWith { stringResource(it.labelRes) }
    val titles = DkCatalog.associate { it.id to stringResource(it.titleRes) }
    val all = stringResource(R.string.sample_all)
    val matches = DkCatalog.filter {
        (section == null || section == it.section) &&
            (it.name.contains(query.trim(), true) || titles.getValue(it.id).contains(query.trim(), true))
    }
    DkScreen(title, listState = list, onBack = onBack, backContentDescription = back, lazyContent = {
        item("filters") {
            Column {
                DkSearchBar(query, { query = it; list.requestScrollToItem(0) },
                    placeholder = stringResource(R.string.sample_search),
                    clearContentDescription = stringResource(R.string.sample_clear))
                DkChipGroup(listOf(null) + DkCatalogSection.entries, section, { section = it; list.requestScrollToItem(0) },
                    modifier = Modifier.padding(vertical = DkSpacing.sm)) { labels[it] ?: all }
            }
        }
        if (matches.isEmpty()) item("empty") {
            DkEmptyState(stringResource(R.string.sample_empty), stringResource(R.string.sample_search), icon = DkIcons.search)
            DkButton(stringResource(R.string.sample_clear), { section = null; query = "" })
        }
        itemsIndexed(matches, key = { _, entry -> entry.id }) { index, item ->
            DkGroupItem(index, matches.size) { DkRow(item.name, summary = titles.getValue(item.id)) }
        }
    })
}

@Composable
private fun EditExample() {
    var name by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var saved by rememberSaveable { mutableStateOf(false) }
    val valid = name.trim().length >= 2
    DkCard {
        DkFormField(
            stringResource(R.string.sample_name), name, { name = it; saved = false },
            errorText = if (name.isNotEmpty() && !valid) stringResource(R.string.sample_error) else null,
        )
        Spacer(Modifier.height(DkSpacing.md))
        DkTextArea(note, { note = it; saved = false }, stringResource(R.string.sample_note))
        DkButton(stringResource(R.string.sample_save), { saved = true },
            Modifier.fillMaxWidth().padding(top = DkSpacing.md), enabled = valid && !saved)
    }
    if (saved) DkSnackbar(stringResource(R.string.sample_saved), { saved = false }, Modifier.padding(top = DkSpacing.md))
}

@Composable
private fun DetailExample() {
    val tasks = listOf("Miuix", "Material 3", "TalkBack", "RTL")
    var mask by rememberSaveable { mutableIntStateOf(3) }
    val completed = tasks.filterIndexed { index, _ -> mask and (1 shl index) != 0 }.toSet()
    DkCard {
        DkText(stringResource(R.string.sample_progress), style = DkTextStyle.Subtitle)
        DkText("${completed.size} / ${tasks.size}", style = DkTextStyle.Headline)
        DkProgressBar(completed.size.toFloat() / tasks.size, Modifier.padding(top = DkSpacing.sm))
    }
    DkSection(stringResource(R.string.sample_details)) {
        DkMultiSelect(tasks, completed, { selected ->
            mask = selected.sumOf { 1 shl tasks.indexOf(it) }
        }) { it }
        DkBanner(stringResource(R.string.sample_details), stringResource(R.string.sample_tip))
    }
}
