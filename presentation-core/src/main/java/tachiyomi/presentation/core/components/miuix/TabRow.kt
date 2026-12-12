package tachiyomi.presentation.core.components.miuix

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import tachiyomi.presentation.core.theme.LocalContentBackdrop
import tachiyomi.presentation.core.theme.LocalGlassBar
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.theme.MiuixTheme

data class MiuixTabItem(val title: String, val badgeCount: Int? = null)

@Composable
fun MiuixTabRow(
    items: List<MiuixTabItem>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    scrollable: Boolean = false,
    containerColor: Color = MiuixTheme.colorScheme.surface,
) {
    if (LocalGlassBar.current) {
        GlassTabRow(
            tabs = items.map { it.title },
            selectedIndex = selectedTabIndex,
            onSelect = onTabSelected,
            backdrop = LocalContentBackdrop.current,
            modifier = modifier.fillMaxWidth(),
        )
        return
    }
    TabRow(
        tabs = items.map { it.title },
        selectedTabIndex = selectedTabIndex,
        onTabSelected = onTabSelected,
        modifier = modifier,
        colors = top.yukonga.miuix.kmp.basic.TabRowDefaults.tabRowColors(
            backgroundColor = containerColor,
        ),
    )
}
