package mihon.feature.migration.list.components

import androidx.compose.runtime.Composable
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.miuix.AlertDialog
import tachiyomi.presentation.core.components.miuix.DialogAction
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun MigrationExitDialog(
    onDismissRequest: () -> Unit,
    exitMigration: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = stringResource(MR.strings.migrationListScreen_exitDialogTitle),
        actions = listOf(
            DialogAction(
                text = stringResource(MR.strings.migrationListScreen_exitDialog_cancelLabel),
                onClick = onDismissRequest,
            ),
            DialogAction(
                text = stringResource(MR.strings.migrationListScreen_exitDialog_stopLabel),
                onClick = exitMigration,
                primary = true,
            ),
        ),
    )
}
