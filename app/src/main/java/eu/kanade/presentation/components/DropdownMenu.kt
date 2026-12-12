package eu.kanade.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import tachiyomi.presentation.core.components.miuix.ListPopup
import tachiyomi.presentation.core.theme.LocalThemeSurfaceStyle
import tachiyomi.presentation.core.theme.ThemeSurfaceStyle
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.DropdownImpl
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.glass.GlassPopupItem

private val LocalDropdownMenuItemPosition = staticCompositionLocalOf<DropdownMenuItemPosition?> { null }

private class DropdownMenuItemsState {
    var count by mutableIntStateOf(0)
        private set

    fun updateCount(count: Int) {
        this.count = count
    }
}

private class DropdownMenuItemPosition(val count: Int) {
    private var currentIndex = 0

    fun nextIndex(): Int = currentIndex++

    fun itemCount(): Int = currentIndex
}

/**
 * Miuix list popup anchored at the declaration site.
 */
@Composable
fun DropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    ListPopup(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        content = {
            val items = remember { DropdownMenuItemsState() }
            val itemCount = items.count
            val position = DropdownMenuItemPosition(itemCount)
            CompositionLocalProvider(LocalDropdownMenuItemPosition provides position) {
                content()
            }
            SideEffect { items.updateCount(position.itemCount()) }
        },
    )
}

@Composable
fun DropdownMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    hasSubmenu: Boolean = false,
) {
    val position = LocalDropdownMenuItemPosition.current
    val index = position?.nextIndex() ?: 0
    val itemCount = position?.count ?: 1

    when (LocalThemeSurfaceStyle.current) {
        ThemeSurfaceStyle.NONE -> {
            Box(
                modifier = modifier,
                propagateMinConstraints = true,
            ) {
                DropdownImpl(
                    item = DropdownItem(
                        text = text,
                        enabled = enabled,
                        selected = selected,
                    ),
                    optionSize = itemCount.coerceAtLeast(index + 1),
                    isSelected = selected,
                    index = index,
                    dropdownColors = DropdownDefaults.dropdownColors(),
                    enabled = enabled,
                    hasSubmenu = hasSubmenu,
                    isFirst = index == 0,
                    isLast = itemCount > 0 && index == itemCount - 1,
                    onSelectedIndexChange = { onClick() },
                )
            }
        }

        ThemeSurfaceStyle.BLUR, ThemeSurfaceStyle.GLASS -> {
            GlassPopupItem(
                text = text,
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                selected = selected,
                showArrow = hasSubmenu,
            )
        }
    }
}

@Composable
fun RadioMenuItem(
    text: String,
    isChecked: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = text,
        onClick = onClick,
        modifier = modifier,
        selected = isChecked,
    )
}

@Composable
fun NestedMenuItem(
    text: String,
    children: @Composable ColumnScope.(() -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    var nestedExpanded by remember { mutableStateOf(false) }
    val closeMenu = { nestedExpanded = false }

    Box {
        DropdownMenuItem(
            text = text,
            onClick = { nestedExpanded = true },
            modifier = modifier,
            hasSubmenu = true,
        )

        DropdownMenu(
            expanded = nestedExpanded,
            onDismissRequest = closeMenu,
            modifier = modifier,
        ) {
            children(closeMenu)
        }
    }
}
