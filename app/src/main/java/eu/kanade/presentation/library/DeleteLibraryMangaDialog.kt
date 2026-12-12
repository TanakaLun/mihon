package eu.kanade.presentation.library

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.StringResource
import tachiyomi.core.common.preference.CheckboxState
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.miuix.AlertDialog
import tachiyomi.presentation.core.components.miuix.DialogAction
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.preference.CheckboxLocation
import top.yukonga.miuix.kmp.preference.CheckboxPreference

@Composable
fun DeleteLibraryMangaDialog(
    containsLocalManga: Boolean,
    onDismissRequest: () -> Unit,
    onConfirm: (Boolean, Boolean) -> Unit,
) {
    var list by remember {
        mutableStateOf(
            buildList<CheckboxState.State<StringResource>> {
                add(CheckboxState.State.None(MR.strings.manga_from_library))
                if (!containsLocalManga) {
                    add(CheckboxState.State.None(MR.strings.downloaded_chapters))
                }
            },
        )
    }
    AlertDialog(
        fullWidthContent = true,
        onDismissRequest = onDismissRequest,
        title = stringResource(MR.strings.action_remove),
        content = {
            list.forEach { state ->
                CheckboxPreference(
                    checkboxLocation = CheckboxLocation.End,
                    title = stringResource(state.value),
                    checked = state.isChecked,
                    onCheckedChange = {
                        val index = list.indexOf(state)
                        if (index != -1) {
                            val mutableList = list.toMutableList()
                            mutableList[index] = state.next() as CheckboxState.State<StringResource>
                            list = mutableList.toList()
                        }
                    },
                )
            }
        },
        actions = listOf(
            DialogAction(
                text = stringResource(MR.strings.action_cancel),
                onClick = onDismissRequest,
            ),
            DialogAction(
                text = stringResource(MR.strings.action_ok),
                enabled = list.any { it.isChecked },
                onClick = {
                    onDismissRequest()
                    onConfirm(
                        list[0].isChecked,
                        list.getOrElse(1) { CheckboxState.State.None(0) }.isChecked,
                    )
                },
                primary = true,
            ),
        ),
    )
}
