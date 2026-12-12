package tachiyomi.presentation.core.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.theme.TextStyles

data class AppColorScheme(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val inversePrimary: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val surfaceTint: Color,
    val inverseSurface: Color,
    val inverseOnSurface: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val outline: Color,
    val outlineVariant: Color,
    val scrim: Color,
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val surfaceDim: Color,
    val surfaceBright: Color,
)

fun lightColorScheme(
    primary: Color = Color(0xFF0058CA),
    onPrimary: Color = Color.White,
    primaryContainer: Color = Color(0xFFD9E2FF),
    onPrimaryContainer: Color = Color(0xFF001945),
    inversePrimary: Color = Color(0xFFB0C6FF),
    secondary: Color = Color(0xFF0058CA),
    onSecondary: Color = Color.White,
    secondaryContainer: Color = Color(0xFFD9E2FF),
    onSecondaryContainer: Color = Color(0xFF001945),
    tertiary: Color = Color(0xFF006E1B),
    onTertiary: Color = Color.White,
    tertiaryContainer: Color = Color(0xFF95F990),
    onTertiaryContainer: Color = Color(0xFF002203),
    background: Color = Color(0xFFFEFBFF),
    onBackground: Color = Color(0xFF1B1B1F),
    surface: Color = background,
    onSurface: Color = onBackground,
    surfaceVariant: Color = Color(0xFFF3EDF7),
    onSurfaceVariant: Color = Color(0xFF44464F),
    surfaceTint: Color = primary,
    inverseSurface: Color = Color(0xFF303034),
    inverseOnSurface: Color = Color(0xFFF2F0F4),
    error: Color = Color(0xFFBA1A1A),
    onError: Color = Color.White,
    errorContainer: Color = Color(0xFFFFDAD6),
    onErrorContainer: Color = Color(0xFF410002),
    outline: Color = Color(0xFF757780),
    outlineVariant: Color = Color(0xFFC5C6D0),
    scrim: Color = Color.Black,
    surfaceContainerLowest: Color = Color(0xFFF5F1F8),
    surfaceContainerLow: Color = Color(0xFFF7F2FA),
    surfaceContainer: Color = surfaceVariant,
    surfaceContainerHigh: Color = Color(0xFFFCF7FF),
    surfaceContainerHighest: Color = Color(0xFFFCF7FF),
    surfaceDim: Color = Color(0xFFDED8E1),
    surfaceBright: Color = Color(0xFFFFFBFF),
) = AppColorScheme(
    primary, onPrimary, primaryContainer, onPrimaryContainer, inversePrimary,
    secondary, onSecondary, secondaryContainer, onSecondaryContainer,
    tertiary, onTertiary, tertiaryContainer, onTertiaryContainer,
    background, onBackground, surface, onSurface, surfaceVariant, onSurfaceVariant,
    surfaceTint, inverseSurface, inverseOnSurface, error, onError, errorContainer,
    onErrorContainer, outline, outlineVariant, scrim,
    surfaceContainerLowest, surfaceContainerLow, surfaceContainer, surfaceContainerHigh,
    surfaceContainerHighest, surfaceDim, surfaceBright,
)

fun darkColorScheme(
    primary: Color = Color(0xFFB0C6FF),
    onPrimary: Color = Color(0xFF002D6E),
    primaryContainer: Color = Color(0xFF00429B),
    onPrimaryContainer: Color = Color(0xFFD9E2FF),
    inversePrimary: Color = Color(0xFF0058CA),
    secondary: Color = Color(0xFFB0C6FF),
    onSecondary: Color = Color(0xFF002D6E),
    secondaryContainer: Color = Color(0xFF00429B),
    onSecondaryContainer: Color = Color(0xFFD9E2FF),
    tertiary: Color = Color(0xFF7ADC77),
    onTertiary: Color = Color(0xFF003909),
    tertiaryContainer: Color = Color(0xFF005312),
    onTertiaryContainer: Color = Color(0xFF95F990),
    background: Color = Color(0xFF1B1B1F),
    onBackground: Color = Color(0xFFE3E2E6),
    surface: Color = background,
    onSurface: Color = onBackground,
    surfaceVariant: Color = Color(0xFF211F26),
    onSurfaceVariant: Color = Color(0xFFC5C6D0),
    surfaceTint: Color = primary,
    inverseSurface: Color = Color(0xFFE3E2E6),
    inverseOnSurface: Color = Color(0xFF1B1B1F),
    error: Color = Color(0xFFFFB4AB),
    onError: Color = Color(0xFF690005),
    errorContainer: Color = Color(0xFF93000A),
    onErrorContainer: Color = Color(0xFFFFDAD6),
    outline: Color = Color(0xFF8F9099),
    outlineVariant: Color = Color(0xFF44464F),
    scrim: Color = Color.Black,
    surfaceContainerLowest: Color = Color(0xFF1A181D),
    surfaceContainerLow: Color = Color(0xFF1E1C22),
    surfaceContainer: Color = surfaceVariant,
    surfaceContainerHigh: Color = Color(0xFF292730),
    surfaceContainerHighest: Color = Color(0xFF302E38),
    surfaceDim: Color = Color(0xFF131316),
    surfaceBright: Color = Color(0xFF39393C),
) = AppColorScheme(
    primary, onPrimary, primaryContainer, onPrimaryContainer, inversePrimary,
    secondary, onSecondary, secondaryContainer, onSecondaryContainer,
    tertiary, onTertiary, tertiaryContainer, onTertiaryContainer,
    background, onBackground, surface, onSurface, surfaceVariant, onSurfaceVariant,
    surfaceTint, inverseSurface, inverseOnSurface, error, onError, errorContainer,
    onErrorContainer, outline, outlineVariant, scrim,
    surfaceContainerLowest, surfaceContainerLow, surfaceContainer, surfaceContainerHigh,
    surfaceContainerHighest, surfaceDim, surfaceBright,
)

data class AppShapes(
    val extraSmall: RoundedCornerShape = RoundedCornerShape(4.dp),
    val small: RoundedCornerShape = RoundedCornerShape(8.dp),
    val medium: RoundedCornerShape = RoundedCornerShape(12.dp),
    val large: RoundedCornerShape = RoundedCornerShape(16.dp),
    val extraLarge: RoundedCornerShape = RoundedCornerShape(28.dp),
)

data class AppTypography(
    val displayMedium: TextStyle = TextStyle(fontSize = 45.sp, lineHeight = 52.sp),
    val headlineLarge: TextStyle = TextStyle(fontSize = 32.sp, lineHeight = 40.sp),
    val headlineMedium: TextStyle = TextStyle(fontSize = 28.sp, lineHeight = 36.sp),
    val headlineSmall: TextStyle = TextStyle(fontSize = 24.sp, lineHeight = 32.sp),
    val titleLarge: TextStyle = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Medium),
    val titleMedium: TextStyle = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium),
    val titleSmall: TextStyle = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    val bodyLarge: TextStyle = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    val bodyMedium: TextStyle = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    val bodySmall: TextStyle = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    val labelLarge: TextStyle = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    val labelMedium: TextStyle = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    val labelSmall: TextStyle = TextStyle(fontSize = 11.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
)

fun TextStyles.toAppTypography(): AppTypography = AppTypography(
    displayMedium = title1,
    headlineLarge = headline1,
    headlineMedium = headline2,
    headlineSmall = headline2,
    titleLarge = title3,
    titleMedium = title4,
    titleSmall = subtitle,
    bodyLarge = body1,
    bodyMedium = body2,
    bodySmall = footnote2,
    labelLarge = button,
    labelMedium = footnote1,
    labelSmall = footnote2,
)

val LocalIsDynamicColor = staticCompositionLocalOf { false }
val LocalIsDarkTheme = staticCompositionLocalOf { false }

val LocalAppColorScheme = staticCompositionLocalOf { lightColorScheme() }
val LocalAppTypography = staticCompositionLocalOf { AppTypography() }
val LocalAppShapes = staticCompositionLocalOf { AppShapes() }
val LocalTextStyle = staticCompositionLocalOf { TextStyle.Default }

object MihonTheme {
    val colorScheme: AppColorScheme
        @Composable @ReadOnlyComposable
        get() = LocalAppColorScheme.current

    val typography: AppTypography
        @Composable @ReadOnlyComposable
        get() = LocalAppTypography.current

    val shapes: AppShapes
        @Composable @ReadOnlyComposable
        get() = LocalAppShapes.current
}

@Composable
fun MihonTheme(
    colorScheme: AppColorScheme = LocalAppColorScheme.current,
    typography: AppTypography = LocalAppTypography.current,
    shapes: AppShapes = LocalAppShapes.current,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalAppColorScheme provides colorScheme,
        LocalAppTypography provides typography,
        LocalAppShapes provides shapes,
        content = content,
    )
}

@Composable
fun ProvideTextStyle(value: TextStyle, content: @Composable () -> Unit) {
    val merged = LocalTextStyle.current.merge(value)
    CompositionLocalProvider(LocalTextStyle provides merged, content = content)
}

interface SelectableDates {
    fun isSelectableDate(utcTimeMillis: Long): Boolean = true
    fun isSelectableYear(year: Int): Boolean = true
}
