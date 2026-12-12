package eu.kanade.presentation.track

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.StringResource
import eu.kanade.presentation.theme.TachiyomiPreviewTheme
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.FastScrollLazyColumn
import tachiyomi.presentation.core.components.WheelNumberPicker
import tachiyomi.presentation.core.components.WheelTextPicker
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.components.miuix.DialogAction
import tachiyomi.presentation.core.components.miuix.SheetDialogContent
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.SelectableDates
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.NumberPicker
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.preference.RadioButtonPreference
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset

@Composable
fun TrackStatusSelector(
    selection: Long,
    onSelectionChange: (Long) -> Unit,
    selections: Map<Long, StringResource?>,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    BaseSelector(
        title = stringResource(MR.strings.status),
        content = {
            val state = rememberLazyListState()
            FastScrollLazyColumn(state = state) {
                selections.forEach { (key, value) ->
                    val isSelected = selection == key
                    item {
                        RadioButtonPreference(
                            title = value?.let {
                                stringResource(it)
                            } ?: "",
                            selected = isSelected,
                            onClick = { onSelectionChange(key) },
                            insideMargin = PaddingValues(vertical = 12.dp),
                        )
                    }
                }
            }
            if (state.canScrollBackward) HorizontalDivider(modifier = Modifier.align(Alignment.TopCenter))
            if (state.canScrollForward) HorizontalDivider(modifier = Modifier.align(Alignment.BottomCenter))
        },
        onConfirm = onConfirm,
        onDismissRequest = onDismissRequest,
    )
}

@Composable
fun TrackChapterSelector(
    selection: Int,
    onSelectionChange: (Int) -> Unit,
    range: Iterable<Int>,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    BaseSelector(
        title = stringResource(MR.strings.chapters),
        content = {
            WheelNumberPicker(
                items = range.toList(),
                modifier = Modifier.align(Alignment.Center),
                startIndex = selection,
                onSelectionChanged = { onSelectionChange(it) },
            )
        },
        onConfirm = onConfirm,
        onDismissRequest = onDismissRequest,
    )
}

@Composable
fun TrackScoreSelector(
    selection: String,
    onSelectionChange: (String) -> Unit,
    selections: List<String>,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    BaseSelector(
        title = stringResource(MR.strings.score),
        content = {
            WheelTextPicker(
                items = selections,
                modifier = Modifier.align(Alignment.Center),
                startIndex = selections.indexOf(selection).takeIf { it > 0 } ?: (selections.size / 2),
                onSelectionChanged = { onSelectionChange(selections[it]) },
            )
        },
        onConfirm = onConfirm,
        onDismissRequest = onDismissRequest,
    )
}

@Composable
fun TrackDateSelector(
    title: String,
    initialSelectedDateMillis: Long,
    selectableDates: SelectableDates,
    onConfirm: (Long) -> Unit,
    onRemove: (() -> Unit)?,
    onDismissRequest: () -> Unit,
) {
    val initialDate = remember(initialSelectedDateMillis) {
        Instant.ofEpochMilli(initialSelectedDateMillis).atZone(ZoneOffset.UTC).toLocalDate()
    }
    var year by remember(initialSelectedDateMillis) { mutableIntStateOf(initialDate.year) }
    var month by remember(initialSelectedDateMillis) { mutableIntStateOf(initialDate.monthValue) }
    var day by remember(initialSelectedDateMillis) { mutableIntStateOf(initialDate.dayOfMonth) }
    val maxDay = YearMonth.of(year, month).lengthOfMonth()
    LaunchedEffect(maxDay) {
        if (day > maxDay) day = maxDay
    }
    val selectedMillis = remember(year, month, day) {
        LocalDate.of(year, month, day.coerceAtMost(maxDay))
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
    }
    val selectable = selectableDates.isSelectableDate(selectedMillis)
    SheetDialogContent(
        title = title,
        actions = buildList {
            if (onRemove != null) {
                add(
                    DialogAction(
                        text = stringResource(MR.strings.action_ok),
                        enabled = selectable,
                        primary = true,
                        onClick = { onConfirm(selectedMillis) },
                    ),
                )
                add(DialogAction(text = stringResource(MR.strings.action_remove), onClick = onRemove))
                add(DialogAction(text = stringResource(MR.strings.action_cancel), onClick = onDismissRequest))
            } else {
                add(DialogAction(text = stringResource(MR.strings.action_cancel), onClick = onDismissRequest))
                add(
                    DialogAction(
                        text = stringResource(MR.strings.action_ok),
                        enabled = selectable,
                        primary = true,
                        onClick = { onConfirm(selectedMillis) },
                    ),
                )
            }
        },
        content = {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                NumberPicker(
                    value = year,
                    onValueChange = { year = it },
                    range = 1970..2100,
                    label = { it.toString() },
                    modifier = Modifier.weight(1f).height(180.dp),
                )
                NumberPicker(
                    value = month,
                    onValueChange = { month = it },
                    range = 1..12,
                    label = { it.toString().padStart(2, '0') },
                    modifier = Modifier.weight(1f).height(180.dp),
                )
                NumberPicker(
                    value = day,
                    onValueChange = { day = it },
                    range = 1..maxDay,
                    label = { it.toString().padStart(2, '0') },
                    modifier = Modifier.weight(1f).height(180.dp),
                )
            }
        },
    )
}

@Composable
private fun BaseSelector(
    title: String,
    content: @Composable BoxScope.() -> Unit,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    SheetDialogContent(
        title = title,
        actions = listOf(
            DialogAction(text = stringResource(MR.strings.action_cancel), onClick = onDismissRequest),
            DialogAction(text = stringResource(MR.strings.action_ok), primary = true, onClick = onConfirm),
        ),
        content = { Box(Modifier.fillMaxWidth().weight(1f, fill = false), content = content) },
    )
}

@PreviewLightDark
@Composable
private fun TrackStatusSelectorPreviews() {
    TachiyomiPreviewTheme {
        Surface {
            TrackStatusSelector(
                selection = 1,
                onSelectionChange = {},
                selections = mapOf(
                    // Anilist values
                    1L to MR.strings.reading,
                    2L to MR.strings.plan_to_read,
                    3L to MR.strings.completed,
                    4L to MR.strings.on_hold,
                    5L to MR.strings.dropped,
                    6L to MR.strings.repeating,
                ),
                onConfirm = {},
                onDismissRequest = {},
            )
        }
    }
}
