package tachiyomi.presentation.core.components.material

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.components.LocalTopAppBarScrollBehavior
import tachiyomi.presentation.core.theme.LocalContentBackdrop
import tachiyomi.presentation.core.theme.LocalNavigationBarPadding
import tachiyomi.presentation.core.theme.LocalPageBackdrop
import tachiyomi.presentation.core.theme.rememberLayeredBackdrop
import tachiyomi.presentation.core.theme.rememberSurfaceBackdrop
import top.yukonga.miuix.kmp.basic.FabPosition
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold

@Composable
fun Scaffold(
    modifier: Modifier = Modifier,
    topBarScrollBehavior: ScrollBehavior = MiuixScrollBehavior(),
    topBar: (@Composable (ScrollBehavior) -> Unit)? = null,
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    containerColor: Color = MiuixTheme.colorScheme.surface,
    contentWindowInsets: WindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout),
    content: @Composable (PaddingValues) -> Unit,
) {
    var fabHeight by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current

    val navigationBarPadding = LocalNavigationBarPadding.current
    val contentBackdrop = rememberSurfaceBackdrop()
    val inheritedPageBackdrop = LocalPageBackdrop.current
    val pageBackdrop = if (inheritedPageBackdrop == null) rememberSurfaceBackdrop() else null
    val topBarBackdrop = if (pageBackdrop != null && topBar != null) rememberLayerBackdrop() else null
    val bottomBarBackdrop = if (pageBackdrop != null) rememberLayerBackdrop() else null
    val pageWithTopBar = rememberLayeredBackdrop(pageBackdrop, topBarBackdrop)
    val completePageBackdrop = rememberLayeredBackdrop(pageWithTopBar, bottomBarBackdrop)
    CompositionLocalProvider(
        LocalContentBackdrop provides contentBackdrop,
        LocalPageBackdrop provides (inheritedPageBackdrop ?: completePageBackdrop),
    ) {
        MiuixScaffold(
            modifier = modifier,
            topBar = {
                Box(if (topBarBackdrop != null) Modifier.layerBackdrop(topBarBackdrop) else Modifier) {
                    topBar?.invoke(topBarScrollBehavior)
                }
            },
            bottomBar = {
                Box(if (bottomBarBackdrop != null) Modifier.layerBackdrop(bottomBarBackdrop) else Modifier) {
                    bottomBar()
                }
            },
            snackbarHost = snackbarHost,
            floatingActionButton = {
                Box(Modifier.padding(bottom = navigationBarPadding)) {
                    Box(Modifier.onSizeChanged { fabHeight = it.height }) { floatingActionButton() }
                }
            },
            floatingActionButtonPosition = floatingActionButtonPosition,
            containerColor = containerColor,
            contentWindowInsets = contentWindowInsets,
        ) { contentPadding ->
            val paddingValues = remember(contentPadding, navigationBarPadding) {
                FabAwarePaddingValues(contentPadding) {
                    if (fabHeight == 0) {
                        navigationBarPadding
                    } else {
                        navigationBarPadding + with(density) { fabHeight.toDp() } + FabSpacing
                    }
                }
            }
            CompositionLocalProvider(
                LocalNavigationBarPadding provides 0.dp,
                LocalTopAppBarScrollBehavior provides topBarScrollBehavior.takeIf { topBar != null },
            ) {
                Box(
                    Modifier
                        .then(if (contentBackdrop != null) Modifier.layerBackdrop(contentBackdrop) else Modifier)
                        .then(
                            if (inheritedPageBackdrop == null &&
                                pageBackdrop != null
                            ) {
                                Modifier.layerBackdrop(pageBackdrop)
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    content(paddingValues)
                }
            }
        }
    }
}

private class FabAwarePaddingValues(
    private val base: PaddingValues,
    private val extraBottom: () -> Dp,
) : PaddingValues {
    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp =
        base.calculateLeftPadding(layoutDirection)

    override fun calculateTopPadding(): Dp = base.calculateTopPadding()

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp =
        base.calculateRightPadding(layoutDirection)

    override fun calculateBottomPadding(): Dp = base.calculateBottomPadding() + extraBottom()
}

private val FabSpacing = 16.dp
