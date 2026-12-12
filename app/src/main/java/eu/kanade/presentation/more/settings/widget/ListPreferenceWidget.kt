package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.miuix.AlertDialog
import tachiyomi.presentation.core.components.miuix.DialogAction
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.preference.RadioButtonPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun <T> ListPreferenceWidget(
    value: T,
    title: String,
    subtitle: String?,
    icon: ImageVector?,
    entries: Map<out T, String>,
    onValueChange: (T) -> Unit,
) {
    val keys = entries.keys.toList()
    OverlayDropdownPreference(
        title = title,
        summary = subtitle,
        startAction = icon?.let { image ->
            {
                Icon(
                    imageVector = image,
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        },
        items = entries.values.toList(),
        selectedIndex = keys.indexOf(value).coerceAtLeast(0),
        onSelectedIndexChange = { index -> onValueChange(keys[index]) },
    )
}

@Composable
fun <T> ListPreferenceDialog(
    title: String?,
    value: T,
    entries: Map<out T, String>,
    onValueChange: (T) -> Unit,
    onDismissRequest: () -> Unit,
    message: String? = null,
) {
    AlertDialog(
        fullWidthContent = true,
        onDismissRequest = onDismissRequest,
        title = title,
        summary = message,
        content = {
            LazyColumn(Modifier.weight(1f, fill = false)) {
                entries.forEach { current ->
                    item {
                        RadioButtonPreference(
                            title = current.value,
                            selected = value == current.key,
                            onClick = {
                                onValueChange(current.key)
                                onDismissRequest()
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
        ),
    )
}
