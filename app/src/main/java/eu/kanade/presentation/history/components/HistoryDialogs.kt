package eu.kanade.presentation.history.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.PreviewLightDark
import eu.kanade.presentation.theme.TachiyomiPreviewTheme
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.miuix.AlertDialog
import tachiyomi.presentation.core.components.miuix.DialogAction
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.preference.CheckboxLocation
import top.yukonga.miuix.kmp.preference.CheckboxPreference

@Composable
fun HistoryDeleteDialog(
    onDismissRequest: () -> Unit,
    onDelete: (Boolean) -> Unit,
) {
    var removeEverything by remember { mutableStateOf(false) }

    AlertDialog(
        fullWidthContent = true,
        title = stringResource(MR.strings.action_remove),
        summary = stringResource(MR.strings.dialog_with_checkbox_remove_description),
        content = {
            CheckboxPreference(
                checkboxLocation = CheckboxLocation.End,
                title = stringResource(MR.strings.dialog_with_checkbox_reset),
                checked = removeEverything,
                onCheckedChange = { removeEverything = it },
            )
        },
        onDismissRequest = onDismissRequest,
        actions = listOf(
            DialogAction(
                text = stringResource(MR.strings.action_cancel),
                onClick = onDismissRequest,
            ),
            DialogAction(
                text = stringResource(MR.strings.action_remove),
                onClick = {
                    onDelete(removeEverything)
                    onDismissRequest()
                },
                primary = true,
            ),
        ),
    )
}

@Composable
fun HistoryDeleteAllDialog(
    onDismissRequest: () -> Unit,
    onDelete: () -> Unit,
) {
    AlertDialog(
        title = stringResource(MR.strings.action_remove_everything),
        summary = stringResource(MR.strings.clear_history_confirmation),
        onDismissRequest = onDismissRequest,
        actions = listOf(
            DialogAction(
                text = stringResource(MR.strings.action_cancel),
                onClick = onDismissRequest,
            ),
            DialogAction(
                text = stringResource(MR.strings.action_ok),
                onClick = {
                    onDelete()
                    onDismissRequest()
                },
                primary = true,
            ),
        ),
    )
}

@PreviewLightDark
@Composable
private fun HistoryDeleteDialogPreview() {
    TachiyomiPreviewTheme {
        HistoryDeleteDialog(
            onDismissRequest = {},
            onDelete = {},
        )
    }
}
