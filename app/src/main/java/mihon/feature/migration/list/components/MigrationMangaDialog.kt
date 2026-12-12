package mihon.feature.migration.list.components

import androidx.compose.runtime.Composable
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.miuix.AlertDialog
import tachiyomi.presentation.core.components.miuix.DialogAction
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun MigrationMangaDialog(
    onDismissRequest: () -> Unit,
    copy: Boolean,
    totalCount: Int,
    skippedCount: Int,
    onMigrate: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = pluralStringResource(
            resource = if (copy) {
                MR.plurals.migrationListScreen_migrateDialog_copyTitle
            } else {
                MR.plurals.migrationListScreen_migrateDialog_migrateTitle
            },
            count = totalCount,
            totalCount,
        ),
        summary = if (skippedCount > 0) {
            pluralStringResource(
                resource = MR.plurals.migrationListScreen_migrateDialog_skipText,
                count = skippedCount,
                skippedCount,
            )
        } else {
            null
        },
        actions = listOf(
            DialogAction(
                text = stringResource(MR.strings.migrationListScreen_migrateDialog_cancelLabel),
                onClick = onDismissRequest,
            ),
            DialogAction(
                text = stringResource(
                    resource = if (copy) {
                        MR.strings.migrationListScreen_migrateDialog_copyLabel
                    } else {
                        MR.strings.migrationListScreen_migrateDialog_migrateLabel
                    },
                ),
                onClick = onMigrate,
                primary = true,
            ),
        ),
    )
}
