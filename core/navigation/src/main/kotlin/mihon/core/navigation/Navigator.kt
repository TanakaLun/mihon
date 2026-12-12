package mihon.core.navigation

import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import top.yukonga.miuix.kmp.nav.core.NavBackStack
import top.yukonga.miuix.kmp.nav.core.NavKey

val LocalNavigator = compositionLocalOf<Navigator> {
    error("LocalNavigator not initialized!")
}

val LocalBackButtonVisibility = compositionLocalOf { true }

/**
 * The only way to change a back stack. Its root can't be removed, so [NavigatorDisplay] never gets an empty stack.
 */
@Stable
class Navigator(val backStack: NavBackStack) {

    val routes: List<NavKey> get() = backStack

    val current: NavKey get() = backStack.last()

    val previous: NavKey? get() = backStack.getOrNull(backStack.lastIndex - 1)

    val canPop: Boolean get() = backStack.size > 1

    /**
     * Skips [route] if it's already on the stack. Miuix keys each entry by its route value, so two
     * equal routes in one stack are rejected; a repeated tap must not add a second one.
     */
    fun push(route: NavKey) {
        if (route !in backStack) backStack.add(route)
    }

    @IgnorableReturnValue
    fun pop(): Boolean {
        if (!canPop) return false
        backStack.removeAt(backStack.lastIndex)
        return true
    }

    /**
     * Replaces the top route, or pushes [route] if only the root is left.
     */
    fun replace(route: NavKey) {
        pop()
        push(route)
    }

    /**
     * Pops the routes above the top-most one matching [predicate]. Does nothing and returns false if none match.
     */
    @IgnorableReturnValue
    fun popTo(predicate: (NavKey) -> Boolean): Boolean {
        val index = backStack.indexOfLast(predicate)
        if (index == -1) return false
        while (backStack.lastIndex > index) backStack.removeAt(backStack.lastIndex)
        return true
    }

    fun popToRoot() {
        while (pop()) continue
    }

    /**
     * Replaces every route above the root with [route], leaving only the root if [route] is the root.
     */
    fun replaceAll(route: NavKey) {
        popToRoot()
        push(route)
    }
}
