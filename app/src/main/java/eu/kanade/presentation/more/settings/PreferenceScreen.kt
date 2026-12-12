package eu.kanade.presentation.more.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import eu.kanade.presentation.more.settings.screen.SearchableSettings
import kotlinx.coroutines.delay
import tachiyomi.presentation.core.components.pageContentPadding
import tachiyomi.presentation.core.components.pageScrollModifiers
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import kotlin.time.Duration.Companion.seconds

/**
 * Preference Screen composable which contains a list of [Preference] items
 * @param items [Preference] items which should be displayed on the preference screen. An item can be a single [PreferenceItem] or a group ([Preference.PreferenceGroup])
 * @param modifier [Modifier] to be applied to the preferenceScreen layout
 */
@OptIn(ExperimentalScrollBarApi::class)
@Composable
fun PreferenceScreen(
    items: List<Preference>,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    scrollBehavior: ScrollBehavior? = null,
) {
    val state = rememberLazyListState()
    // Notices have their own cards even when declared inside a preference group.
    val renderItems = remember(items) {
        buildList<Preference.PreferenceGroup> {
            val loose = mutableListOf<Preference.PreferenceItem<out Any, out Any>>()
            fun flushLoose() {
                if (loose.isNotEmpty()) {
                    add(Preference.PreferenceGroup(title = "", preferenceItems = loose.toList()))
                    loose.clear()
                }
            }
            items.forEach { preference ->
                when (preference) {
                    is Preference.PreferenceItem<*, *> -> {
                        @Suppress("UNCHECKED_CAST")
                        loose.add(preference as Preference.PreferenceItem<out Any, out Any>)
                    }
                    is Preference.PreferenceGroup -> {
                        flushLoose()
                        add(preference)
                    }
                }
            }
            flushLoose()
        }.flatMap { group ->
            buildList {
                var title = group.title
                val preferences = mutableListOf<Preference.PreferenceItem<out Any, out Any>>()
                fun flushPreferences() {
                    if (preferences.isNotEmpty()) {
                        add(group.copy(title = title, preferenceItems = preferences.toList()))
                        if (preferences.any { it.visible }) title = ""
                        preferences.clear()
                    }
                }
                group.preferenceItems.forEach { preference ->
                    if (preference is Preference.PreferenceItem.InfoPreference) {
                        flushPreferences()
                        add(group.copy(title = title, preferenceItems = listOf(preference), isCard = true))
                        if (preference.visible) title = ""
                    } else {
                        preferences.add(preference)
                    }
                }
                flushPreferences()
            }
        }
    }
    val highlightRequester = remember { BringIntoViewRequester() }
    val highlightKey = SearchableSettings.highlightKey
    if (highlightKey != null) {
        LaunchedEffect(Unit) {
            val i = renderItems.findHighlightedIndex(highlightKey)
            if (i >= 0) {
                delay(0.5.seconds)
                state.animateScrollToItem(i)
                withFrameNanos { }
                highlightRequester.bringIntoView()
            }
            SearchableSettings.highlightKey = null
        }
    }

    val preferenceModifier: (Preference.PreferenceItem<*, *>) -> Modifier = { preference ->
        if (preference.visible && preference.title == highlightKey) {
            Modifier.bringIntoViewRequester(highlightRequester)
        } else {
            Modifier
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = state,
            modifier = if (scrollBehavior != null) {
                Modifier.pageScrollModifiers(
                    showTopAppBar = true,
                    scrollBehavior = scrollBehavior,
                )
            } else {
                Modifier.fillMaxSize()
            },
            overscrollEffect = null,
            contentPadding = pageContentPadding(contentPadding),
        ) {
            renderItems.fastForEachIndexed { i, preference ->
                if (!preference.visible) return@fastForEachIndexed

                if (!preference.isCard) {
                    preference.preferenceItems.fastForEachIndexed { j, item ->
                        item(key = "raw:$i:$j") {
                            PreferenceItem(
                                item = item,
                                highlightKey = highlightKey,
                                modifier = preferenceModifier(item),
                            )
                        }
                    }
                } else {
                    item(key = "group:$i") {
                        AnimatedVisibility(visible = preference.preferenceItems.any { it.visible }) {
                            Column {
                                if (preference.title.isNotEmpty()) {
                                    SmallTitle(text = preference.title)
                                }
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp)
                                        .padding(bottom = 12.dp),
                                ) {
                                    preference.preferenceItems.forEach { item ->
                                        PreferenceItem(
                                            item = item,
                                            highlightKey = highlightKey,
                                            modifier = preferenceModifier(item),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        VerticalScrollBar(
            adapter = rememberScrollBarAdapter(state),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight(),
            trackPadding = contentPadding,
        )
    }
}

private fun List<Preference.PreferenceGroup>.findHighlightedIndex(highlightKey: String): Int {
    var index = 0
    for (group in this) {
        if (!group.visible) continue
        if (group.isCard) {
            if (group.preferenceItems.any { it.visible && it.title == highlightKey }) return index
            index++
        } else {
            for (item in group.preferenceItems) {
                if (item.visible && item.title == highlightKey) return index
                index++
            }
        }
    }
    return -1
}
