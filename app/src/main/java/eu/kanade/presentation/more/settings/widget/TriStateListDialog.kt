package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.state.ToggleableState
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.miuix.AlertDialog
import tachiyomi.presentation.core.components.miuix.DialogAction
import tachiyomi.presentation.core.components.miuix.TriStateCheckboxPreference
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.HorizontalDivider

private enum class State {
    CHECKED,
    INVERSED,
    UNCHECKED,
}

@Composable
fun <T> TriStateListDialog(
    title: String,
    message: String? = null,
    items: List<T>,
    initialChecked: List<T>,
    initialInversed: List<T>,
    itemLabel: @Composable (T) -> String,
    onDismissRequest: () -> Unit,
    onValueChanged: (newIncluded: List<T>, newExcluded: List<T>) -> Unit,
) {
    val selected = remember {
        items
            .map {
                when (it) {
                    in initialChecked -> State.CHECKED
                    in initialInversed -> State.INVERSED
                    else -> State.UNCHECKED
                }
            }
            .toMutableStateList()
    }
    AlertDialog(
        fullWidthContent = true,
        onDismissRequest = onDismissRequest,
        title = title,
        summary = message,
        content = {
            Box(Modifier.weight(1f, fill = false)) {
                val listState = rememberLazyListState()
                LazyColumn(state = listState) {
                    itemsIndexed(items = items) { index, item ->
                        val state = selected[index]
                        TriStateCheckboxPreference(
                            title = itemLabel(item),
                            state = when (state) {
                                State.UNCHECKED -> ToggleableState.Off
                                State.CHECKED -> ToggleableState.On
                                State.INVERSED -> ToggleableState.Indeterminate
                            },
                            onClick = {
                                selected[index] = when (state) {
                                    State.UNCHECKED -> State.CHECKED
                                    State.CHECKED -> State.INVERSED
                                    State.INVERSED -> State.UNCHECKED
                                }
                            },
                        )
                    }
                }

                if (listState.canScrollBackward) HorizontalDivider(modifier = Modifier.align(Alignment.TopCenter))
                if (listState.canScrollForward) HorizontalDivider(modifier = Modifier.align(Alignment.BottomCenter))
            }
        },
        actions = listOf(
            DialogAction(
                text = stringResource(MR.strings.action_cancel),
                onClick = onDismissRequest,
            ),
            DialogAction(
                text = stringResource(MR.strings.action_ok),
                onClick = {
                    val included = items.mapIndexedNotNull { index, category ->
                        if (selected[index] == State.CHECKED) category else null
                    }
                    val excluded = items.mapIndexedNotNull { index, category ->
                        if (selected[index] == State.INVERSED) category else null
                    }
                    onValueChanged(included, excluded)
                    onDismissRequest()
                },
                primary = true,
            ),
        ),
    )
}
