// Adapted from https://github.com/compose-miuix-ui/miuix
// Copyright 2025-2026, compose-miuix-ui contributors, Apache-2.0

package tachiyomi.presentation.core.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.material.GlassColorBlendMode
import top.yukonga.miuix.kmp.material.GlassColorLayer
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.theme.MiuixTheme

val LocalThemeSurfaceStyle = staticCompositionLocalOf { ThemeSurfaceStyle.NONE }

/** The root page, including its bars, but excluding the root popup host. */
val LocalPageBackdrop = staticCompositionLocalOf<Backdrop?> { null }

/** The current scaffold's body, excluding the bars which sample it. */
val LocalContentBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

val LocalNavigationBarPadding = staticCompositionLocalOf { 0.dp }

/** Limits glass buttons to bar actions rather than every icon button on the page. */
val LocalGlassBar = staticCompositionLocalOf { false }

@Composable
fun rememberSurfaceBackdrop(): LayerBackdrop? {
    if (LocalThemeSurfaceStyle.current == ThemeSurfaceStyle.NONE || !isRuntimeShaderSupported()) return null
    return rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)
}

@Composable
fun SurfaceBar(
    backdrop: LayerBackdrop? = LocalContentBackdrop.current,
    glassBackground: Boolean = false,
    backgroundAlpha: () -> Float = { 1f },
    content: @Composable () -> Unit,
) {
    Box {
        if (LocalThemeSurfaceStyle.current == ThemeSurfaceStyle.BLUR && backdrop != null) {
            Box(
                Modifier.matchParentSize().graphicsLayer { alpha = backgroundAlpha() }.textureBlur(
                    backdrop = backdrop,
                    shape = RectangleShape,
                    blurRadius = 25f,
                    colors = BlurDefaults.blurColors(
                        blendColors = listOf(
                            BlendColorEntry(color = MiuixTheme.colorScheme.surface.copy(alpha = 0.8f)),
                        ),
                    ),
                ),
            )
        }
        if (glassBackground && LocalThemeSurfaceStyle.current == ThemeSurfaceStyle.GLASS && backdrop != null) {
            Box(
                Modifier.matchParentSize().glassPanel(
                    backdrop = backdrop,
                    shape = GlassShape(0.dp),
                    material = GlassTopAppBarDefaults.buttonMaterial(),
                    shadow = null,
                    shading = false,
                ),
            )
        }
        CompositionLocalProvider(
            LocalGlassBar provides (
                LocalGlassBar.current ||
                    (glassBackground && LocalThemeSurfaceStyle.current == ThemeSurfaceStyle.GLASS)
                ),
            content = content,
        )
    }
}

@Composable
fun surfaceBarColor(): Color = if (
    LocalThemeSurfaceStyle.current != ThemeSurfaceStyle.NONE && LocalContentBackdrop.current != null
) {
    Color.Transparent
} else {
    MiuixTheme.colorScheme.surface
}

/** Uses the popup surface helpers to retain scrim and animation coordinate correction. */
@Composable
fun popupBlurMaterial(): GlassMaterial = GlassMaterial(
    blurRadius = 25.dp,
    first = GlassColorLayer(MiuixTheme.colorScheme.surface.copy(alpha = 0.8f), GlassColorBlendMode.SrcOver),
)

/** Descendant popups sample the scene and this panel, while this panel samples only the scene. */
@Composable
fun rememberLayeredBackdrop(scene: Backdrop?, panel: LayerBackdrop?): Backdrop? = remember(scene, panel) {
    if (scene == null || panel == null) return@remember scene
    object : Backdrop {
        override val isCoordinatesDependent = true
        override val offsetResidualX: Float get() = scene.offsetResidualX
        override val offsetResidualY: Float get() = scene.offsetResidualY

        override fun DrawScope.drawBackdrop(
            density: Density,
            coordinates: LayoutCoordinates?,
            layerBlock: (GraphicsLayerScope.() -> Unit)?,
            downscaleFactor: Float,
        ) {
            with(scene) { drawBackdrop(density, coordinates, layerBlock, downscaleFactor) }
            with(panel) { drawBackdrop(density, coordinates, layerBlock, downscaleFactor) }
        }
    }
}
