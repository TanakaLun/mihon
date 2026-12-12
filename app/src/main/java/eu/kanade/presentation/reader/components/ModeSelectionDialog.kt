package eu.kanade.presentation.reader.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.theme.TachiyomiPreviewTheme
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.SheetCard
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.components.miuix.DialogAction
import tachiyomi.presentation.core.components.miuix.DialogActions
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text

@Composable
fun ModeSelectionDialog(
    onApply: () -> Unit,
    onUseDefault: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SheetCard { content() }
        DialogActions(
            actions = buildList {
                if (onUseDefault != null) {
                    add(
                        DialogAction(
                            text = stringResource(MR.strings.action_revert_to_default),
                            onClick = onUseDefault,
                        ),
                    )
                }
                add(DialogAction(text = stringResource(MR.strings.action_apply), onClick = onApply, primary = true))
            },
        )
    }
}

@PreviewLightDark
@Composable
private fun Preview() {
    TachiyomiPreviewTheme {
        Surface {
            Column {
                ModeSelectionDialog(
                    onApply = {},
                    onUseDefault = {},
                ) {
                    Text("Dummy content")
                }

                ModeSelectionDialog(
                    onApply = {},
                ) {
                    Text("Dummy content without default")
                }
            }
        }
    }
}
