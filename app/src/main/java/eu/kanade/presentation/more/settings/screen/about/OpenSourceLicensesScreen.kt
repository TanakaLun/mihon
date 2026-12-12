package eu.kanade.presentation.more.settings.screen.about

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import com.mikepenz.aboutlibraries.ui.compose.variant.LibraryDetailMode
import com.mikepenz.aboutlibraries.ui.compose.variant.LibraryListScaffold
import eu.kanade.presentation.components.AppBar
import eu.kanade.tachiyomi.R
import mihon.core.navigation.LocalNavigator
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.LocalTopAppBarScrollBehavior
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.MihonTheme
import top.yukonga.miuix.kmp.basic.Text

@Composable
fun OpenSourceLicensesScreen() {
    val navigator = LocalNavigator.current
    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.licenses),
                navigateUp = navigator::pop,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        val scrollBehavior = LocalTopAppBarScrollBehavior.current
        val libs by produceLibraries(R.raw.aboutlibraries)
        LibraryListScaffold(
            libraries = libs?.libraries.orEmpty(),
            modifier = Modifier.fillMaxSize()
                .then(scrollBehavior?.let { Modifier.nestedScroll(it.nestedScrollConnection) } ?: Modifier),
            contentPadding = contentPadding,
            detailMode = LibraryDetailMode.Inline,
            row = { _, library, expanded, toggle ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = toggle)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = library.name,
                        style = MihonTheme.typography.titleMedium,
                    )
                    library.artifactVersion?.let {
                        Text(
                            text = it,
                            style = MihonTheme.typography.bodySmall,
                            color = MihonTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (expanded) {
                        library.licenses.forEach { license ->
                            Text(
                                text = license.name,
                                style = MihonTheme.typography.bodySmall,
                                color = MihonTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                }
            },
        )
    }
}
