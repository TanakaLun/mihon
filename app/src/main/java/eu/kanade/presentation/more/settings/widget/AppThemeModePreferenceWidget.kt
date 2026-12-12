package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import eu.kanade.domain.ui.model.ThemeMode
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.miuix.MiuixTabItem
import tachiyomi.presentation.core.components.miuix.MiuixTabRow
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val options = mapOf(
    ThemeMode.SYSTEM to MR.strings.theme_system,
    ThemeMode.LIGHT to MR.strings.theme_light,
    ThemeMode.DARK to MR.strings.theme_dark,
)

@Composable
internal fun AppThemeModePreferenceWidget(
    value: ThemeMode,
    onItemClick: (ThemeMode) -> Unit,
) {
    BasePreferenceWidget(
        subcomponent = {
            val entries = options.entries.toList()
            MiuixTabRow(
                items = entries.map { (_, labelRes) -> MiuixTabItem(stringResource(labelRes)) },
                selectedTabIndex = entries.indexOfFirst { it.key == value },
                onTabSelected = { onItemClick(entries[it].key) },
                modifier = Modifier.padding(horizontal = PrefsHorizontalPadding),
                containerColor = MiuixTheme.colorScheme.surfaceContainerHigh,
            )
        },
    )
}
