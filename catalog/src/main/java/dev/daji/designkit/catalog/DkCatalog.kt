package dev.daji.designkit.catalog

import dev.daji.designkit.catalog.R

/** Catalog grouping; the label lives in resources so the directory is translatable. */
enum class DkCatalogSection(val labelRes: Int) {
    Foundation(R.string.section_foundation),
    Controls(R.string.section_controls),
    Inputs(R.string.section_inputs),
    Feedback(R.string.section_feedback),
    Lists(R.string.section_lists),
    Navigation(R.string.section_navigation),
}

/** One documented component: a name, a category, a one-line purpose and a copyable snippet. */
data class DkCatalogEntry(
    val id: String,
    val name: String,
    val section: DkCatalogSection,
    val descriptionRes: Int,
    val snippet: String,
)

val DkCatalog: List<DkCatalogEntry> = listOf(
    DkCatalogEntry(
        id = "screen",
        name = "DkScreen",
        section = DkCatalogSection.Foundation,
        descriptionRes = R.string.entry_desc_screen,
        snippet = """
            DkScreen(
                title = "Settings",
                subtitle = "Theme, tokens and navigation",
                onBack = { navigator.pop() },
                bottomBar = { DkBottomBar(items, selected, onSelect) },
            ) {
                DkSection("APPEARANCE") { DkCard { /* rows */ } }
            }
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "card",
        name = "DkCard",
        section = DkCatalogSection.Foundation,
        descriptionRes = R.string.entry_desc_card,
        snippet = """
            DkCard(
                onClick = { open() },
                contentPadding = PaddingValues(DkSpacing.lg),
            ) {
                DkText("Card title", style = DkTextStyle.Subtitle)
                DkText("Supporting copy", style = DkTextStyle.Caption)
            }
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "section",
        name = "DkSection",
        section = DkCatalogSection.Foundation,
        descriptionRes = R.string.entry_desc_section,
        snippet = """
            DkSection("APPEARANCE") {
                DkCard { /* content */ }
            }
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "button",
        name = "DkButton",
        section = DkCatalogSection.Controls,
        descriptionRes = R.string.entry_desc_button,
        snippet = """
            DkButton(
                text = "Primary action",
                onClick = { },
                leadingIcon = DkIcons.check,
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "switch",
        name = "DkSwitch",
        section = DkCatalogSection.Controls,
        descriptionRes = R.string.entry_desc_switch,
        snippet = """
            DkSwitch(
                checked = enabled,
                onCheckedChange = { enabled = it },
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "segmented",
        name = "DkSegmented",
        section = DkCatalogSection.Controls,
        descriptionRes = R.string.entry_desc_segmented,
        snippet = """
            DkSegmented(
                options = DkUiMode.entries,
                selected = uiMode,
                onSelect = onUiModeChange,
                label = { it.name },
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "slider",
        name = "DkSlider",
        section = DkCatalogSection.Controls,
        descriptionRes = R.string.entry_desc_slider,
        snippet = """
            DkSlider(
                value = opacity,
                onValueChange = { opacity = it },
                valueRange = 0f..1f,
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "swatches",
        name = "DkColorSwatches",
        section = DkCatalogSection.Controls,
        descriptionRes = R.string.entry_desc_swatches,
        snippet = """
            DkColorSwatches(
                colorsList = DkKeyColors,
                selected = keyColor,
                onSelect = onKeyColorChange,
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "text-field",
        name = "DkTextField",
        section = DkCatalogSection.Inputs,
        descriptionRes = R.string.entry_desc_text_field,
        snippet = """
            DkTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = "Name",
                leadingIcon = DkIcons.person,
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "search-bar",
        name = "DkSearchBar",
        section = DkCatalogSection.Inputs,
        descriptionRes = R.string.entry_desc_search_bar,
        snippet = """
            DkSearchBar(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search components",
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "dropdown",
        name = "DkDropdown",
        section = DkCatalogSection.Inputs,
        descriptionRes = R.string.entry_desc_dropdown,
        snippet = """
            DkDropdown(
                label = "Palette style",
                selected = style,
                options = listOf("TonalSpot", "Vibrant", "Expressive"),
                onSelect = { style = it },
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "searchable-dropdown",
        name = "DkSearchableDropdown",
        section = DkCatalogSection.Inputs,
        descriptionRes = R.string.entry_desc_searchable_dropdown,
        snippet = """
            DkSearchableDropdown(
                label = "Section",
                selected = section,
                options = sections,
                onSelect = { section = it },
                placeholder = "Search sections",
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "dialog",
        name = "DkDialog",
        section = DkCatalogSection.Feedback,
        descriptionRes = R.string.entry_desc_dialog,
        snippet = """
            DkDialog(
                visible = showDialog,
                title = "Delete item?",
                message = "This cannot be undone.",
                confirmLabel = "Delete",
                dismissLabel = "Cancel",
                onConfirm = { },
                onDismiss = { showDialog = false },
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "bottom-sheet",
        name = "DkBottomSheet",
        section = DkCatalogSection.Feedback,
        descriptionRes = R.string.entry_desc_bottom_sheet,
        snippet = """
            DkBottomSheet(
                visible = showSheet,
                onDismiss = { showSheet = false },
                title = "Filters",
            ) {
                DkText("Sheet content")
                DkButton("Apply", onClick = { showSheet = false })
            }
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "tab-row",
        name = "DkTabRow",
        section = DkCatalogSection.Navigation,
        descriptionRes = R.string.entry_desc_tab_row,
        snippet = """
            DkTabRow(
                tabs = listOf("Overview", "Details", "Activity"),
                selectedIndex = tab,
                onSelect = { tab = it },
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "status-tag",
        name = "DkStatusTag",
        section = DkCatalogSection.Feedback,
        descriptionRes = R.string.entry_desc_status_tag,
        snippet = """
            DkStatusTag(text = "Active")
            DkStatusTag(text = "Error", color = dkColors().error)
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "empty-state",
        name = "DkEmptyState",
        section = DkCatalogSection.Feedback,
        descriptionRes = R.string.entry_desc_empty_state,
        snippet = """
            DkEmptyState(
                title = "Nothing here yet",
                description = "Install a module and it will appear here.",
                icon = DkIcons.star,
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "code-block",
        name = "DkCodeBlock",
        section = DkCatalogSection.Feedback,
        descriptionRes = R.string.entry_desc_code_block,
        snippet = """
            DkCodeBlock(
                code = "DkButton(\"OK\", onClick = {})",
                codeLabel = "KOTLIN",
                copyLabel = "Copy",
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "row",
        name = "DkRow",
        section = DkCatalogSection.Lists,
        descriptionRes = R.string.entry_desc_row,
        snippet = """
            DkRow(
                title = "Appearance",
                summary = "Theme and colours",
                leadingIcon = DkIcons.star,
                onClick = { open() },
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "switch-row",
        name = "DkSwitchRow",
        section = DkCatalogSection.Lists,
        descriptionRes = R.string.entry_desc_switch_row,
        snippet = """
            DkSwitchRow(
                title = "Dark mode",
                summary = "Independent of the system",
                checked = dark,
                onCheckedChange = { dark = it },
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "arrow-row",
        name = "DkArrowRow",
        section = DkCatalogSection.Lists,
        descriptionRes = R.string.entry_desc_arrow_row,
        snippet = """
            DkArrowRow(
                title = "About DesignKit",
                summary = "Version and license",
                leadingIcon = DkIcons.about,
                onClick = { navigator.push(DkRoute.About) },
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "bottom-bar",
        name = "DkBottomBar",
        section = DkCatalogSection.Navigation,
        descriptionRes = R.string.entry_desc_bottom_bar,
        snippet = """
            DkBottomBar(
                items = listOf(
                    DkNavItem("Home", DkIcons.home),
                    DkNavItem("Settings", DkIcons.settings),
                ),
                selectedIndex = page,
                onSelect = { page = it },
            )
        """.trimIndent(),
    ),
)

fun dkCatalogEntry(id: String): DkCatalogEntry? = DkCatalog.firstOrNull { it.id == id }
