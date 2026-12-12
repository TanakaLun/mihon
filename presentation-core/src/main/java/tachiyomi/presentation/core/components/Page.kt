// Adapted from https://github.com/compose-miuix-ui/miuix
// Copyright compose-miuix-ui contributors, Apache-2.0

package tachiyomi.presentation.core.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

/**
 * Standard scroll wiring for a page below a Miuix top app bar: overscroll tracking, the
 * collapse connection, and the scroll-end haptic the reference app uses.
 */
val LocalTopAppBarScrollBehavior = staticCompositionLocalOf<ScrollBehavior?> { null }

@Composable
fun Modifier.pageScrollModifiers(
    showTopAppBar: Boolean,
    scrollBehavior: ScrollBehavior,
    enableScrollEndHaptic: Boolean = true,
): Modifier {
    val state = scrollBehavior.state
    val onOffsetChanged: (Float) -> Unit = remember(state) {
        { state.overscrollOffset = it }
    }
    return this
        .then(if (enableScrollEndHaptic) Modifier.scrollEndHaptic() else Modifier)
        .overScrollVertical(onOffsetChanged = if (showTopAppBar) onOffsetChanged else null)
        .then(if (showTopAppBar) Modifier.nestedScroll(scrollBehavior.nestedScrollConnection) else Modifier)
        .fillMaxHeight()
}

@Composable
fun pageContentPadding(
    innerPadding: PaddingValues,
    outerPadding: PaddingValues = PaddingValues(0.dp),
    extraTop: Dp = 0.dp,
    extraStart: Dp = 0.dp,
    extraEnd: Dp = 0.dp,
    extraBottom: Dp = 0.dp,
): PaddingValues = remember(innerPadding, outerPadding, extraTop, extraStart, extraEnd, extraBottom) {
    object : PaddingValues {
        override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp =
            maxOf(
                innerPadding.calculateLeftPadding(layoutDirection),
                outerPadding.calculateLeftPadding(layoutDirection),
            ) +
                if (layoutDirection == LayoutDirection.Ltr) extraStart else extraEnd

        override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp =
            maxOf(
                innerPadding.calculateRightPadding(layoutDirection),
                outerPadding.calculateRightPadding(layoutDirection),
            ) +
                if (layoutDirection == LayoutDirection.Rtl) extraStart else extraEnd

        override fun calculateTopPadding(): Dp =
            maxOf(innerPadding.calculateTopPadding(), outerPadding.calculateTopPadding()) + extraTop

        override fun calculateBottomPadding(): Dp =
            maxOf(innerPadding.calculateBottomPadding(), outerPadding.calculateBottomPadding()) + extraBottom
    }
}
