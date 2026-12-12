package eu.kanade.tachiyomi.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import eu.kanade.tachiyomi.ui.browse.BrowseShowExtensionsEvent
import eu.kanade.tachiyomi.ui.browse.BrowseTab
import eu.kanade.tachiyomi.ui.history.HistoryTab
import eu.kanade.tachiyomi.ui.library.LibrarySearchEvent
import eu.kanade.tachiyomi.ui.library.LibraryTab
import eu.kanade.tachiyomi.ui.more.MoreTab
import eu.kanade.tachiyomi.ui.updates.UpdatesTab
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import mihon.app.di.appGraph
import mihon.core.navigation.DownloadQueueRoute
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.LocalResultEventBus
import mihon.core.navigation.MangaRoute
import mihon.core.navigation.Navigator
import mihon.core.navigation.NavigatorDisplay
import mihon.core.navigation.ResultEffect
import mihon.core.navigation.ResultEventBus
import mihon.core.navigation.rememberNavigator
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.CollectionsBookmark
import mihon.icons.materialsymbols.rounded.Explore
import mihon.icons.materialsymbols.rounded.MoreVert
import mihon.icons.materialsymbols.rounded.Newspaper
import mihon.icons.materialsymbols.rounded.Schedule
import mihon.presentation.core.util.isTabletUi
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.LocalNavigationBarPadding
import tachiyomi.presentation.core.theme.LocalThemeSurfaceStyle
import tachiyomi.presentation.core.theme.SurfaceBar
import tachiyomi.presentation.core.theme.ThemeSurfaceStyle
import tachiyomi.presentation.core.theme.rememberSurfaceBackdrop
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarDisplayMode
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.NavigationRail
import top.yukonga.miuix.kmp.basic.NavigationRailItem
import top.yukonga.miuix.kmp.basic.NavigationRailValue
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.rememberNavigationRailState
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassNavigationRail
import top.yukonga.miuix.kmp.glass.GlassNavigationRailDefaults
import top.yukonga.miuix.kmp.glass.rememberGlassNavigationRailState
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Serializable
sealed interface TopLevelRoute : NavKey {

    val reselectEventKey: String
        get() = "TabReselectEvent:$this"

    @Composable
    fun options(): TabOptions

    @Serializable
    data object Library : TopLevelRoute {
        @Composable
        override fun options(): TabOptions = TabOptions(
            title = stringResource(MR.strings.label_library),
            icon = MaterialSymbols.Rounded.CollectionsBookmark,
        )
    }

    @Serializable
    data object Updates : TopLevelRoute {
        @Composable
        override fun options(): TabOptions = TabOptions(
            title = stringResource(MR.strings.label_recent_updates),
            icon = MaterialSymbols.Rounded.Newspaper,
        )
    }

    @Serializable
    data object History : TopLevelRoute {
        @Composable
        override fun options(): TabOptions = TabOptions(
            title = stringResource(MR.strings.label_recent_manga),
            icon = MaterialSymbols.Rounded.Schedule,
        )
    }

    @Serializable
    data object Browse : TopLevelRoute {
        @Composable
        override fun options(): TabOptions = TabOptions(
            title = stringResource(MR.strings.browse),
            icon = MaterialSymbols.Rounded.Explore,
        )
    }

    @Serializable
    data object More : TopLevelRoute {
        @Composable
        override fun options(): TabOptions = TabOptions(
            title = stringResource(MR.strings.label_more),
            icon = MaterialSymbols.Rounded.MoreVert,
        )
    }
}

@Composable
fun HomeScreen() {
    val navigator = LocalNavigator.current
    val resultEventBus = LocalResultEventBus.current
    val tabletUi = isTabletUi()
    var bottomBarVisible by remember { mutableStateOf(true) }
    val wideRail = isWideRail()
    val railState = rememberNavigationRailState(
        initialValue = if (wideRail) NavigationRailValue.Expanded else NavigationRailValue.Collapsed,
    )
    LaunchedEffect(wideRail) {
        if (wideRail) railState.expand() else railState.collapse()
    }

    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { TABS.size })
    val selectedPage = pagerState.targetPage
    val glassStyle = LocalThemeSurfaceStyle.current == ThemeSurfaceStyle.GLASS
    val glassRailState = rememberGlassNavigationRailState(initialExpanded = wideRail)
    LaunchedEffect(wideRail) {
        glassRailState.expanded = wideRail
    }

    fun selectPage(index: Int, reselect: Boolean) {
        val tab = TABS[index]
        if (pagerState.targetPage != index) {
            scope.launch {
                if (tabletUi && glassStyle && glassRailState.expanded) {
                    pagerState.scrollToPage(index)
                } else {
                    pagerState.animateScrollToPage(index)
                }
            }
        } else if (reselect && !pagerState.isScrollInProgress) {
            resultEventBus.sendResult(resultKey = tab.reselectEventKey, result = Unit)
        }
    }

    ResultEffect<ShowBottomNavEvent> {
        bottomBarVisible = tabletUi || it.visible
    }

    val navigationBackdrop = rememberSurfaceBackdrop()
    val navigationColor = if (navigationBackdrop != null) Color.Transparent else MiuixTheme.colorScheme.surface
    val backdropModifier = if (navigationBackdrop != null) Modifier.layerBackdrop(navigationBackdrop) else Modifier
    val glassItems = if (glassStyle) {
        TABS.map { tab ->
            GlassNavigationItem(icon = tab.options().icon, label = tab.options().title, badge = tabBadge(tab))
        }
    } else {
        emptyList()
    }

    if (tabletUi && glassStyle) {
        val railProgress = glassRailState.progress
        val contentStart = (
            GlassNavigationRailDefaults.Margin +
                GlassNavigationRailDefaults.ExpandedWidth
            ) * railProgress
        val contentTop = (
            GlassNavigationRailDefaults.CollapsedTop +
                GlassNavigationRailDefaults.CollapsedHeight + 4.dp
            ) * (1f - railProgress)
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().then(backdropModifier)) {
                TabDisplay(
                    pagerState = pagerState,
                    modifier = Modifier.padding(start = contentStart, top = contentTop),
                )
            }
            GlassNavigationRail(
                items = glassItems,
                selectedIndex = selectedPage,
                onSelect = { selectPage(it, reselect = true) },
                backdrop = navigationBackdrop,
                state = glassRailState,
            )
        }
    } else if (tabletUi) {
        Row(modifier = Modifier.fillMaxSize()) {
            SurfaceBar(backdrop = navigationBackdrop) {
                NavigationRail(state = railState, color = navigationColor) {
                    TABS.forEachIndexed { index, tab ->
                        NavigationRailItem(
                            selected = selectedPage == index,
                            onClick = { selectPage(index, reselect = true) },
                            icon = tab.options().icon,
                            label = tab.options().title,
                            badge = tabBadge(tab),
                        )
                    }
                }
            }
            Box(Modifier.weight(1f).then(backdropModifier)) {
                TabDisplay(pagerState = pagerState)
            }
        }
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            // Each page handles its own top bar and horizontal safe area.
            contentWindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
                .only(WindowInsetsSides.Bottom),
            bottomBar = {
                AnimatedVisibility(
                    visible = bottomBarVisible,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    if (glassStyle) {
                        GlassNavigationBar(
                            items = glassItems,
                            selectedIndex = selectedPage,
                            onSelect = { selectPage(it, reselect = true) },
                            backdrop = navigationBackdrop,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                        )
                    } else {
                        SurfaceBar(backdrop = navigationBackdrop) {
                            NavigationBar(
                                mode = NavigationBarDisplayMode.IconWithSelectedLabel,
                                color = navigationColor,
                            ) {
                                TABS.forEachIndexed { index, tab ->
                                    NavigationBarItem(
                                        selected = selectedPage == index,
                                        onClick = { selectPage(index, reselect = true) },
                                        icon = tab.options().icon,
                                        label = tab.options().title,
                                        badge = tabBadge(tab),
                                    )
                                }
                            }
                        }
                    }
                }
            },
        ) { contentPadding ->
            Box(Modifier.fillMaxSize().then(backdropModifier)) {
                if (navigationBackdrop == null && !glassStyle) {
                    TabDisplay(
                        pagerState = pagerState,
                        modifier = Modifier.padding(contentPadding).consumeWindowInsets(contentPadding),
                    )
                } else {
                    CompositionLocalProvider(
                        LocalNavigationBarPadding provides contentPadding.calculateBottomPadding(),
                    ) {
                        TabDisplay(
                            pagerState = pagerState,
                            modifier = Modifier.consumeWindowInsets(contentPadding),
                        )
                    }
                }
            }
        }
    }

    ResultEffect<TabEvent> {
        val tab = when (it) {
            is TabEvent.Library -> {
                if (it.query != null) resultEventBus.sendResult(LibrarySearchEvent(it.query))
                TopLevelRoute.Library
            }
            TabEvent.Updates -> TopLevelRoute.Updates
            TabEvent.History -> TopLevelRoute.History
            is TabEvent.Browse -> {
                if (it.toExtensions) resultEventBus.sendResult(BrowseShowExtensionsEvent)
                TopLevelRoute.Browse
            }
            is TabEvent.More -> TopLevelRoute.More
        }
        val index = TABS.indexOf(tab)
        if (index >= 0) selectPage(index, reselect = false)

        if (it is TabEvent.Library && it.mangaIdToOpen != null) {
            navigator.push(MangaRoute(it.mangaIdToOpen))
        }
        if (it is TabEvent.More && it.toDownloads) {
            navigator.push(DownloadQueueRoute)
        }
    }
}

@Composable
private fun isWideRail(): Boolean = with(LocalDensity.current) {
    LocalWindowInfo.current.containerSize.width.toDp() >= 1200.dp
}

private fun onTabSelected(
    tab: TopLevelRoute,
    tabNavigator: Navigator,
    resultEventBus: ResultEventBus,
) {
    if (tabNavigator.current != tab) {
        tabNavigator.replaceAll(tab)
    } else {
        resultEventBus.sendResult(resultKey = tab.reselectEventKey, result = Unit)
    }
}

@Composable
private fun TabDisplay(
    pagerState: PagerState,
    modifier: Modifier = Modifier,
) {
    HorizontalPager(
        state = pagerState,
        modifier = modifier.fillMaxSize(),
        beyondViewportPageCount = 1,
    ) { page ->
        when (TABS[page]) {
            TopLevelRoute.Library -> LibraryTab()
            TopLevelRoute.Updates -> UpdatesTab()
            TopLevelRoute.History -> HistoryTab()
            TopLevelRoute.Browse -> BrowseTab()
            TopLevelRoute.More -> MoreTab()
        }
    }
}

@Composable
private fun tabBadge(tab: TopLevelRoute): (@Composable () -> Unit)? {
    val context = LocalContext.current
    val count by produceState(initialValue = 0, tab) {
        val graph = context.appGraph
        when (tab) {
            is TopLevelRoute.Updates -> {
                combine(
                    graph.libraryPreferences.newShowUpdatesCount.changes(),
                    graph.libraryPreferences.newUpdatesCount.changes(),
                ) { show, count ->
                    if (show) count else 0
                }
                    .collectLatest { value = it }
            }

            is TopLevelRoute.Browse -> {
                graph.sourcePreferences.extensionUpdatesCount.changes()
                    .collectLatest { value = it }
            }

            else -> value = 0
        }
    }
    if (count <= 0) return null
    return {
        Badge {
            val desc = when (tab) {
                is TopLevelRoute.Updates -> pluralStringResource(
                    MR.plurals.notification_chapters_generic,
                    count = count,
                    count,
                )

                is TopLevelRoute.Browse -> pluralStringResource(
                    MR.plurals.update_check_notification_ext_updates,
                    count = count,
                    count,
                )

                else -> null
            }
            Text(
                text = count.toString(),
                modifier = Modifier.semantics {
                    if (desc != null) contentDescription = desc
                },
            )
        }
    }
}

sealed interface TabEvent {
    data class Library(val mangaIdToOpen: Long? = null, val query: String? = null) : TabEvent
    data object Updates : TabEvent
    data object History : TabEvent
    data class Browse(val toExtensions: Boolean = false) : TabEvent
    data class More(val toDownloads: Boolean) : TabEvent
}

data class ShowBottomNavEvent(val visible: Boolean)

data class TabOptions(
    val title: String,
    val icon: ImageVector,
)

private val TABS: List<TopLevelRoute> = listOf(
    TopLevelRoute.Library,
    TopLevelRoute.Updates,
    TopLevelRoute.History,
    TopLevelRoute.Browse,
    TopLevelRoute.More,
)
