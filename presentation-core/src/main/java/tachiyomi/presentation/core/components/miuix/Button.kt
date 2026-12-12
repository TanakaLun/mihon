package tachiyomi.presentation.core.components.miuix

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import tachiyomi.presentation.core.components.miuix.ButtonColors
import tachiyomi.presentation.core.components.miuix.ButtonElevation
import tachiyomi.presentation.core.components.miuix.IconButtonColors
import tachiyomi.presentation.core.theme.LocalGlassBar
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.theme.LocalContentColor
import tachiyomi.presentation.core.components.miuix.ButtonDefaults as MaterialButtonDefaults
import tachiyomi.presentation.core.components.miuix.IconButtonDefaults as MaterialIconButtonDefaults
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = MaterialButtonDefaults.buttonColors(),
    contentPadding: PaddingValues = MaterialButtonDefaults.ContentPadding,
    elevation: ButtonElevation? = null,
    content: @Composable RowScope.() -> Unit,
) {
    MiuixButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = colors.toMiuix(),
        insideMargin = contentPadding,
        content = content,
    )
}

@Composable
fun TextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = MaterialButtonDefaults.textButtonColors(),
    contentPadding: PaddingValues = MaterialButtonDefaults.TextButtonContentPadding,
    elevation: ButtonElevation? = null,
    content: @Composable RowScope.() -> Unit,
) {
    MiuixButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = colors.toMiuix(),
        insideMargin = contentPadding,
        content = content,
    )
}

@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = MaterialButtonDefaults.outlinedButtonColors(),
    contentPadding: PaddingValues = MaterialButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        contentPadding = contentPadding,
        content = content,
    )
}

@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = MaterialIconButtonDefaults.iconButtonColors(),
    content: @Composable () -> Unit,
) {
    if (LocalGlassBar.current && enabled) {
        GlassIconButton(onClick = onClick, modifier = modifier, content = content)
        return
    }
    MiuixIconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        backgroundColor = colors.containerColor,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides if (enabled) colors.contentColor else colors.disabledContentColor,
        ) {
            content()
        }
    }
}

@Composable
private fun ButtonColors.toMiuix(): top.yukonga.miuix.kmp.basic.ButtonColors =
    MiuixButtonDefaults.buttonColors(
        color = containerColor,
        disabledColor = disabledContainerColor,
        contentColor = contentColor,
        disabledContentColor = disabledContentColor,
    )
