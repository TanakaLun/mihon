package tachiyomi.presentation.core.components.material

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.PullToRefresh as MiuixPullToRefresh

@Composable
fun PullRefresh(
    refreshing: Boolean,
    enabled: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    indicatorPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable () -> Unit,
) {
    MiuixPullToRefresh(
        isRefreshing = refreshing,
        onRefresh = { if (enabled) onRefresh() },
        modifier = modifier,
        contentPadding = indicatorPadding,
        refreshTexts = listOf(
            stringResource(MR.strings.pull_to_refresh),
            stringResource(MR.strings.release_to_refresh),
            stringResource(MR.strings.refreshing),
            stringResource(MR.strings.refresh_complete),
        ),
        content = content,
    )
}
