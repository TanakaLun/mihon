package eu.kanade.presentation.reader

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import eu.kanade.presentation.components.AdaptiveSheet
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.SheetCard
import tachiyomi.presentation.core.components.miuix.AlertDialog
import tachiyomi.presentation.core.components.miuix.DialogAction
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.preference.ArrowPreference

@Composable
fun ReaderPageActionsDialog(
    onDismissRequest: () -> Unit,
    onSetAsCover: () -> Unit,
    onShare: (Boolean) -> Unit,
    onSave: () -> Unit,
) {
    var showSetCoverDialog by remember { mutableStateOf(false) }

    AdaptiveSheet(onDismissRequest = onDismissRequest) {
        SheetCard {
            ArrowPreference(
                title = stringResource(MR.strings.set_as_cover),
                onClick = { showSetCoverDialog = true },
            )
            ArrowPreference(
                title = stringResource(MR.strings.action_copy_to_clipboard),
                onClick = {
                    onShare(true)
                    onDismissRequest()
                },
            )
            ArrowPreference(
                title = stringResource(MR.strings.action_share),
                onClick = {
                    onShare(false)
                    onDismissRequest()
                },
            )
            ArrowPreference(
                title = stringResource(MR.strings.action_save),
                onClick = {
                    onSave()
                    onDismissRequest()
                },
            )
        }
    }

    if (showSetCoverDialog) {
        SetCoverDialog(
            onConfirm = {
                onSetAsCover()
                showSetCoverDialog = false
            },
            onDismiss = { showSetCoverDialog = false },
        )
    }
}

@Composable
private fun SetCoverDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        summary = stringResource(MR.strings.confirm_set_image_as_cover),
        onDismissRequest = onDismiss,
        actions = listOf(
            DialogAction(
                text = stringResource(MR.strings.action_cancel),
                onClick = onDismiss,
            ),
            DialogAction(
                text = stringResource(MR.strings.action_ok),
                onClick = onConfirm,
                primary = true,
            ),
        ),
    )
}
