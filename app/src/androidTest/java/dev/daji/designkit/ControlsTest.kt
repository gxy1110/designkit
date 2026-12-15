package dev.daji.designkit

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.daji.designkit.catalog.CatalogDetailContent
import dev.daji.designkit.catalog.DkCatalog
import dev.daji.designkit.core.theme.*
import dev.daji.designkit.ui.*
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ControlsTest {
    @get:Rule val compose = createComposeRule()

    @Test fun disablingExpandedDropdownClosesIt() {
        var enabled by mutableStateOf(true)
        var changes = 0
        compose.setContent {
            DkTheme {
                DkDropdown("Choose", "A", listOf("A", "B"), { changes++ }, enabled = enabled)
            }
        }
        compose.onNodeWithText("Choose").performClick()
        compose.onNodeWithText("B").assertExists()
        compose.runOnIdle { enabled = false }
        compose.onNodeWithText("B").assertDoesNotExist()
        compose.onNodeWithText("Choose").assertIsNotEnabled()
        assertEquals(0, changes)
    }

    @Test fun searchableListKeepsLastOptionReachable() {
        var result by mutableStateOf("A")
        compose.setContent {
            DkTheme {
                DkSearchableDropdown("Select", result, (1..8).map { "Item $it" }, { result = it }, maxVisibleOptions = 3)
            }
        }
        compose.onNodeWithText("Select").performClick()
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Item 8"))
        compose.onNodeWithText("Item 8").performClick()
        compose.runOnIdle { assertEquals("Item 8", result) }
    }

    @Test fun oneActionAndAccessibleTabs() {
        var count by mutableIntStateOf(0)
        var index by mutableIntStateOf(0)
        compose.setContent {
            DkTheme(DkUiMode.Miuix) {
                Column {
                    DkCheckboxRow("Check", count % 2 != 0, { count++ })
                    DkTabRow(listOf("One", "Two"), index, { index = it })
                }
            }
        }
        compose.onNodeWithText("Check").performClick().assertIsOn()
        assertEquals(1, count)
        compose.onNodeWithText("Two").performClick().assertIsSelected()
        compose.onNodeWithText("One").assertIsNotSelected()
        compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)).assertCountEquals(2)
    }

    @Test fun solidDockCommitsOnceAndCancelDoesNotNavigate() {
        var count = 0
        var page by mutableIntStateOf(0)
        compose.setContent {
            DkTheme {
                DkBottomBar(
                    listOf(DkNavItem("First", DkIcons.home), DkNavItem("Last", DkIcons.star)),
                    page, { page = it; count++ }, glass = false,
                )
            }
        }
        compose.onNodeWithText("Last").performTouchInput { down(center); cancel() }
        compose.runOnIdle { assertEquals(0, count) }
        compose.onNodeWithText("Last").performTouchInput { click() }
        compose.onNodeWithText("Last").assertIsSelected()
        compose.runOnIdle { assertEquals(1, count) }
    }

    @Test fun disabledNavigationIgnoresTaps() {
        var count = 0
        var enabled by mutableStateOf(false)
        compose.setContent {
            DkTheme { DkArrowRow("Privacy", { count++ }, enabled = enabled) }
        }
        compose.onNodeWithText("Privacy").assertIsNotEnabled().performTouchInput { click() }
        compose.runOnIdle { assertEquals(0, count); enabled = true }
        compose.onNodeWithText("Privacy").performClick()
        compose.runOnIdle { assertEquals(1, count) }
    }

    @Test fun formShowsValidationAndSubmitsOnce() {
        var saved = 0
        compose.setContent {
            DkTheme {
                var name by remember { mutableStateOf("") }
                val valid = name.length >= 2
                Column {
                    DkFormField("Name", name, { name = it }, errorText = if (valid) null else "Too short")
                    DkButton("Save", { saved++ }, enabled = valid)
                }
            }
        }
        compose.onNodeWithText("Save").assertIsNotEnabled()
        compose.onNodeWithText("Too short").assertExists()
        compose.onNode(hasSetTextAction()).performTextInput("Ada")
        compose.onNodeWithText("Too short").assertDoesNotExist()
        compose.onNodeWithText("Save").performClick()
        compose.runOnIdle { assertEquals(1, saved) }
    }

    @Test fun catalogRendersInBothThemes() {
        var mode by mutableStateOf(DkUiMode.Material)
        var entry by mutableStateOf(DkCatalog.first())
        compose.setContent {
            DkTheme(mode) {
                key(entry.id) {
                    DkScreen(entry.name, Modifier.testTag(entry.id)) { CatalogDetailContent(entry) }
                }
            }
        }
        for (style in DkUiMode.entries) {
            compose.runOnIdle { mode = style }
            for (candidate in DkCatalog) {
                compose.runOnIdle { entry = candidate }
                compose.onNodeWithTag(candidate.id).assertIsDisplayed()
                compose.onNodeWithText(candidate.name).assertExists()
            }
        }
    }
}
