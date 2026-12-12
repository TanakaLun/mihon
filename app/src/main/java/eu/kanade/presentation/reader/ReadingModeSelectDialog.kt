package eu.kanade.presentation.reader

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.StringResource
import eu.kanade.domain.manga.model.readingMode
import eu.kanade.presentation.reader.components.ModeSelectionSheet
import eu.kanade.tachiyomi.ui.reader.setting.ReaderSettingsViewModel
import eu.kanade.tachiyomi.ui.reader.setting.ReadingMode
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun ReadingModeSelectDialog(
    onDismissRequest: () -> Unit,
    viewModel: ReaderSettingsViewModel,
    onChange: (StringResource) -> Unit,
) {
    val manga by viewModel.mangaFlow.collectAsState()
    val readingMode = remember(manga) { ReadingMode.fromPreference(manga?.readingMode?.toInt()) }

    var selected by remember(readingMode) { mutableStateOf(readingMode) }

    ModeSelectionSheet(
        title = stringResource(MR.strings.pref_category_for_this_series),
        label = stringResource(MR.strings.pref_category_reading_mode),
        options = ReadingMode.entries.map { stringResource(it.stringRes) },
        selectedIndex = ReadingMode.entries.indexOf(selected),
        onSelect = { selected = ReadingMode.entries[it] },
        onDismissRequest = onDismissRequest,
        onApply = {
            viewModel.setReadingMode(selected)
            onChange(selected.stringRes)
        },
    )
}
