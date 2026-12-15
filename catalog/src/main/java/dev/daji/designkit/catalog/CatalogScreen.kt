package dev.daji.designkit.catalog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import dev.daji.designkit.ui.DkTextStyle
import dev.daji.designkit.ui.DkSwitchRow
import dev.daji.designkit.core.theme.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import dev.daji.designkit.ui.DkArrowRow
import dev.daji.designkit.ui.DkCard
import dev.daji.designkit.ui.DkChromeState
import dev.daji.designkit.ui.DkCodeBlock
import dev.daji.designkit.ui.DkEmptyState
import dev.daji.designkit.ui.DkGroupItem
import dev.daji.designkit.ui.DkIcons
import dev.daji.designkit.ui.DkScreen
import dev.daji.designkit.ui.DkSearchBar
import dev.daji.designkit.ui.DkSection
import dev.daji.designkit.ui.DkSpacing
import dev.daji.designkit.ui.DkText
import dev.daji.designkit.ui.dkColors

/** Resolve the searchable text in the current locale, including common names such as “开关”. */
private data class CatalogRow(
    val entry: DkCatalogEntry,
    val title: String,
    val category: String,
    val description: String,
)

@Composable
private fun catalogGroups(query: String): Map<DkCatalogSection, List<CatalogRow>> {
    val resources = LocalResources.current
    val rows = remember(resources, resources.configuration.locales) {
        DkCatalog.map { entry ->
            CatalogRow(
                entry = entry,
                title = resources.getString(entry.titleRes),
                category = resources.getString(entry.section.labelRes),
                description = resources.getString(entry.descriptionRes),
            )
        }
    }
    val term = query.trim()
    return remember(rows, term) {
        rows.filter { row ->
            term.isEmpty() ||
                row.entry.name.contains(term, ignoreCase = true) ||
                row.title.contains(term, ignoreCase = true) ||
                row.category.contains(term, ignoreCase = true) ||
                row.description.contains(term, ignoreCase = true)
        }.groupBy { it.entry.section }
    }
}

@Composable
fun CatalogPagerScreen(
    title: String,
    subtitle: String,
    listState: LazyListState,
    chromeState: DkChromeState?,
    onOpenComponent: (String) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    CatalogPagerScreen(title, subtitle, listState, chromeState, query, { query = it }, onOpenComponent)
}

/** Hoist the query above a replaceable theme subtree to preserve the filtered route. */
@Composable
fun CatalogPagerScreen(
    title: String,
    subtitle: String,
    listState: LazyListState,
    chromeState: DkChromeState?,
    query: String,
    onQueryChange: (String) -> Unit,
    onOpenComponent: (String) -> Unit,
) {
    val groups = catalogGroups(query)
    val focus = LocalFocusManager.current
    DkScreen(
        title = title,
        subtitle = subtitle,
        listState = listState,
        chromeState = chromeState,
        lazyContent = {
            item(key = "search") {
                CatalogSearch(query) {
                    onQueryChange(it)
                    chromeState?.bottomBarVisible = true
                    // A filter change can remove the first visible group. Keep the input in view.
                    listState.requestScrollToItem(0)
                }
            }
            if (groups.isEmpty()) {
                item(key = "empty") { CatalogEmpty() }
            }
            groups.forEach { (section, rows) ->
                item(key = "section:${section.name}", contentType = "heading") {
                    DkText(
                        rows.first().category, style = DkTextStyle.Label,
                        color = if (LocalDkUiMode.current == DkUiMode.Miuix) dkColors().onSurfaceVariant else dkColors().primary,
                        modifier = Modifier.padding(start = DkSpacing.lg, top = DkSpacing.xxl, bottom = DkSpacing.sm),
                    )
                }
                itemsIndexed(rows, key = { _, row -> row.entry.id }, contentType = { _, _ -> "entry" }) { index, row ->
                    DkGroupItem(index, rows.size) {
                        DkArrowRow(
                            title = row.title, summary = row.entry.name, leadingIcon = catalogIcon(row.entry.id),
                            onClick = { focus.clearFocus(); onOpenComponent(row.entry.id) },
                        )
                    }
                }
            }
        },
    )
}

/** Embedded directory for hosts which already own the scrolling container. */
@Composable
fun CatalogScreen(onOpenComponent: (String) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val groups = catalogGroups(query)
    CatalogSearch(query) { query = it }
    if (groups.isEmpty()) CatalogEmpty()
    groups.values.forEach { rows -> CatalogGroup(rows, onOpenComponent) }
}

@Composable
private fun CatalogSearch(query: String, onQueryChange: (String) -> Unit) {
    DkSearchBar(
        value = query,
        onValueChange = onQueryChange,
        placeholder = stringResource(R.string.catalog_search_placeholder),
        clearContentDescription = stringResource(R.string.catalog_clear_search),
    )
}

@Composable
private fun CatalogEmpty() {
    DkCard(modifier = Modifier.padding(top = DkSpacing.md)) {
        DkEmptyState(
            title = stringResource(R.string.catalog_no_match),
            description = stringResource(R.string.catalog_no_match_desc),
            icon = DkIcons.search,
        )
    }
}

@Composable
private fun CatalogGroup(
    rows: List<CatalogRow>,
    onOpenComponent: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focus = LocalFocusManager.current
    DkSection(title = rows.first().category, modifier = modifier) {
        Column {
            rows.forEachIndexed { index, row ->
                DkGroupItem(index = index, count = rows.size) {
                    DkArrowRow(
                        title = row.title,
                        summary = row.entry.name,
                        leadingIcon = catalogIcon(row.entry.id),
                        onClick = {
                            focus.clearFocus()
                            onOpenComponent(row.entry.id)
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun CatalogDetailContent(entry: DkCatalogEntry) {
    DkText(
        text = stringResource(entry.descriptionRes),
        modifier = Modifier.padding(horizontal = DkSpacing.xs),
        color = dkColors().onSurfaceVariant,
    )
    // The snippet is itself the working example on the code block page.
    if (entry.id != "code-block") {
        DkSection(title = stringResource(entry.titleRes)) {
            var compare by rememberSaveable(entry.id) { mutableStateOf(false) }
            val mode = LocalDkUiMode.current
            if (entry.id !in setOf("screen", "bottom-bar")) {
                DkGroupItem(0, 1) {
                    DkSwitchRow(stringResource(R.string.lab_contrast), compare, { compare = it })
                }
            }
            if (compare) DkText(if (mode == DkUiMode.Material) "Material 3" else "Miuix", style = DkTextStyle.Label)
            ComponentPreview(entry.id)
            if (compare) {
                val other = if (mode == DkUiMode.Material) DkUiMode.Miuix else DkUiMode.Material
                DkText(if (other == DkUiMode.Material) "Material 3" else "Miuix", style = DkTextStyle.Label)
                DkTheme(other) {
                    DkCard { ComponentPreview(entry.id) }
                }
            }
        }
    }
    DkSection(title = stringResource(R.string.catalog_code)) {
        DkCodeBlock(
            modifier = Modifier.fillMaxWidth(),
            code = entry.snippet,
            codeLabel = stringResource(R.string.catalog_kotlin),
            copyLabel = stringResource(R.string.catalog_copy),
        )
    }
}
