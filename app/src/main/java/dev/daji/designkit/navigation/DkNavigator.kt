package dev.daji.designkit.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember

/** Every destination the demo app can show. */
sealed interface DkRoute {
    data object Home : DkRoute
    data object Catalog : DkRoute
    data object Settings : DkRoute
    data object About : DkRoute
    data class Component(val id: String) : DkRoute
}

/**
 * A tiny back stack.
 *
 * Tab destinations replace the stack root; detail destinations are pushed on top. Because the
 * stack is observable, [canGoBack] drives both the system back handler and the top bar's back
 * arrow, so a second-level page always returns to its parent instead of closing the activity.
 */
class DkNavigator(initial: DkRoute) {
    val stack = mutableStateListOf<DkRoute>(initial)

    val current: DkRoute get() = stack.last()

    val root: DkRoute get() = stack.first()

    val canGoBack: Boolean get() = stack.size > 1

    fun push(route: DkRoute) {
        stack.add(route)
    }

    fun pop(): Boolean {
        if (!canGoBack) return false
        stack.removeAt(stack.lastIndex)
        return true
    }

    fun selectTab(route: DkRoute) {
        stack.clear()
        stack.add(route)
    }
}

@Composable
fun rememberDkNavigator(initial: DkRoute = DkRoute.Home): DkNavigator =
    remember { DkNavigator(initial) }
