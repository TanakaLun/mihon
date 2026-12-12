// Adapted from https://github.com/compose-miuix-ui/miuix
// Copyright compose-miuix-ui contributors, Apache-2.0

package tachiyomi.presentation.core.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.theme.LocalIsDarkTheme
import tachiyomi.presentation.core.theme.LocalIsDynamicColor
import tachiyomi.presentation.core.theme.LocalThemeSurfaceStyle
import tachiyomi.presentation.core.theme.ThemeSurfaceStyle
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun SheetCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (LocalThemeSurfaceStyle.current == ThemeSurfaceStyle.GLASS) {
        GlassCard(modifier = modifier.fillMaxWidth().padding(bottom = 12.dp)) {
            CompositionLocalProvider(LocalSettingsInCard provides true) {
                content()
            }
        }
        return
    }
    val colors = if (LocalIsDarkTheme.current && !LocalIsDynamicColor.current) {
        CardDefaults.defaultColors(color = MiuixTheme.colorScheme.secondaryContainer)
    } else {
        CardDefaults.defaultColors()
    }
    Card(
        modifier = modifier.fillMaxWidth().padding(bottom = 12.dp),
        colors = colors,
    ) {
        CompositionLocalProvider(LocalSettingsInCard provides true) {
            content()
        }
    }
}
