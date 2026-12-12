package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.coroutines.launch
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.roundedfilled.Cancel
import mihon.icons.materialsymbols.roundedfilled.Error
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.miuix.AlertDialog
import tachiyomi.presentation.core.components.miuix.DialogAction
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.TextField

@Composable
fun EditTextPreferenceWidget(
    title: String,
    subtitle: String?,
    icon: ImageVector?,
    value: String,
    onConfirm: suspend (String) -> Boolean,
) {
    var isDialogShown by remember { mutableStateOf(false) }

    TextPreferenceWidget(
        title = title,
        subtitle = subtitle?.format(value),
        icon = icon,
        onPreferenceClick = { isDialogShown = true },
    )

    if (isDialogShown) {
        val scope = rememberCoroutineScope()
        val onDismissRequest = { isDialogShown = false }
        val textFieldState = rememberTextFieldState(value)
        val text = textFieldState.text.toString()
        AlertDialog(
            onDismissRequest = onDismissRequest,
            title = title,
            content = {
                TextField(
                    state = textFieldState,
                    trailingIcon = {
                        if (text.isBlank()) {
                            Icon(imageVector = MaterialSymbols.RoundedFilled.Error, contentDescription = null)
                        } else {
                            IconButton(onClick = { textFieldState.clearText() }) {
                                Icon(imageVector = MaterialSymbols.RoundedFilled.Cancel, contentDescription = null)
                            }
                        }
                    },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            actions = listOf(
                DialogAction(
                    text = stringResource(MR.strings.action_cancel),
                    onClick = onDismissRequest,
                ),
                DialogAction(
                    text = stringResource(MR.strings.action_ok),
                    enabled = text != value && text.isNotBlank(),
                    onClick = {
                        scope.launch {
                            if (onConfirm(text)) {
                                onDismissRequest()
                            }
                        }
                    },
                    primary = true,
                ),
            ),
        )
    }
}
