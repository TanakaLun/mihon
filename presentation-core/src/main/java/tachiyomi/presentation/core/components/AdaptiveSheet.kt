package tachiyomi.presentation.core.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import tachiyomi.presentation.core.theme.LocalIsDarkTheme
import tachiyomi.presentation.core.theme.LocalIsDynamicColor
import top.yukonga.miuix.kmp.layout.BottomSheetDefaults
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Bottom sheet following the Miuix defaults: standard drag handle, 24dp inside margin and
 * 640dp maximum width. Visibility is kept locally so Miuix can play its exit animation before
 * the caller removes this composable.
 */
@Composable
fun AdaptiveSheet(
    enableImplicitDismiss: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableStateOf(true) }

    OverlayBottomSheet(
        show = visible,
        modifier = modifier,
        title = title,
        startAction = startAction,
        endAction = endAction,
        onDismissRequest = if (enableImplicitDismiss) {
            { visible = false }
        } else {
            null
        },
        onDismissFinished = onDismissRequest,
        allowDismiss = enableImplicitDismiss,
        backgroundColor = if (LocalIsDynamicColor.current) {
            if (LocalIsDarkTheme.current) MiuixTheme.colorScheme.surfaceVariant else MiuixTheme.colorScheme.surface
        } else {
            BottomSheetDefaults.backgroundColor()
        },
        dimColor = MiuixTheme.colorScheme.windowDimming.copy(alpha = 0.2f),
        content = content,
    )
}
