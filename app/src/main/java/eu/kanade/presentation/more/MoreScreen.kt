package eu.kanade.presentation.more

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.more.settings.widget.SwitchPreferenceWidget
import eu.kanade.presentation.more.settings.widget.TextPreferenceWidget
import eu.kanade.tachiyomi.ui.more.DownloadQueueState
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.Help
import mihon.icons.materialsymbols.automirroredrounded.Label
import mihon.icons.materialsymbols.rounded.CloudOff
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.Eyeglasses2
import mihon.icons.materialsymbols.rounded.Info
import mihon.icons.materialsymbols.rounded.QueryStats
import mihon.icons.materialsymbols.rounded.Settings
import mihon.icons.materialsymbols.rounded.Storage
import mihon.icons.materialsymbols.roundedfilled.VolunteerActivism
import tachiyomi.core.common.Constants
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.CardItem
import tachiyomi.presentation.core.components.FastScrollLazyColumn
import tachiyomi.presentation.core.components.groupedCardItems
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.SmallTitle

@Composable
fun MoreScreen(
    downloadQueueStateProvider: () -> DownloadQueueState,
    downloadedOnly: Boolean,
    onDownloadedOnlyChange: (Boolean) -> Unit,
    incognitoMode: Boolean,
    onIncognitoModeChange: (Boolean) -> Unit,
    onClickDownloadQueue: () -> Unit,
    onClickCategories: () -> Unit,
    onClickStats: () -> Unit,
    onClickDataAndStorage: () -> Unit,
    onClickSettings: () -> Unit,
    onClickSupport: () -> Unit,
    onClickAbout: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current

    Scaffold { contentPadding ->
        FastScrollLazyColumn(contentPadding = contentPadding) {
            item {
                LogoHeader(iconPadding = PaddingValues(vertical = 24.dp))
            }
            item { SmallTitle(text = stringResource(MR.strings.pref_category_general)) }
            groupedCardItems(
                keyPrefix = "more-general",
                outerTopPadding = 0.dp,
                outerBottomPadding = 12.dp,
                items = listOf(
                    CardItem("downloaded_only") {
                        SwitchPreferenceWidget(
                            title = stringResource(MR.strings.label_downloaded_only),
                            subtitle = stringResource(MR.strings.downloaded_only_summary),
                            icon = MaterialSymbols.Rounded.CloudOff,
                            checked = downloadedOnly,
                            onCheckedChanged = onDownloadedOnlyChange,
                        )
                    },
                    CardItem("incognito") {
                        SwitchPreferenceWidget(
                            title = stringResource(MR.strings.pref_incognito_mode),
                            subtitle = stringResource(MR.strings.pref_incognito_mode_summary),
                            icon = MaterialSymbols.Rounded.Eyeglasses2,
                            checked = incognitoMode,
                            onCheckedChanged = onIncognitoModeChange,
                        )
                    },
                ),
            )
            item { SmallTitle(text = stringResource(MR.strings.pref_category_downloads)) }
            groupedCardItems(
                keyPrefix = "more-downloads",
                outerTopPadding = 0.dp,
                outerBottomPadding = 12.dp,
                items = listOf(
                    CardItem("queue") {
                        val downloadQueueState = downloadQueueStateProvider()
                        TextPreferenceWidget(
                            title = stringResource(MR.strings.label_download_queue),
                            subtitle = when (downloadQueueState) {
                                DownloadQueueState.Stopped -> null
                                is DownloadQueueState.Paused -> {
                                    val pending = downloadQueueState.pending
                                    if (pending == 0) {
                                        stringResource(MR.strings.paused)
                                    } else {
                                        "${stringResource(MR.strings.paused)} • ${
                                            pluralStringResource(
                                                MR.plurals.download_queue_summary,
                                                count = pending,
                                                pending,
                                            )
                                        }"
                                    }
                                }
                                is DownloadQueueState.Downloading -> {
                                    val pending = downloadQueueState.pending
                                    pluralStringResource(MR.plurals.download_queue_summary, count = pending, pending)
                                }
                            },
                            icon = MaterialSymbols.Rounded.Download,
                            onPreferenceClick = onClickDownloadQueue,
                        )
                    },
                    CardItem("categories") {
                        TextPreferenceWidget(
                            title = stringResource(MR.strings.categories),
                            icon = MaterialSymbols.AutoMirroredRounded.Label,
                            onPreferenceClick = onClickCategories,
                        )
                    },
                    CardItem("stats") {
                        TextPreferenceWidget(
                            title = stringResource(MR.strings.label_stats),
                            icon = MaterialSymbols.Rounded.QueryStats,
                            onPreferenceClick = onClickStats,
                        )
                    },
                    CardItem("data") {
                        TextPreferenceWidget(
                            title = stringResource(MR.strings.label_data_storage),
                            icon = MaterialSymbols.Rounded.Storage,
                            onPreferenceClick = onClickDataAndStorage,
                        )
                    },
                ),
            )
            item { SmallTitle(text = stringResource(MR.strings.pref_category_about)) }
            groupedCardItems(
                keyPrefix = "more-about",
                outerTopPadding = 0.dp,
                outerBottomPadding = 12.dp,
                items = listOf(
                    CardItem("settings") {
                        TextPreferenceWidget(
                            title = stringResource(MR.strings.label_settings),
                            icon = MaterialSymbols.Rounded.Settings,
                            onPreferenceClick = onClickSettings,
                        )
                    },
                    CardItem("support") {
                        TextPreferenceWidget(
                            title = stringResource(MR.strings.label_support_us),
                            icon = MaterialSymbols.RoundedFilled.VolunteerActivism,
                            onPreferenceClick = onClickSupport,
                        )
                    },
                    CardItem("about") {
                        TextPreferenceWidget(
                            title = stringResource(MR.strings.pref_category_about),
                            icon = MaterialSymbols.Rounded.Info,
                            onPreferenceClick = onClickAbout,
                        )
                    },
                    CardItem("help") {
                        TextPreferenceWidget(
                            title = stringResource(MR.strings.label_help),
                            icon = MaterialSymbols.AutoMirroredRounded.Help,
                            onPreferenceClick = { uriHandler.openUri(Constants.URL_HELP) },
                        )
                    },
                ),
            )
        }
    }
}
