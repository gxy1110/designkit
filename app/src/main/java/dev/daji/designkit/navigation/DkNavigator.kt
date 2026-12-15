package dev.daji.designkit.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable

/** Every destination the demo app can show. */
sealed interface DkRoute {
    data object Home : DkRoute
    data object Catalog : DkRoute
    data object Settings : DkRoute
    data object About : DkRoute
    data object Tokens : DkRoute
    data class Example(val id: String) : DkRoute
    data class Component(val id: String) : DkRoute

    /** Stable key used by the navigation saver; never reorder without keeping old keys readable. */
    val key: String
        get() = when (this) {
            Home -> "home"
            Catalog -> "catalog"
            Settings -> "settings"
            About -> "about"
            Tokens -> "tokens"
            is Example -> "example:$id"
            is Component -> "component:$id"
        }

    companion object {
        fun fromKey(key: String): DkRoute = when {
            key == "catalog" -> Catalog
            key == "settings" -> Settings
            key == "about" -> About
            key == "tokens" -> Tokens
            key.startsWith("example:") -> Example(key.removePrefix("example:"))
            key.startsWith("component:") -> Component(key.removePrefix("component:"))
            else -> Home
        }
    }
}

/**
 * A tiny back stack.
 *
 * Tab destinations replace the stack root; detail destinations are pushed on top. Because the
 * stack is observable, [canGoBack] drives both the system back handler and the top bar's back
 * arrow, so a second-level page always returns to its parent instead of closing the activity.
 *
 * The whole stack is saved with [rememberDkNavigator], so an Activity recreate (theme or language
 * change) keeps the user on the page they were editing instead of jumping back to Home.
 */
class DkNavigator(initial: DkRoute) {
    val stack = mutableStateListOf<DkRoute>(initial)

    val current: DkRoute get() = stack.last()

    val root: DkRoute get() = stack.first()

    val canGoBack: Boolean get() = stack.size > 1

    fun push(route: DkRoute) {
        stack.add(route)
    }

    /** In a list/detail layout selecting another row replaces the visible detail. */
    fun showDetail(route: DkRoute) {
        if (canGoBack) stack[stack.lastIndex] = route else push(route)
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

    companion object {
        fun fromKeys(keys: List<String>): DkNavigator {
            val routes = keys.map(DkRoute::fromKey)
            val initial = routes.firstOrNull() ?: DkRoute.Home
            return DkNavigator(initial).apply {
                routes.drop(1).forEach(::push)
            }
        }
    }
}

private val DkNavigatorSaver = listSaver<DkNavigator, String>(
    save = { navigator -> navigator.stack.map { it.key } },
    restore = { keys -> DkNavigator.fromKeys(keys) },
)

@Composable
fun rememberDkNavigator(initial: DkRoute = DkRoute.Home): DkNavigator =
    rememberSaveable(saver = DkNavigatorSaver) { DkNavigator(initial) }
