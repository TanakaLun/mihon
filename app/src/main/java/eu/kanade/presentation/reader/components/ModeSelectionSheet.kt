package eu.kanade.presentation.reader.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import eu.kanade.presentation.components.AdaptiveSheet
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Check
import mihon.icons.materialsymbols.rounded.Close
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.SelectItem
import tachiyomi.presentation.core.components.SheetCard
import tachiyomi.presentation.core.components.miuix.IconButton
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.theme.LocalDismissState

@Composable
fun ModeSelectionSheet(
    title: String,
    label: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    onApply: () -> Unit,
) {
    AdaptiveSheet(
        onDismissRequest = onDismissRequest,
        title = title,
        startAction = {
            val dismissState = LocalDismissState.current
            SheetAction(
                icon = MaterialSymbols.Rounded.Close,
                description = stringResource(MR.strings.action_cancel),
                onClick = { dismissState?.invoke() ?: onDismissRequest() },
            )
        },
        endAction = {
            val dismissState = LocalDismissState.current
            SheetAction(
                icon = MaterialSymbols.Rounded.Check,
                description = stringResource(MR.strings.action_apply),
                onClick = {
                    onApply()
                    dismissState?.invoke() ?: onDismissRequest()
                },
            )
        },
    ) {
        SheetCard {
            SelectItem(
                label = label,
                options = options.toTypedArray(),
                selectedIndex = selectedIndex,
                onSelect = onSelect,
            )
        }
    }
}

@Composable
private fun SheetAction(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    IconButton(onClick = onClick) {
        Icon(imageVector = icon, contentDescription = description)
    }
}
