// Adapted from https://github.com/compose-miuix-ui/miuix
// Copyright 2025-2026, compose-miuix-ui contributors, Apache-2.0

package tachiyomi.presentation.core.components.miuix

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import tachiyomi.presentation.core.theme.LocalPageBackdrop
import tachiyomi.presentation.core.theme.LocalThemeSurfaceStyle
import tachiyomi.presentation.core.theme.ThemeSurfaceStyle
import tachiyomi.presentation.core.theme.popupBlurMaterial
import tachiyomi.presentation.core.theme.rememberLayeredBackdrop
import top.yukonga.miuix.kmp.basic.ListPopupColumn
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.glass.GlassPopup
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupSizing
import top.yukonga.miuix.kmp.overlay.OverlayListPopup
import top.yukonga.miuix.kmp.utils.MiuixPopupUtils.Companion.PopupLayout

@Composable
fun ListPopup(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val surfaceStyle = LocalThemeSurfaceStyle.current
    if (surfaceStyle == ThemeSurfaceStyle.NONE) {
        OverlayListPopup(
            show = expanded,
            alignment = top.yukonga.miuix.kmp.basic.PopupPositionProvider.Align.End,
            onDismissRequest = onDismissRequest,
            popupModifier = modifier,
        ) {
            ListPopupColumn {
                Column(content = content)
            }
        }
        return
    }

    var anchorBounds by remember { mutableStateOf(Rect.Zero) }
    Spacer(
        Modifier.onGloballyPositioned { coordinates ->
            coordinates.parentLayoutCoordinates?.let { parent ->
                anchorBounds = Rect(
                    parent.positionInWindow(),
                    Size(
                        parent.size.width.toFloat(),
                        parent.size.height.toFloat(),
                    ),
                )
            }
        },
    )
    val visibility = remember { MutableTransitionState(false) }
    val transition = rememberTransition(visibility, label = "menuHost")
    // Keep the root popup host until the native panel's geometry finishes its exit spring.
    val progress by transition.animateFloat(
        transitionSpec = { GlassMotion.popupMorph() },
        label = "menuHostProgress",
    ) { if (it) 1f else 0f }
    if (!expanded && progress <= 0.001f && visibility.isIdle) return
    if (anchorBounds == Rect.Zero) return

    val backdrop = LocalPageBackdrop.current
    val panelBackdrop = rememberLayerBackdrop()
    val descendantBackdrop = rememberLayeredBackdrop(backdrop, panelBackdrop)
    val visuals = if (surfaceStyle == ThemeSurfaceStyle.BLUR) {
        GlassPopupDefaults.visuals(material = popupBlurMaterial(), stroke = null)
    } else {
        GlassPopupDefaults.visuals()
    }
    PopupLayout(
        visible = remember { mutableStateOf(true) },
        enableWindowDim = false,
        enableBackHandler = false,
        enterTransition = EnterTransition.None,
        exitTransition = ExitTransition.None,
    ) {
        LaunchedEffect(expanded) { visibility.targetState = expanded }
        Box(Modifier.fillMaxSize()) {
            GlassPopup(
                show = visibility.targetState,
                onDismissRequest = onDismissRequest,
                anchorBounds = anchorBounds,
                backdrop = backdrop,
                modifier = modifier.layerBackdrop(panelBackdrop),
                sizing = GlassPopupSizing(),
                horizontalAlignment = Alignment.End,
                visuals = visuals,
            ) {
                CompositionLocalProvider(LocalPageBackdrop provides descendantBackdrop) {
                    content()
                }
            }
        }
    }
}
