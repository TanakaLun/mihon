package tachiyomi.presentation.core.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.components.miuix.Button
import tachiyomi.presentation.core.theme.MihonTheme
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Text

@Composable
fun LazyColumnWithAction(
    contentPadding: PaddingValues,
    actionLabel: String,
    onClickAction: () -> Unit,
    modifier: Modifier = Modifier,
    actionEnabled: Boolean = true,
    content: LazyListScope.() -> Unit,
) {
    val scrollBehavior = LocalTopAppBarScrollBehavior.current
    Column(
        modifier = modifier
            .padding(contentPadding)
            .fillMaxSize(),
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f).then(
                if (scrollBehavior != null) {
                    Modifier.pageScrollModifiers(showTopAppBar = true, scrollBehavior = scrollBehavior)
                } else {
                    Modifier
                },
            ),
            content = content,
            overscrollEffect = null,
        )

        HorizontalDivider()

        Button(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth(),
            enabled = actionEnabled,
            onClick = onClickAction,
        ) {
            Text(
                text = actionLabel,
                color = MihonTheme.colorScheme.onPrimary,
            )
        }
    }
}
