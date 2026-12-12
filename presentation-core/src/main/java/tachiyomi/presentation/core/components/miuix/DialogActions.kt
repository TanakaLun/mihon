package tachiyomi.presentation.core.components.miuix

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.TextButton

class DialogAction(
    val text: String,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
    val primary: Boolean = false,
)

@Composable
fun DialogActions(actions: List<DialogAction>, modifier: Modifier = Modifier) {
    if (actions.size > 2) {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            actions.forEach { action ->
                ActionButton(action, Modifier.fillMaxWidth())
            }
        }
    } else {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            actions.forEach { action ->
                ActionButton(action, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ActionButton(action: DialogAction, modifier: Modifier) {
    TextButton(
        text = action.text,
        onClick = action.onClick,
        modifier = modifier,
        enabled = action.enabled,
        colors = if (action.primary) {
            ButtonDefaults.textButtonColorsPrimary()
        } else {
            ButtonDefaults.textButtonColors()
        },
    )
}
