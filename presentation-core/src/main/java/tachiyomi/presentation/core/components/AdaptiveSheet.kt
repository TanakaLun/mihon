package tachiyomi.presentation.core.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import tachiyomi.presentation.core.theme.LocalIsDarkTheme
import tachiyomi.presentation.core.theme.LocalIsDynamicColor
import tachiyomi.presentation.core.theme.LocalPageBackdrop
import tachiyomi.presentation.core.theme.LocalThemeSurfaceStyle
import tachiyomi.presentation.core.theme.ThemeSurfaceStyle
import tachiyomi.presentation.core.theme.popupBlurMaterial
import tachiyomi.presentation.core.theme.rememberLayeredBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.glassBottomSheetSurface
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

    val backdrop = LocalPageBackdrop.current
    val panelBackdrop = if (backdrop != null) rememberLayerBackdrop() else null
    val descendantBackdrop = rememberLayeredBackdrop(backdrop, panelBackdrop)
    val panelModifier = modifier.then(if (panelBackdrop != null) Modifier.layerBackdrop(panelBackdrop) else Modifier)
    val surfaceStyle = LocalThemeSurfaceStyle.current
    if (surfaceStyle == ThemeSurfaceStyle.GLASS) {
        GlassBottomSheet(
            show = visible,
            backdrop = backdrop,
            modifier = panelModifier,
            title = title,
            startAction = startAction,
            endAction = endAction,
            onDismissRequest = { if (enableImplicitDismiss) visible = false },
            onDismissFinished = onDismissRequest,
            allowDismiss = enableImplicitDismiss,
        ) {
            CompositionLocalProvider(LocalPageBackdrop provides descendantBackdrop) { content() }
        }
        return
    }

    OverlayBottomSheet(
        show = visible,
        modifier = panelModifier,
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
        surface = if (surfaceStyle == ThemeSurfaceStyle.BLUR && backdrop != null) {
            glassBottomSheetSurface(backdrop, material = popupBlurMaterial(), stroke = null)
        } else {
            null
        },
        content = {
            CompositionLocalProvider(LocalPageBackdrop provides descendantBackdrop) { content() }
        },
    )
}
