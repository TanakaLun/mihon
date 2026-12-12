package eu.kanade.presentation.manga.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.CheckBoxOutlineBlank
import mihon.icons.materialsymbols.roundedfilled.DisabledByDefault
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.components.miuix.AlertDialog
import tachiyomi.presentation.core.components.miuix.DialogAction
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.MihonTheme
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.LocalContentColor

@Composable
fun ScanlatorFilterDialog(
    availableScanlators: Set<String>,
    excludedScanlators: Set<String>,
    onDismissRequest: () -> Unit,
    onConfirm: (Set<String>) -> Unit,
) {
    // An exclusion no chapter names on its own, like a joint credit stored whole before chapters listed their
    // scanlators, still filters chapters, so it is listed too
    val sortedAvailableScanlators = remember(availableScanlators, excludedScanlators) {
        (availableScanlators + excludedScanlators).sortedWith(
            compareBy<String> { it.isEmpty() }.thenComparing(String.CASE_INSENSITIVE_ORDER),
        )
    }
    val mutableExcludedScanlators = remember(excludedScanlators) { excludedScanlators.toMutableStateList() }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = stringResource(MR.strings.exclude_scanlators),
        content = body@{
            if (sortedAvailableScanlators.isEmpty()) {
                Text(text = stringResource(MR.strings.no_scanlators_found))
                return@body
            }
            Box(Modifier.weight(1f, fill = false)) {
                val state = rememberLazyListState()
                LazyColumn(state = state) {
                    sortedAvailableScanlators.forEach { scanlator ->
                        item {
                            val isExcluded = mutableExcludedScanlators.contains(scanlator)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clickable {
                                        if (isExcluded) {
                                            mutableExcludedScanlators.remove(scanlator)
                                        } else {
                                            mutableExcludedScanlators.add(scanlator)
                                        }
                                    }
                                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                    .clip(MihonTheme.shapes.small)
                                    .fillMaxWidth()
                                    .padding(horizontal = MihonTheme.padding.small),
                            ) {
                                Icon(
                                    imageVector = if (isExcluded) {
                                        MaterialSymbols.RoundedFilled.DisabledByDefault
                                    } else {
                                        MaterialSymbols.Rounded.CheckBoxOutlineBlank
                                    },
                                    tint = if (isExcluded) {
                                        MihonTheme.colorScheme.primary
                                    } else {
                                        LocalContentColor.current
                                    },
                                    contentDescription = null,
                                )
                                if (scanlator.isEmpty()) {
                                    Column(modifier = Modifier.padding(start = 24.dp)) {
                                        Text(
                                            text = stringResource(MR.strings.unknown),
                                            style = MihonTheme.typography.bodyMedium,
                                            fontStyle = FontStyle.Italic,
                                        )
                                        Text(
                                            text = stringResource(MR.strings.scanlator_unknown_summary),
                                            style = MihonTheme.typography.bodySmall,
                                            color = MihonTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                } else {
                                    Text(
                                        text = scanlator,
                                        style = MihonTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(start = 24.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                if (state.canScrollBackward) HorizontalDivider(modifier = Modifier.align(Alignment.TopCenter))
                if (state.canScrollForward) HorizontalDivider(modifier = Modifier.align(Alignment.BottomCenter))
            }
        },
        actions = if (sortedAvailableScanlators.isEmpty()) {
            listOf(DialogAction(text = stringResource(MR.strings.action_cancel), onClick = onDismissRequest))
        } else {
            listOf(
                DialogAction(text = stringResource(MR.strings.action_ok), primary = true, onClick = {
                    onConfirm(mutableExcludedScanlators.toSet())
                    onDismissRequest()
                }),
                DialogAction(
                    text = stringResource(
                        if (mutableExcludedScanlators.isEmpty()) {
                            MR.strings.action_select_all
                        } else {
                            MR.strings.action_reset
                        },
                    ),
                    onClick = {
                        if (mutableExcludedScanlators.isEmpty()) {
                            mutableExcludedScanlators.addAll(sortedAvailableScanlators)
                        } else {
                            mutableExcludedScanlators.clear()
                        }
                    },
                ),
                DialogAction(text = stringResource(MR.strings.action_cancel), onClick = onDismissRequest),
            )
        },
    )
}
