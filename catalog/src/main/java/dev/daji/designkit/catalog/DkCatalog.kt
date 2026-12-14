package dev.daji.designkit.catalog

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
    val titleRes: Int = section.labelRes,
)

val DkCatalog: List<DkCatalogEntry> = listOf(
    DkCatalogEntry(
        id = "screen",
        name = "DkScreen",
        section = DkCatalogSection.Foundation,
        titleRes = R.string.entry_title_screen,
        descriptionRes = R.string.entry_desc_screen,
        snippet = """
            DkScreen(title = "Settings") {
                DkSection("Appearance") {
                    DkCard { DkText("Theme") }
                }
            }
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "card",
        name = "DkCard",
        section = DkCatalogSection.Foundation,
        titleRes = R.string.entry_title_card,
        descriptionRes = R.string.entry_desc_card,
        snippet = """
            var expanded by rememberSaveable {
                mutableStateOf(false)
            }
            DkCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { expanded = !expanded },
            ) {
                DkText("Card title")
                AnimatedVisibility(expanded) {
                    DkText("Supporting copy")
                }
            }
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "section",
        name = "DkSection",
        section = DkCatalogSection.Foundation,
        titleRes = R.string.entry_title_section,
        descriptionRes = R.string.entry_desc_section,
        snippet = """
            DkSection("Appearance") {
                DkCard { DkText("Theme") }
            }
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "button",
        name = "DkButton",
        section = DkCatalogSection.Controls,
        titleRes = R.string.entry_title_button,
        descriptionRes = R.string.entry_desc_button,
        snippet = """
            var count by rememberSaveable {
                mutableIntStateOf(0)
            }
            DkButton(
                text = "+1",
                onClick = { count++ },
            )
            DkText(count.toString())
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "switch",
        name = "DkSwitch",
        section = DkCatalogSection.Controls,
        titleRes = R.string.entry_title_switch,
        descriptionRes = R.string.entry_desc_switch,
        snippet = """
            var enabled by rememberSaveable {
                mutableStateOf(true)
            }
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
        titleRes = R.string.entry_title_segmented,
        descriptionRes = R.string.entry_desc_segmented,
        snippet = """
            val periods = listOf("Day", "Week", "Month")
            var period by rememberSaveable {
                mutableStateOf(periods.first())
            }
            DkSegmented(
                options = periods,
                selected = period,
                onSelect = { period = it },
                label = { it },
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "slider",
        name = "DkSlider",
        section = DkCatalogSection.Controls,
        titleRes = R.string.entry_title_slider,
        descriptionRes = R.string.entry_desc_slider,
        snippet = """
            var opacity by rememberSaveable {
                mutableFloatStateOf(0.65f)
            }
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
        titleRes = R.string.entry_title_swatches,
        descriptionRes = R.string.entry_desc_swatches,
        snippet = """
            var keyColor by rememberSaveable {
                mutableIntStateOf(DkKeyColors.first())
            }
            DkColorSwatches(
                colorsList = DkKeyColors,
                selected = keyColor,
                onSelect = { keyColor = it },
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "text-field",
        name = "DkTextField",
        section = DkCatalogSection.Inputs,
        titleRes = R.string.entry_title_text_field,
        descriptionRes = R.string.entry_desc_text_field,
        snippet = """
            var name by rememberSaveable {
                mutableStateOf("")
            }
            DkTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = "Display name",
                leadingIcon = DkIcons.person,
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "search-bar",
        name = "DkSearchBar",
        section = DkCatalogSection.Inputs,
        titleRes = R.string.entry_title_search_bar,
        descriptionRes = R.string.entry_desc_search_bar,
        snippet = """
            var query by rememberSaveable {
                mutableStateOf("")
            }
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
        titleRes = R.string.entry_title_dropdown,
        descriptionRes = R.string.entry_desc_dropdown,
        snippet = """
            val options = DkPaletteStyle.entries
                .map { it.name }
            var style by rememberSaveable {
                mutableStateOf(options.first())
            }
            DkDropdown(
                label = "Palette style",
                selected = style,
                options = options,
                onSelect = { style = it },
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "searchable-dropdown",
        name = "DkSearchableDropdown",
        section = DkCatalogSection.Inputs,
        titleRes = R.string.entry_title_searchable_dropdown,
        descriptionRes = R.string.entry_desc_searchable_dropdown,
        snippet = """
            val groups = listOf(
                "Structure", "Controls", "Inputs",
                "Feedback", "Lists", "Navigation",
            )
            var group by rememberSaveable {
                mutableStateOf(groups.first())
            }
            DkSearchableDropdown(
                label = "Category",
                selected = group,
                options = groups,
                onSelect = { group = it },
                placeholder = "Search categories",
                maxVisibleOptions = 4,
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "dialog",
        name = "DkDialog",
        section = DkCatalogSection.Feedback,
        titleRes = R.string.entry_title_dialog,
        descriptionRes = R.string.entry_desc_dialog,
        snippet = """
            var open by rememberSaveable {
                mutableStateOf(false)
            }
            var saved by rememberSaveable {
                mutableStateOf(false)
            }
            DkButton(
                text = if (saved) "Saved" else "Save",
                onClick = { open = true },
                enabled = !saved,
            )
            DkDialog(
                visible = open,
                title = "Add to favorites?",
                message = "Preview only",
                confirmLabel = "OK",
                dismissLabel = "Cancel",
                onConfirm = {
                    saved = true
                    open = false
                },
                onDismiss = { open = false },
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "bottom-sheet",
        name = "DkBottomSheet",
        section = DkCatalogSection.Feedback,
        titleRes = R.string.entry_title_bottom_sheet,
        descriptionRes = R.string.entry_desc_bottom_sheet,
        snippet = """
            var open by rememberSaveable {
                mutableStateOf(false)
            }
            DkButton("Open", { open = true })
            DkBottomSheet(
                visible = open,
                onDismiss = { open = false },
                title = "Filters",
            ) {
                DkText("Sheet content")
                DkButton("Close", { open = false })
            }
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "status-tag",
        name = "DkStatusTag",
        section = DkCatalogSection.Feedback,
        titleRes = R.string.entry_title_status_tag,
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
        titleRes = R.string.entry_title_empty_state,
        descriptionRes = R.string.entry_desc_empty_state,
        snippet = """
            DkEmptyState(
                title = "Nothing here yet",
                description = "Star a component to see it here.",
                icon = DkIcons.star,
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "code-block",
        name = "DkCodeBlock",
        section = DkCatalogSection.Feedback,
        titleRes = R.string.entry_title_code_block,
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
        id = "group-item",
        name = "DkGroupItem",
        section = DkCatalogSection.Lists,
        titleRes = R.string.entry_title_group_item,
        descriptionRes = R.string.entry_desc_group_item,
        snippet = """
            val rows = listOf("Sound", "Vibration")
            Column {
                rows.forEachIndexed { index, title ->
                    DkGroupItem(index, rows.size) {
                        DkRow(title = title)
                    }
                }
            }
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "row",
        name = "DkRow",
        section = DkCatalogSection.Lists,
        titleRes = R.string.entry_title_row,
        descriptionRes = R.string.entry_desc_row,
        snippet = """
            DkRow(
                title = "Profile",
                summary = "Only visible to you",
                leadingIcon = DkIcons.person,
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "switch-row",
        name = "DkSwitchRow",
        section = DkCatalogSection.Lists,
        titleRes = R.string.entry_title_switch_row,
        descriptionRes = R.string.entry_desc_switch_row,
        snippet = """
            var enabled by rememberSaveable {
                mutableStateOf(true)
            }
            DkSwitchRow(
                title = "Notifications",
                checked = enabled,
                onCheckedChange = { enabled = it },
            )
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "arrow-row",
        name = "DkArrowRow",
        section = DkCatalogSection.Lists,
        titleRes = R.string.entry_title_arrow_row,
        descriptionRes = R.string.entry_desc_arrow_row,
        snippet = """
            var open by rememberSaveable {
                mutableStateOf(false)
            }
            DkArrowRow(
                title = "Open bottom sheet",
                leadingIcon = DkIcons.settings,
                onClick = { open = true },
            )
            DkBottomSheet(
                visible = open,
                title = "Settings",
                onDismiss = { open = false },
            ) {
                DkButton("Close", { open = false })
            }
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "tab-row",
        name = "DkTabRow",
        section = DkCatalogSection.Navigation,
        titleRes = R.string.entry_title_tab_row,
        descriptionRes = R.string.entry_desc_tab_row,
        snippet = """
            var tab by rememberSaveable {
                mutableIntStateOf(0)
            }
            val tabs = listOf("Day", "Week", "Month")
            DkTabRow(
                tabs = tabs,
                selectedIndex = tab,
                onSelect = { tab = it },
            )
            DkText(tabs[tab])
        """.trimIndent(),
    ),
    DkCatalogEntry(
        id = "bottom-bar",
        name = "DkBottomBar",
        section = DkCatalogSection.Navigation,
        titleRes = R.string.entry_title_bottom_bar,
        descriptionRes = R.string.entry_desc_bottom_bar,
        snippet = """
            var page by rememberSaveable {
                mutableIntStateOf(0)
            }
            val tabs = listOf(
                DkNavItem("Home", DkIcons.home),
                DkNavItem("Settings", DkIcons.settings),
            )
            DkScreen(
                title = tabs[page].label,
                bottomBar = {
                    DkBottomBar(
                        items = tabs,
                        selectedIndex = page,
                        onSelect = { page = it },
                    )
                },
            ) {
                DkText(tabs[page].label)
            }
        """.trimIndent(),
    ),
)

fun dkCatalogEntry(id: String): DkCatalogEntry? = DkCatalog.firstOrNull { it.id == id }
