package eu.kanade.presentation.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.StringResource
import kotlinx.coroutines.launch
import tachiyomi.presentation.core.components.LocalTopAppBarScrollBehavior
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.miuix.MiuixTabItem
import tachiyomi.presentation.core.components.miuix.MiuixTabRow
import tachiyomi.presentation.core.components.miuix.SnackbarHost
import tachiyomi.presentation.core.components.miuix.SnackbarHostState
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.surfaceBarColor
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior

@Composable
fun TabbedScreen(
    titleRes: StringResource,
    tabs: List<TabContent>,
    state: PagerState = rememberPagerState { tabs.size },
    searchQuery: String? = null,
    onChangeSearchQuery: (String?) -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val scrollBehavior = MiuixScrollBehavior()

    Scaffold(
        topBarScrollBehavior = scrollBehavior,
        topBar = {
            val tab = tabs[state.currentPage]
            val searchEnabled = tab.searchEnabled

            SearchToolbar(
                title = stringResource(titleRes),
                scrollBehavior = scrollBehavior,
                searchEnabled = searchEnabled,
                searchQuery = if (searchEnabled) searchQuery else null,
                onChangeSearchQuery = onChangeSearchQuery,
                actions = { AppBarActions(tab.actions) },
                bottomContent = {
                    MiuixTabRow(
                        modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp),
                        items = tabs.map { tabItem ->
                            MiuixTabItem(
                                title = stringResource(tabItem.titleRes),
                                badgeCount = tabItem.badgeNumber,
                            )
                        },
                        containerColor = surfaceBarColor(),
                        selectedTabIndex = state.currentPage,
                        onTabSelected = { scope.launch { state.animateScrollToPage(it) } },
                    )
                },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { contentPadding ->
        CompositionLocalProvider(LocalTopAppBarScrollBehavior provides scrollBehavior) {
            HorizontalPager(
                modifier = Modifier.fillMaxSize(),
                state = state,
                verticalAlignment = Alignment.Top,
            ) { page ->
                tabs[page].content(
                    contentPadding,
                    snackbarHostState,
                )
            }
        }
    }
}

data class TabContent(
    val titleRes: StringResource,
    val badgeNumber: Int? = null,
    val searchEnabled: Boolean = false,
    val actions: List<AppBar.AppBarAction> = listOf(),
    val content: @Composable (contentPadding: PaddingValues, snackbarHostState: SnackbarHostState) -> Unit,
)
