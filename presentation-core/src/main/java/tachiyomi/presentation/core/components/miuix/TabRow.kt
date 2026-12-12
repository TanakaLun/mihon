package tachiyomi.presentation.core.components.miuix

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.basic.TabRow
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
