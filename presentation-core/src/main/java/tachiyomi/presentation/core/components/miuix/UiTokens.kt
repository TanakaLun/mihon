package tachiyomi.presentation.core.components.miuix

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Immutable
data class ButtonColors(
    val containerColor: Color,
    val contentColor: Color,
    val disabledContainerColor: Color,
    val disabledContentColor: Color,
)

@Immutable
class ButtonElevation

@Immutable
data class IconButtonColors(
    val containerColor: Color,
    val contentColor: Color,
    val disabledContainerColor: Color,
    val disabledContentColor: Color,
)

@Immutable
data class CardColors(val containerColor: Color, val contentColor: Color)

@Immutable
class CardElevation(val draggedElevation: Dp = 0.dp, val elevation: Dp = 0.dp)

@Immutable
class SliderColors

@Immutable
class SwitchColors

@Immutable
class CheckboxColors

@Immutable
class RadioButtonColors

@Immutable
class SelectableChipColors

@Immutable
class ListItemColors(val containerColor: Color)

@Immutable
class TextFieldColors

object ButtonDefaults {
    val ContentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp)
    val TextButtonContentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    val MinWidth = 64.dp
    val MinHeight = 40.dp
    val textShape = RoundedCornerShape(16.dp)

    @androidx.compose.runtime.Composable
    fun buttonColors(
        containerColor: Color = MiuixTheme.colorScheme.primary,
        contentColor: Color = MiuixTheme.colorScheme.onPrimary,
        disabledContainerColor: Color = MiuixTheme.colorScheme.disabledPrimaryButton,
        disabledContentColor: Color = MiuixTheme.colorScheme.disabledOnPrimaryButton,
    ) = ButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor)

    @androidx.compose.runtime.Composable
    fun textButtonColors(
        containerColor: Color = Color.Transparent,
        contentColor: Color = MiuixTheme.colorScheme.primary,
        disabledContainerColor: Color = Color.Transparent,
        disabledContentColor: Color = MiuixTheme.colorScheme.disabledOnSurface,
    ) = ButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor)

    @androidx.compose.runtime.Composable
    fun outlinedButtonColors(
        containerColor: Color = Color.Transparent,
        contentColor: Color = MiuixTheme.colorScheme.primary,
        disabledContainerColor: Color = Color.Transparent,
        disabledContentColor: Color = MiuixTheme.colorScheme.disabledOnSurface,
    ) = ButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor)

    @androidx.compose.runtime.Composable
    fun filledTonalButtonColors(
        containerColor: Color = MiuixTheme.colorScheme.secondaryContainer,
        contentColor: Color = MiuixTheme.colorScheme.onSecondaryContainer,
        disabledContainerColor: Color = MiuixTheme.colorScheme.disabledSecondary,
        disabledContentColor: Color = MiuixTheme.colorScheme.disabledOnSecondary,
    ) = ButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor)

    @androidx.compose.runtime.Composable
    fun filledIconButtonColors(
        containerColor: Color = MiuixTheme.colorScheme.primary,
        contentColor: Color = MiuixTheme.colorScheme.onPrimary,
    ) = IconButtonColors(containerColor, contentColor, containerColor, contentColor)

    @androidx.compose.runtime.Composable
    fun buttonColorsPrimary() = buttonColors()

    fun buttonElevation(): ButtonElevation = ButtonElevation()

    fun elevatedButtonElevation(): ButtonElevation = ButtonElevation()

    @androidx.compose.runtime.Composable
    fun elevatedButtonColors() = buttonColors()
}

object IconButtonDefaults {
    @androidx.compose.runtime.Composable
    fun filledIconButtonColors(
        containerColor: Color = MiuixTheme.colorScheme.primary,
        contentColor: Color = MiuixTheme.colorScheme.onPrimary,
        disabledContainerColor: Color = MiuixTheme.colorScheme.disabledPrimaryButton,
        disabledContentColor: Color = MiuixTheme.colorScheme.disabledOnPrimaryButton,
    ) = IconButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor)

    @androidx.compose.runtime.Composable
    fun iconButtonColors(
        containerColor: Color = Color.Transparent,
        contentColor: Color = MiuixTheme.colorScheme.onSurface,
        disabledContainerColor: Color = Color.Transparent,
        disabledContentColor: Color = MiuixTheme.colorScheme.disabledOnSurface,
    ) = IconButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor)
}

object FilterChipDefaults {
    val IconSize = 18.dp
    val Height = 32.dp

    @androidx.compose.runtime.Composable
    fun filterChipColors() = SelectableChipColors()
}

object ListItemDefaults {
    fun colors(containerColor: Color = Color.Transparent) = ListItemColors(containerColor)

    fun elevation(): CardElevation = CardElevation()
}

object CardDefaults {
    @androidx.compose.runtime.Composable
    fun cardColors(
        containerColor: Color = MiuixTheme.colorScheme.surfaceContainer,
        contentColor: Color = MiuixTheme.colorScheme.onSurfaceContainer,
    ) = CardColors(containerColor, contentColor)

    @androidx.compose.runtime.Composable
    fun elevatedCardColors() = cardColors(
        MiuixTheme.colorScheme.surfaceContainerHigh,
        MiuixTheme.colorScheme.onSurfaceContainerHigh,
    )

    fun cardElevation(): CardElevation = CardElevation()

    @androidx.compose.runtime.Composable
    fun outlinedCardColors(
        containerColor: Color = Color.Transparent,
        contentColor: Color = MiuixTheme.colorScheme.onSurface,
    ) = CardColors(containerColor, contentColor)

    fun outlinedCardElevation(): CardElevation = CardElevation()

    @androidx.compose.runtime.Composable
    fun elevatedCardElevation(): CardElevation = CardElevation()
}

object SliderDefaults {
    fun colors(): SliderColors = SliderColors()
}

@Immutable
data class TopAppBarColors(val containerColor: Color)

object TopAppBarDefaults {
    @androidx.compose.runtime.Composable
    fun topAppBarColors(
        containerColor: Color = MiuixTheme.colorScheme.surface,
    ) = TopAppBarColors(containerColor)

    val windowInsets: androidx.compose.foundation.layout.WindowInsets =
        androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0)
}

class TopAppBarScrollBehavior
