package tachiyomi.presentation.core.components.miuix

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun AlertDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    actions: List<DialogAction> = emptyList(),
    dismissible: Boolean = true,
    fullWidthContent: Boolean = false,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    var visible by remember { mutableStateOf(true) }
    val horizontalMargin = DialogDefaults.insideMargin.width

    OverlayDialog(
        show = visible,
        modifier = modifier,
        title = title.takeUnless { fullWidthContent },
        summary = summary.takeUnless { fullWidthContent },
        insideMargin = if (fullWidthContent) {
            DpSize(0.dp, DialogDefaults.insideMargin.height)
        } else {
            DialogDefaults.insideMargin
        },
        onDismissRequest = if (dismissible) {
            { visible = false }
        } else {
            null
        },
        onDismissFinished = onDismissRequest,
    ) {
        if (content == null && !fullWidthContent) {
            DialogActions(actions)
        } else {
            Column(Modifier.fillMaxWidth()) {
                if (fullWidthContent) {
                    title?.let {
                        Text(
                            text = it,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = horizontalMargin),
                            style = MiuixTheme.textStyles.title4.copy(fontWeight = FontWeight.Medium),
                            color = DialogDefaults.titleColor(),
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                    summary?.let {
                        Text(
                            text = it,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = horizontalMargin),
                            style = MiuixTheme.textStyles.body1,
                            color = DialogDefaults.summaryColor(),
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                }
                content?.invoke(this)
                if (actions.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    DialogActions(
                        actions,
                        modifier = Modifier.padding(horizontal = if (fullWidthContent) horizontalMargin else 0.dp),
                    )
                }
            }
        }
    }
}
