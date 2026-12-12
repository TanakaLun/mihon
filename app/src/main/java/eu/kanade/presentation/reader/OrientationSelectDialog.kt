package eu.kanade.presentation.reader

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.StringResource
import eu.kanade.domain.manga.model.readerOrientation
import eu.kanade.presentation.reader.components.ModeSelectionSheet
import eu.kanade.tachiyomi.ui.reader.setting.ReaderOrientation
import eu.kanade.tachiyomi.ui.reader.setting.ReaderSettingsViewModel
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun OrientationSelectDialog(
    onDismissRequest: () -> Unit,
    viewModel: ReaderSettingsViewModel,
    onChange: (StringResource) -> Unit,
) {
    val manga by viewModel.mangaFlow.collectAsState()
    val orientation = remember(manga) { ReaderOrientation.fromPreference(manga?.readerOrientation?.toInt()) }

    var selected by remember(orientation) { mutableStateOf(orientation) }

    ModeSelectionSheet(
        title = stringResource(MR.strings.pref_category_for_this_series),
        label = stringResource(MR.strings.rotation_type),
        options = ReaderOrientation.entries.map { stringResource(it.stringRes) },
        selectedIndex = ReaderOrientation.entries.indexOf(selected),
        onSelect = { selected = ReaderOrientation.entries[it] },
        onDismissRequest = onDismissRequest,
        onApply = {
            viewModel.setOrientation(selected)
            onChange(selected.stringRes)
        },
    )
}
