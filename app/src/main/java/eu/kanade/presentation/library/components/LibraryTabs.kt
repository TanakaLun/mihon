package eu.kanade.presentation.library.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.category.visualName
import tachiyomi.domain.category.model.Category
import tachiyomi.presentation.core.components.miuix.MiuixTabItem
import tachiyomi.presentation.core.components.miuix.MiuixTabRow
import tachiyomi.presentation.core.theme.surfaceBarColor

@Composable
internal fun LibraryTabs(
    categories: List<Category>,
    pagerState: PagerState,
    getItemCountForCategory: (Category) -> Int?,
    onTabItemClick: (Int) -> Unit,
) {
    val currentPageIndex = pagerState.currentPage.coerceAtMost(categories.lastIndex)
    MiuixTabRow(
        modifier = Modifier.padding(horizontal = 12.dp),
        items = categories.map { category ->
            MiuixTabItem(
                title = category.visualName,
                badgeCount = getItemCountForCategory(category),
            )
        },
        selectedTabIndex = currentPageIndex,
        onTabSelected = onTabItemClick,
        scrollable = true,
        containerColor = surfaceBarColor(),
    )
}
