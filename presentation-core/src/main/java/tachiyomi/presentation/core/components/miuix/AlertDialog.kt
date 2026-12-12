package tachiyomi.presentation.core.components.miuix

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.theme.LocalPageBackdrop
import tachiyomi.presentation.core.theme.LocalThemeSurfaceStyle
import tachiyomi.presentation.core.theme.ThemeSurfaceStyle
import tachiyomi.presentation.core.theme.popupBlurMaterial
import tachiyomi.presentation.core.theme.rememberLayeredBackdrop
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.glassDialogSurface
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun AlertDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    actions: List<DialogAction> = emptyList(),
    dismissible: Boolean = true,
    fullWidthContent: Boolean = false,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    var visible by remember { mutableStateOf(true) }
    val horizontalMargin = DialogDefaults.insideMargin.width

    val dialogContent: @Composable () -> Unit = {
        if (content == null && !fullWidthContent) {
            DialogActions(actions)
        } else {
            Column(Modifier.fillMaxWidth()) {
                if (fullWidthContent) {
                    title?.let {
                        Text(
                            text = it,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = horizontalMargin),
                            style = MiuixTheme.textStyles.title4.copy(fontWeight = FontWeight.Medium),
                            color = DialogDefaults.titleColor(),
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                    summary?.let {
                        Text(
                            text = it,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = horizontalMargin),
                            style = MiuixTheme.textStyles.body1,
                            color = DialogDefaults.summaryColor(),
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                }
                content?.invoke(this)
                if (actions.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    DialogActions(
                        actions,
                        modifier = Modifier.padding(horizontal = if (fullWidthContent) horizontalMargin else 0.dp),
                    )
                }
            }
        }
    }
    val insideMargin = if (fullWidthContent) {
        DpSize(
            0.dp,
            DialogDefaults.insideMargin.height,
        )
    } else {
        DialogDefaults.insideMargin
    }
    val surfaceStyle = LocalThemeSurfaceStyle.current
    val backdrop = LocalPageBackdrop.current
    val panelBackdrop = if (backdrop != null) rememberLayerBackdrop() else null
    val descendantBackdrop = rememberLayeredBackdrop(backdrop, panelBackdrop)
    val panelModifier = modifier.then(if (panelBackdrop != null) Modifier.layerBackdrop(panelBackdrop) else Modifier)
    if (surfaceStyle == ThemeSurfaceStyle.GLASS) {
        GlassDialog(
            show = visible,
            backdrop = backdrop,
            modifier = panelModifier,
            title = title.takeUnless { fullWidthContent },
            summary = summary.takeUnless { fullWidthContent },
            insideMargin = insideMargin,
            onDismissRequest = { if (dismissible) visible = false },
            onDismissFinished = onDismissRequest,
            content = {
                CompositionLocalProvider(LocalPageBackdrop provides descendantBackdrop, content = dialogContent)
            },
        )
    } else {
        OverlayDialog(
            show = visible,
            modifier = panelModifier,
            title = title.takeUnless { fullWidthContent },
            summary = summary.takeUnless { fullWidthContent },
            insideMargin = insideMargin,
            onDismissRequest = if (dismissible) {
                { visible = false }
            } else {
                null
            },
            onDismissFinished = onDismissRequest,
            surface = if (surfaceStyle == ThemeSurfaceStyle.BLUR && backdrop != null) {
                glassDialogSurface(backdrop, material = popupBlurMaterial(), stroke = null)
            } else {
                null
            },
            content = {
                CompositionLocalProvider(LocalPageBackdrop provides descendantBackdrop, content = dialogContent)
            },
        )
    }
}
