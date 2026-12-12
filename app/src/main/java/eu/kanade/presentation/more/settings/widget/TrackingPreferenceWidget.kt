package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.more.settings.LocalPreferenceHighlighted
import eu.kanade.presentation.track.components.TrackLogoIcon
import eu.kanade.tachiyomi.data.track.EnhancedTracker
import eu.kanade.tachiyomi.data.track.Tracker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Check
import mihon.icons.materialsymbols.rounded.Refresh
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.preference.ArrowPreference

@Composable
fun TrackingPreferenceWidget(
    modifier: Modifier = Modifier,
    tracker: Tracker,
    isLoggedIn: Boolean,
    isRefreshing: Boolean,
    onClick: (() -> Unit)? = null,
) {
    val highlighted = LocalPreferenceHighlighted.current
    val scope = rememberCoroutineScope { Dispatchers.IO }
    val displayName = tracker.getDisplayUsername()
    ArrowPreference(
        modifier = modifier.highlightBackground(highlighted),
        title = tracker.name,
        summary = displayName.takeIf { isLoggedIn && it.isNotBlank() },
        startAction = { TrackLogoIcon(tracker) },
        onClick = onClick,
        endActions = {
            if (isLoggedIn) {
                if (tracker !is EnhancedTracker) {
                    IconButton(
                        enabled = !isRefreshing,
                        onClick = {
                            scope.launch { tracker.refreshUser() }
                        },
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                size = 24.dp,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = MaterialSymbols.Rounded.Refresh,
                                modifier = Modifier.size(24.dp),
                                contentDescription = stringResource(MR.strings.refresh_tracker_profile),
                            )
                        }
                    }
                }
                Icon(
                    imageVector = MaterialSymbols.Rounded.Check,
                    modifier = Modifier.size(24.dp).align(Alignment.CenterVertically),
                    tint = Color(0xFF4CAF50),
                    contentDescription = stringResource(MR.strings.login_success),
                )
            }
        },
    )
}
