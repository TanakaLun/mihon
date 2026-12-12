package eu.kanade.presentation.reader.settings

import androidx.compose.runtime.Composable
import dev.icerock.moko.resources.StringResource
import tachiyomi.presentation.core.components.SelectItem
import tachiyomi.presentation.core.i18n.stringResource

@Composable
internal fun ReaderDropdownItem(
    label: StringResource,
    options: List<StringResource>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    SelectItem(
        label = stringResource(label),
        options = options.map { stringResource(it) }.toTypedArray(),
        selectedIndex = selectedIndex,
        onSelect = onSelect,
    )
}
