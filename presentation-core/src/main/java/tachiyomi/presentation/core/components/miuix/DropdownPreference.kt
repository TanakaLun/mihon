package tachiyomi.presentation.core.components.miuix

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import tachiyomi.presentation.core.theme.LocalPageBackdrop
import tachiyomi.presentation.core.theme.LocalThemeSurfaceStyle
import tachiyomi.presentation.core.theme.ThemeSurfaceStyle
import tachiyomi.presentation.core.theme.popupBlurMaterial
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference

@Composable
fun DropdownPreference(
    items: List<String>,
    selectedIndex: Int,
    title: String,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    enabled: Boolean = true,
    showValue: Boolean = true,
) {
    val surfaceStyle = LocalThemeSurfaceStyle.current
    if (surfaceStyle == ThemeSurfaceStyle.NONE) {
        OverlayDropdownPreference(
            items = items,
            selectedIndex = selectedIndex,
            title = title,
            modifier = modifier,
            summary = summary,
            startAction = startAction,
            insideMargin = insideMargin,
            enabled = enabled,
            showValue = showValue,
            onSelectedIndexChange = onSelectedIndexChange,
        )
    } else {
        GlassDropdownPreference(
            items = items,
            selectedIndex = selectedIndex,
            title = title,
            backdrop = LocalPageBackdrop.current,
            modifier = modifier,
            summary = summary,
            startAction = startAction,
            insideMargin = insideMargin,
            enabled = enabled,
            showValue = showValue,
            visuals = if (surfaceStyle == ThemeSurfaceStyle.BLUR) {
                GlassPopupDefaults.visuals(material = popupBlurMaterial(), stroke = null)
            } else {
                GlassPopupDefaults.visuals()
            },
            onSelectedIndexChange = onSelectedIndexChange,
        )
    }
}
