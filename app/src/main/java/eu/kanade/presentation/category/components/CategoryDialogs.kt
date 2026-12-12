package eu.kanade.presentation.category.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.state.ToggleableState
import eu.kanade.core.preference.asToggleableState
import eu.kanade.presentation.category.visualName
import tachiyomi.core.common.preference.CheckboxState
import tachiyomi.domain.category.model.Category
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.miuix.AlertDialog
import tachiyomi.presentation.core.components.miuix.DialogAction
import tachiyomi.presentation.core.components.miuix.TriStateCheckboxPreference
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun CategoryCreateDialog(
    onDismissRequest: () -> Unit,
    onCreate: (String) -> Unit,
    categories: List<String>,
) {
    val nameState = rememberTextFieldState()
    val name = nameState.text.toString()

    val focusRequester = remember { FocusRequester() }
    val nameAlreadyExists = remember(name) { categories.contains(name) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = stringResource(MR.strings.action_add_category),
        content = {
            TextField(
                modifier = Modifier
                    .focusRequester(focusRequester),
                state = nameState,
                label = stringResource(MR.strings.name),
                lineLimits = TextFieldLineLimits.SingleLine,
            )
            val msgRes = if (name.isNotEmpty() && nameAlreadyExists) {
                MR.strings.error_category_exists
            } else {
                MR.strings.information_required_plain
            }
            Text(
                color = if (name.isNotEmpty() &&
                    nameAlreadyExists
                ) {
                    MiuixTheme.colorScheme.error
                } else {
                    MiuixTheme.colorScheme.onSurfaceVariantSummary
                },
                text = stringResource(msgRes),
            )
        },
        actions = listOf(
            DialogAction(
                text = stringResource(MR.strings.action_cancel),
                onClick = onDismissRequest,
            ),
            DialogAction(
                text = stringResource(MR.strings.action_add),
                enabled = name.isNotEmpty() && !nameAlreadyExists,
                onClick = {
                    onCreate(name)
                    onDismissRequest()
                },
                primary = true,
            ),
        ),
    )

    LaunchedEffect(focusRequester) {
        focusRequester.requestFocus()
    }
}

@Composable
fun CategoryRenameDialog(
    onDismissRequest: () -> Unit,
    onRename: (String) -> Unit,
    categories: List<String>,
    category: String,
) {
    val nameState = rememberTextFieldState(category)
    val name = nameState.text.toString()
    val valueHasChanged = name != category

    val focusRequester = remember { FocusRequester() }
    val nameAlreadyExists = remember(name) { categories.contains(name) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = stringResource(MR.strings.action_rename_category),
        content = {
            TextField(
                modifier = Modifier.focusRequester(focusRequester),
                state = nameState,
                label = stringResource(MR.strings.name),
                lineLimits = TextFieldLineLimits.SingleLine,
            )
            val msgRes = if (valueHasChanged && nameAlreadyExists) {
                MR.strings.error_category_exists
            } else {
                MR.strings.information_required_plain
            }
            Text(
                color = if (valueHasChanged &&
                    nameAlreadyExists
                ) {
                    MiuixTheme.colorScheme.error
                } else {
                    MiuixTheme.colorScheme.onSurfaceVariantSummary
                },
                text = stringResource(msgRes),
            )
        },
        actions = listOf(
            DialogAction(
                text = stringResource(MR.strings.action_cancel),
                onClick = onDismissRequest,
            ),
            DialogAction(
                text = stringResource(MR.strings.action_ok),
                enabled = valueHasChanged && name.isNotEmpty() && !nameAlreadyExists,
                onClick = {
                    onRename(name)
                    onDismissRequest()
                },
                primary = true,
            ),
        ),
    )

    LaunchedEffect(focusRequester) {
        focusRequester.requestFocus()
    }
}

@Composable
fun CategoryDeleteDialog(
    onDismissRequest: () -> Unit,
    onDelete: () -> Unit,
    category: String,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = stringResource(MR.strings.delete_category),
        summary = stringResource(MR.strings.delete_category_confirmation, category),
        actions = listOf(
            DialogAction(
                text = stringResource(MR.strings.action_cancel),
                onClick = onDismissRequest,
            ),
            DialogAction(
                text = stringResource(MR.strings.action_ok),
                onClick = {
                    onDelete()
                    onDismissRequest()
                },
                primary = true,
            ),
        ),
    )
}

@Composable
fun ChangeCategoryDialog(
    initialSelection: List<CheckboxState<Category>>,
    onDismissRequest: () -> Unit,
    onEditCategories: () -> Unit,
    onConfirm: (List<Long>, List<Long>) -> Unit,
) {
    if (initialSelection.isEmpty()) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            title = stringResource(MR.strings.action_move_category),
            summary = stringResource(MR.strings.information_empty_category_dialog),
            actions = listOf(
                DialogAction(
                    text = stringResource(MR.strings.action_edit_categories),
                    onClick = {
                        onDismissRequest()
                        onEditCategories()
                    },
                ),
            ),
        )
        return
    }
    var selection by remember { mutableStateOf(initialSelection) }
    AlertDialog(
        fullWidthContent = true,
        onDismissRequest = onDismissRequest,
        actions = listOf(
            DialogAction(text = stringResource(MR.strings.action_ok), primary = true, onClick = {
                onConfirm(
                    selection.filter {
                        it is CheckboxState.State.Checked || it is CheckboxState.TriState.Include
                    }.map { it.value.id },
                    selection.filter {
                        it is CheckboxState.State.None ||
                            it is CheckboxState.TriState.None
                    }.map { it.value.id },
                )
                onDismissRequest()
            }),
            DialogAction(text = stringResource(MR.strings.action_edit), onClick = {
                onDismissRequest()
                onEditCategories()
            }),
            DialogAction(text = stringResource(MR.strings.action_cancel), onClick = onDismissRequest),
        ),
        title = stringResource(MR.strings.action_move_category),
        content = {
            Column(
                modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
            ) {
                selection.forEach { checkbox ->
                    val onChange: (CheckboxState<Category>) -> Unit = {
                        val index = selection.indexOf(it)
                        if (index != -1) {
                            val mutableList = selection.toMutableList()
                            mutableList[index] = it.next()
                            selection = mutableList.toList()
                        }
                    }
                    TriStateCheckboxPreference(
                        title = checkbox.value.visualName,
                        state = when (checkbox) {
                            is CheckboxState.TriState -> checkbox.asToggleableState()
                            is CheckboxState.State -> ToggleableState(checkbox.isChecked)
                        },
                        onClick = { onChange(checkbox) },
                    )
                }
            }
        },
    )
}
