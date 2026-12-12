package tachiyomi.presentation.core.components.miuix

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.components.miuix.ListItemColors

/**
 * Miuix row with the Material 3 list item slots (including its older `content` slot).
 */
@Composable
fun ListItem(
    modifier: Modifier = Modifier,
    overlineContent: (@Composable () -> Unit)? = null,
    supportingContent: (@Composable () -> Unit)? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    colors: ListItemColors? = null,
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    headlineContent: (@Composable () -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) {
    val headline = headlineContent ?: content
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leadingContent?.let {
            Column(modifier = Modifier.padding(end = 16.dp)) { it() }
        }
        Column(modifier = Modifier.weight(1f)) {
            overlineContent?.invoke()
            headline?.invoke()
            supportingContent?.invoke()
        }
        trailingContent?.let {
            Column(modifier = Modifier.padding(start = 16.dp)) { it() }
        }
    }
}
