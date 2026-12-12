package eu.kanade.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import mihon.app.di.appGraph
import tachiyomi.presentation.core.theme.LocalIsDarkTheme
import tachiyomi.presentation.core.theme.LocalIsDynamicColor
import tachiyomi.presentation.core.theme.LocalThemeSurfaceStyle
import tachiyomi.presentation.core.theme.MihonTheme
import tachiyomi.presentation.core.theme.toAppTypography
import tachiyomi.presentation.core.util.collectAsState
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeColorSpec
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle

/** Key colors offered by the Miuix example theme settings. Index 0 means the system seed. */
val KeyColors: List<Color> = listOf(
    Color(0xFF3482FF),
    Color(0xFF36D167),
    Color(0xFF7C4DFF),
    Color(0xFFFFB21D),
    Color(0xFFFF5722),
    Color(0xFFE91E63),
    Color(0xFF00BCD4),
)

@Composable
fun TachiyomiTheme(
    colorMode: Int? = null,
    seedIndex: Int? = null,
    paletteStyle: Int? = null,
    colorSpec: Int? = null,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val uiPreferences = remember { context.appGraph.uiPreferences }
    val storedColorMode by uiPreferences.themeColorMode.collectAsState()
    val storedSeedIndex by uiPreferences.themeSeedIndex.collectAsState()
    val storedPaletteStyle by uiPreferences.themePaletteStyle.collectAsState()
    val storedColorSpec by uiPreferences.themeColorSpec.collectAsState()
    val storedAmoled by uiPreferences.themeDarkAmoled.collectAsState()
    val surfaceStyle by uiPreferences.themeSurfaceStyle.collectAsState()
    CompositionLocalProvider(LocalThemeSurfaceStyle provides surfaceStyle) {
        BaseTachiyomiTheme(
            colorMode = colorMode ?: storedColorMode,
            seedIndex = seedIndex ?: storedSeedIndex,
            paletteStyle = paletteStyle ?: storedPaletteStyle,
            colorSpec = colorSpec ?: storedColorSpec,
            amoled = storedAmoled,
            content = content,
        )
    }
}

@Composable
fun TachiyomiPreviewTheme(
    colorMode: Int = 1,
    content: @Composable () -> Unit,
) = BaseTachiyomiTheme(colorMode, 0, 0, 0, amoled = false, content = content)

@Composable
private fun BaseTachiyomiTheme(
    colorMode: Int,
    seedIndex: Int,
    paletteStyle: Int,
    colorSpec: Int,
    amoled: Boolean,
    content: @Composable () -> Unit,
) {
    val isDark = when (colorMode) {
        1, 4 -> false
        2, 5 -> true
        else -> isSystemInDarkTheme()
    }
    val keyColor = KeyColors.getOrNull(seedIndex - 1)
    val spec = ThemeColorSpec.entries.getOrNull(colorSpec) ?: ThemeColorSpec.Spec2021
    val style = ThemePaletteStyle.entries.getOrNull(paletteStyle) ?: ThemePaletteStyle.TonalSpot
    val controller = remember(colorMode, keyColor, spec, style, isDark) {
        when (colorMode) {
            1 -> ThemeController(ColorSchemeMode.Light)
            2 -> ThemeController(ColorSchemeMode.Dark)
            3 -> ThemeController(
                colorSchemeMode = ColorSchemeMode.MonetSystem,
                keyColor = keyColor,
                colorSpec = spec,
                paletteStyle = style,
                isDark = isDark,
            )
            4 -> ThemeController(
                colorSchemeMode = ColorSchemeMode.MonetLight,
                keyColor = keyColor,
                colorSpec = spec,
                paletteStyle = style,
            )
            5 -> ThemeController(
                colorSchemeMode = ColorSchemeMode.MonetDark,
                keyColor = keyColor,
                colorSpec = spec,
                paletteStyle = style,
            )
            else -> ThemeController(ColorSchemeMode.System, isDark = isDark)
        }
    }
    val rawColors = controller.currentColors()
    val colors = if (amoled && isDark) {
        rawColors.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceContainer = Color.Black,
            surfaceContainerHigh = Color.Black,
            surfaceContainerHighest = Color.Black,
        )
    } else {
        rawColors
    }
    MiuixTheme(colors = colors) {
        CompositionLocalProvider(
            LocalContentColor provides colors.onBackground,
            LocalIsDarkTheme provides isDark,
            LocalIsDynamicColor provides (colorMode in 3..5),
        ) {
            MihonTheme(
                colorScheme = colors.toAppColorScheme(),
                typography = MiuixTheme.textStyles.toAppTypography(),
                content = content,
            )
        }
    }
}
