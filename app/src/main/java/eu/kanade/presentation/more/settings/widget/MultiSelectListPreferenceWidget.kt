package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.miuix.AlertDialog
import tachiyomi.presentation.core.components.miuix.DialogAction
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.preference.CheckboxLocation
import top.yukonga.miuix.kmp.preference.CheckboxPreference

@Composable
fun <T> MultiSelectListPreferenceWidget(
    values: Set<T>,
    title: String,
    subtitle: String?,
    icon: ImageVector?,
    entries: Map<out T, String>,
    onValuesChange: (Set<T>) -> Unit,
) {
    var isDialogShown by remember { mutableStateOf(false) }

    TextPreferenceWidget(
        title = title,
        subtitle = subtitle,
        icon = icon,
        onPreferenceClick = { isDialogShown = true },
    )

    if (isDialogShown) {
        MultiSelectListPreferenceDialog(
            title = title,
            values = values,
            entries = entries,
            onValuesChange = onValuesChange,
            onDismissRequest = { isDialogShown = false },
        )
    }
}

@Composable
fun <T> MultiSelectListPreferenceDialog(
    title: String?,
    values: Set<T>,
    entries: Map<out T, String>,
    onValuesChange: (Set<T>) -> Unit,
    onDismissRequest: () -> Unit,
    message: String? = null,
) {
    val selected = remember {
        entries.keys
            .filter { values.contains(it) }
            .toMutableStateList()
    }
    AlertDialog(
        fullWidthContent = true,
        onDismissRequest = onDismissRequest,
        title = title,
        summary = message,
        content = {
            LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                entries.forEach { current ->
                    item {
                        val isSelected = selected.contains(current.key)
                        CheckboxPreference(
                            checkboxLocation = CheckboxLocation.End,
                            title = current.value,
                            checked = isSelected,
                            onCheckedChange = {
                                if (it) {
                                    selected.add(current.key)
                                } else {
                                    selected.remove(current.key)
                                }
                            },
                        )
                    }
                }
            }
        },
        actions = listOf(
            DialogAction(
                text = stringResource(MR.strings.action_cancel),
                onClick = onDismissRequest,
            ),
            DialogAction(
                text = stringResource(MR.strings.action_ok),
                onClick = {
                    // Values without an entry stay, as they can't be unselected here
                    onValuesChange(values.filterNot { it in entries.keys }.toMutableSet().apply { addAll(selected) })
                    onDismissRequest()
                },
                primary = true,
            ),
        ),
    )
}
