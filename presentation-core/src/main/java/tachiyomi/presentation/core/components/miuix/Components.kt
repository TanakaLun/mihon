package tachiyomi.presentation.core.components.miuix

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.components.miuix.ButtonColors
import tachiyomi.presentation.core.components.miuix.CardColors
import tachiyomi.presentation.core.components.miuix.CardDefaults
import tachiyomi.presentation.core.components.miuix.CardElevation
import tachiyomi.presentation.core.components.miuix.CheckboxColors
import tachiyomi.presentation.core.components.miuix.IconButtonColors
import tachiyomi.presentation.core.components.miuix.IconButtonDefaults
import tachiyomi.presentation.core.components.miuix.RadioButtonColors
import tachiyomi.presentation.core.components.miuix.SelectableChipColors
import tachiyomi.presentation.core.components.miuix.SliderColors
import tachiyomi.presentation.core.components.miuix.SwitchColors
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import tachiyomi.presentation.core.components.miuix.ButtonDefaults as MaterialButtonDefaults
import top.yukonga.miuix.kmp.basic.Badge as MiuixBadge
import top.yukonga.miuix.kmp.basic.BadgedBox as MiuixBadgedBox
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.Checkbox as MiuixCheckbox
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator as MiuixCircularProgressIndicator
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator as MiuixLinearProgressIndicator
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults as MiuixProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.RadioButton as MiuixRadioButton
import top.yukonga.miuix.kmp.basic.Slider as MiuixSlider
import top.yukonga.miuix.kmp.basic.SliderDefaults as MiuixSliderDefaults
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch

@Composable
fun CircularProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    strokeWidth: Dp = MiuixProgressIndicatorDefaults.DefaultCircularProgressIndicatorStrokeWidth,
    trackColor: Color = Color.Unspecified,
    strokeCap: StrokeCap = StrokeCap.Butt,
    gapSize: Dp = 0.dp,
) {
    MiuixCircularProgressIndicator(
        modifier = modifier,
        progress = null,
        colors = progressColors(color, trackColor),
        strokeWidth = strokeWidth,
    )
}

@Composable
fun CircularProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    strokeWidth: Dp = MiuixProgressIndicatorDefaults.DefaultCircularProgressIndicatorStrokeWidth,
    trackColor: Color = Color.Unspecified,
    strokeCap: StrokeCap = StrokeCap.Butt,
    gapSize: Dp = 0.dp,
) {
    MiuixCircularProgressIndicator(
        progress = progress,
        modifier = modifier,
        colors = progressColors(color, trackColor),
        strokeWidth = strokeWidth,
    )
}

@Composable
fun LinearProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    trackColor: Color = Color.Unspecified,
    strokeCap: StrokeCap = StrokeCap.Butt,
    gapSize: Dp = 0.dp,
) {
    MiuixLinearProgressIndicator(
        modifier = modifier,
        progress = null,
        colors = progressColors(color, trackColor),
    )
}

@Composable
fun LinearProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    trackColor: Color = Color.Unspecified,
    strokeCap: StrokeCap = StrokeCap.Butt,
    gapSize: Dp = 0.dp,
) {
    MiuixLinearProgressIndicator(
        progress = progress,
        modifier = modifier,
        colors = progressColors(color, trackColor),
    )
}

@Composable
private fun progressColors(color: Color, trackColor: Color) = MiuixProgressIndicatorDefaults.progressIndicatorColors(
    foregroundColor = if (color == Color.Unspecified) MiuixTheme.colorScheme.primary else color,
    backgroundColor = if (trackColor == Color.Unspecified) MiuixTheme.colorScheme.secondaryContainer else trackColor,
)

@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    thumbContent: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    colors: SwitchColors? = null,
    interactionSource: Any? = null,
) {
    MiuixSwitch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
    )
}

@Composable
fun Checkbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: CheckboxColors? = null,
    interactionSource: Any? = null,
) {
    MiuixCheckbox(
        state = if (checked) ToggleableState.On else ToggleableState.Off,
        onClick = onCheckedChange?.let { { it(!checked) } }.takeIf { enabled },
        modifier = modifier,
        enabled = enabled,
    )
}

@Composable
fun RadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: RadioButtonColors? = null,
    interactionSource: Any? = null,
) {
    MiuixRadioButton(
        selected = selected,
        onClick = onClick.takeIf { enabled },
        modifier = modifier,
        enabled = enabled,
    )
}

@Composable
fun FilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    shape: Shape = RoundedCornerShape(50),
    colors: SelectableChipColors? = null,
    elevation: Any? = null,
    border: BorderStroke? = null,
    interactionSource: Any? = null,
) {
    ChipSurface(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        label = label,
    )
}

@Composable
fun SuggestionChip(
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null,
    shape: Shape = RoundedCornerShape(50),
    colors: SelectableChipColors? = null,
    elevation: Any? = null,
    border: BorderStroke? = null,
    interactionSource: Any? = null,
) {
    ChipSurface(
        selected = false,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        leadingIcon = icon,
        trailingIcon = null,
        label = label,
    )
}

@Composable
private fun ChipSurface(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    leadingIcon: (@Composable () -> Unit)?,
    trailingIcon: (@Composable () -> Unit)?,
    label: @Composable () -> Unit,
) {
    val containerColor = if (selected) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.secondaryContainer
    val contentColor = if (selected) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onSurface
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        leadingIcon?.invoke()
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            label()
        }
        trailingIcon?.invoke()
    }
}

@Composable
fun Card(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    colors: CardColors = CardDefaults.cardColors(),
    elevation: CardElevation = CardDefaults.cardElevation(),
    border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    MiuixCard(modifier = modifier, content = content)
}

@Composable
fun ElevatedCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    colors: CardColors = CardDefaults.elevatedCardColors(),
    elevation: CardElevation = CardDefaults.elevatedCardElevation(),
    content: @Composable ColumnScope.() -> Unit,
) {
    MiuixCard(modifier = modifier, content = content)
}

@Composable
fun OutlinedCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    colors: CardColors = CardDefaults.outlinedCardColors(),
    elevation: CardElevation = CardDefaults.outlinedCardElevation(),
    border: BorderStroke = BorderStroke(1.dp, MiuixTheme.colorScheme.dividerLine),
    content: @Composable ColumnScope.() -> Unit,
) {
    MiuixCard(modifier = modifier, content = content)
}

@Composable
fun FilledTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = MaterialButtonDefaults.filledTonalButtonColors(),
    contentPadding: PaddingValues = MaterialButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        contentPadding = contentPadding,
        content = content,
    )
}

@Composable
fun FilledIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.filledIconButtonColors(),
    shape: Shape = RoundedCornerShape(16.dp),
    content: @Composable () -> Unit,
) {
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
fun SmallExtendedFloatingActionButton(
    onClick: () -> Unit,
    text: @Composable () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
    shape: Shape = RoundedCornerShape(16.dp),
    containerColor: Color = MiuixTheme.colorScheme.primary,
    contentColor: Color = MiuixTheme.colorScheme.onPrimary,
    elevation: Any? = null,
    interactionSource: Any? = null,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            icon()
            if (expanded) text()
        }
    }
}

@Composable
fun Slider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    colors: SliderColors? = null,
    interactionSource: Any? = null,
) {
    MiuixSlider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
    )
}

@Composable
fun Badge(
    modifier: Modifier = Modifier,
    containerColor: Color = MiuixTheme.colorScheme.error,
    contentColor: Color = MiuixTheme.colorScheme.onError,
    content: (@Composable RowScope.() -> Unit)? = null,
) {
    MiuixBadge(
        modifier = modifier,
        containerColor = containerColor,
        contentColor = contentColor,
        content = content,
    )
}

@Composable
fun BadgedBox(
    badge: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
) {
    MiuixBadgedBox(badge = badge, modifier = modifier, content = content)
}

@Composable
fun TriStateCheckbox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: CheckboxColors? = null,
    interactionSource: Any? = null,
) {
    MiuixCheckbox(
        state = state,
        onClick = onClick.takeIf { enabled },
        modifier = modifier,
        enabled = enabled,
    )
}

@Composable
fun TopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    colors: TopAppBarColors = TopAppBarDefaults.topAppBarColors(),
    windowInsets: androidx.compose.foundation.layout.WindowInsets = TopAppBarDefaults.windowInsets,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    expandedHeight: Dp = 64.dp,
) {
    tachiyomi.presentation.core.theme.SurfaceBar(glassBackground = true) {
        top.yukonga.miuix.kmp.basic.Surface(
            color = if (tachiyomi.presentation.core.theme.LocalContentBackdrop.current != null) {
                androidx.compose.ui.graphics.Color.Transparent
            } else {
                colors.containerColor
            },
        ) {
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(windowInsets)
                    .height(56.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                navigationIcon()
                Box(modifier = Modifier.weight(1f)) {
                    title()
                }
                actions()
            }
        }
    }
}

@Composable
fun rememberTooltipPositionProvider(
    position: top.yukonga.miuix.kmp.basic.TooltipAnchorPosition,
): androidx.compose.ui.window.PopupPositionProvider =
    top.yukonga.miuix.kmp.basic.TooltipDefaults.rememberTooltipPositionProvider(position)

fun Modifier.animateFloatingActionButton(
    visible: Boolean,
    alignment: Alignment = Alignment.BottomEnd,
): Modifier = this
