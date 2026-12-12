package eu.kanade.presentation.browse.components

import androidx.compose.runtime.Composable
import tachiyomi.domain.manga.model.Manga
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.miuix.AlertDialog
import tachiyomi.presentation.core.components.miuix.DialogAction
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun RemoveMangaDialog(
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    mangaToRemove: Manga,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = stringResource(MR.strings.are_you_sure),
        summary = stringResource(MR.strings.remove_manga, mangaToRemove.title),
        actions = listOf(
            DialogAction(
                text = stringResource(MR.strings.action_cancel),
                onClick = onDismissRequest,
            ),
            DialogAction(
                text = stringResource(MR.strings.action_remove),
                onClick = {
                    onDismissRequest()
                    onConfirm()
                },
                primary = true,
            ),
        ),
    )
}
