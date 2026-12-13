package dev.daji.designkit.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.daji.designkit.ui.DkCard
import dev.daji.designkit.ui.DkChromeState
import dev.daji.designkit.ui.DkCodeBlock
import dev.daji.designkit.ui.DkDivider
import dev.daji.designkit.ui.DkEmptyState
import dev.daji.designkit.ui.DkIcons
import dev.daji.designkit.ui.DkRow
import dev.daji.designkit.ui.DkScreen
import dev.daji.designkit.ui.DkSearchBar
import dev.daji.designkit.ui.DkSection
import dev.daji.designkit.ui.DkSpacing
import dev.daji.designkit.ui.DkStatusTag
import dev.daji.designkit.ui.DkText
import dev.daji.designkit.ui.DkTextStyle
import dev.daji.designkit.ui.dkColors

/**
 * Lazy variant used by the pager: the catalog is the tallest page, so each showcase section and
 * each component group becomes its own `LazyColumn` item. Without this the whole page was one item
 * and every scroll frame had to lay out the entire column, which made scrolling feel glued.
 */
@Composable
fun CatalogPagerScreen(
    title: String,
    subtitle: String,
    listState: LazyListState,
    chromeState: DkChromeState,
    onOpenComponent: (String) -> Unit,
) {
    val colors = dkColors()
    var query by rememberSaveable { mutableStateOf("") }

    val sectionLabels = DkCatalogSection.entries
        .map { it to stringResource(it.labelRes) }
        .toMap()
    val normalized = query.trim()
    val filtered = remember(normalized, sectionLabels) {
        if (normalized.isEmpty()) {
            DkCatalog
        } else {
            DkCatalog.filter { entry ->
                entry.name.contains(normalized, ignoreCase = true) ||
                    sectionLabels[entry.section]?.contains(normalized, ignoreCase = true) == true
            }
        }
    }

    DkScreen(
        title = title,
        subtitle = subtitle,
        listState = listState,
        chromeState = chromeState,
        contentBottomPadding = 120.dp,
        lazyContent = {
            item {
                DkSearchBar(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = stringResource(R.string.catalog_search_placeholder),
                    clearContentDescription = stringResource(R.string.catalog_clear_search),
                )
            }

            if (normalized.isEmpty()) {
                showcaseSections.forEach { section ->
                    item { section() }
                }
            }

            item {
                DkText(
                    text = stringResource(R.string.catalog_all_components),
                    modifier = Modifier.padding(top = DkSpacing.xxl, bottom = DkSpacing.sm),
                    style = DkTextStyle.Label,
                    color = colors.primary,
                )
            }

            if (filtered.isEmpty()) {
                item {
                    DkCard {
                        DkEmptyState(
                            title = stringResource(R.string.catalog_no_match),
                            description = stringResource(R.string.catalog_no_match_desc),
                            icon = DkIcons.search,
                        )
                    }
                }
            } else {
                filtered.groupBy { it.section }.forEach { (section, entries) ->
                    item {
                        DkCard(
                            modifier = Modifier.padding(top = DkSpacing.sm),
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            entries.forEachIndexed { index, entry ->
                                DkRow(
                                    title = entry.name,
                                    summary = stringResource(entry.descriptionRes),
                                    leadingIcon = DkIcons.catalog,
                                    trailing = {
                                        DkStatusTag(text = sectionLabels[section].orEmpty())
                                    },
                                    onClick = { onOpenComponent(entry.id) },
                                )
                                if (index != entries.lastIndex) DkDivider()
                            }
                        }
                    }
                }
            }
        },
    )
}

/**
 * The searchable component directory.
 *
 * Every entry carries the snippet that a host would copy into its own screen, so the catalog is
 * the executable documentation of the component API rather than a static link list.
 */
@Composable
fun CatalogScreen(onOpenComponent: (String) -> Unit) {
    val colors = dkColors()
    var query by rememberSaveable { mutableStateOf("") }

    val sectionLabels = DkCatalogSection.entries
        .map { it to stringResource(it.labelRes) }
        .toMap()
    val normalized = query.trim()
    val filtered = remember(normalized, sectionLabels) {
        if (normalized.isEmpty()) {
            DkCatalog
        } else {
            DkCatalog.filter { entry ->
                entry.name.contains(normalized, ignoreCase = true) ||
                    sectionLabels[entry.section]?.contains(normalized, ignoreCase = true) == true
            }
        }
    }

    DkSearchBar(
        value = query,
        onValueChange = { query = it },
        modifier = Modifier.fillMaxWidth(),
        placeholder = stringResource(R.string.catalog_search_placeholder),
        clearContentDescription = stringResource(R.string.catalog_clear_search),
    )

    if (normalized.isEmpty()) {
        ShowcaseSections()
    }

    DkSection(title = stringResource(R.string.catalog_all_components)) {
        if (filtered.isEmpty()) {
            DkCard {
                DkEmptyState(
                    title = stringResource(R.string.catalog_no_match),
                    description = stringResource(R.string.catalog_no_match_desc),
                    icon = DkIcons.search,
                )
            }
        } else {
            filtered.groupBy { it.section }.forEach { (section, entries) ->
                DkCard(contentPadding = PaddingValues(0.dp)) {
                    entries.forEachIndexed { index, entry ->
                        DkRow(
                            title = entry.name,
                            summary = stringResource(entry.descriptionRes),
                            leadingIcon = DkIcons.catalog,
                            trailing = {
                                DkStatusTag(text = sectionLabels[section].orEmpty())
                            },
                            onClick = { onOpenComponent(entry.id) },
                        )
                        if (index != entries.lastIndex) DkDivider()
                    }
                }
            }
        }
    }
}

@Composable
fun CatalogDetailContent(entry: DkCatalogEntry) {
    val colors = dkColors()

    DkCard(contentPadding = PaddingValues(DkSpacing.xl)) {
        DkText(text = entry.name, style = DkTextStyle.Title)
        Spacer(modifier = Modifier.height(DkSpacing.xs))
        DkText(
            text = stringResource(entry.descriptionRes),
            style = DkTextStyle.Body,
            color = colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(DkSpacing.md))
        Row(horizontalArrangement = Arrangement.spacedBy(DkSpacing.sm)) {
            DkStatusTag(text = stringResource(entry.section.labelRes))
            DkStatusTag(text = stringResource(R.string.catalog_dk_tag))
        }
    }

    DkSection(title = stringResource(R.string.catalog_code)) {
        DkCodeBlock(
            code = entry.snippet,
            codeLabel = stringResource(R.string.catalog_kotlin),
            copyLabel = stringResource(R.string.catalog_copy),
        )
    }
}
