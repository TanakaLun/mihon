package eu.kanade.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.ArrowBack
import mihon.icons.materialsymbols.rounded.Close
import mihon.icons.materialsymbols.rounded.MoreVert
import mihon.icons.materialsymbols.rounded.Search
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.miuix.IconButton
import tachiyomi.presentation.core.components.miuix.rememberTooltipPositionProvider
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.LocalContentBackdrop
import tachiyomi.presentation.core.theme.LocalGlassBar
import tachiyomi.presentation.core.theme.LocalThemeSurfaceStyle
import tachiyomi.presentation.core.theme.MihonTheme
import tachiyomi.presentation.core.theme.SurfaceBar
import tachiyomi.presentation.core.theme.ThemeSurfaceStyle
import tachiyomi.presentation.core.theme.surfaceBarColor
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.PlainTooltip
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.SearchBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TooltipAnchorPosition
import top.yukonga.miuix.kmp.basic.TooltipBox
import top.yukonga.miuix.kmp.basic.rememberTooltipState
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TopAppBar as MiuixTopAppBar

@Composable
fun AppBar(
    title: String?,

    modifier: Modifier = Modifier,
    backgroundColor: Color? = null,
    // Text
    subtitle: String? = null,
    // Up button
    navigateUp: (() -> Unit)? = null,
    navigationIcon: ImageVector? = null,
    // Menu
    actions: @Composable RowScope.() -> Unit = {},
    // Action mode
    actionModeCounter: Int = 0,
    onCancelActionMode: () -> Unit = {},
    actionModeActions: @Composable RowScope.() -> Unit = {},

    scrollBehavior: ScrollBehavior? = null,
    expandable: Boolean = true,
    titleAlpha: () -> Float = { 1f },
    backgroundAlpha: () -> Float = { 1f },
    bottomContent: @Composable () -> Unit = {},
) {
    val isActionMode by remember(actionModeCounter) {
        derivedStateOf { actionModeCounter > 0 }
    }
    val windowWidth = with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.width.toDp()
    }
    val isWideScreen = windowWidth >= 840.dp
    val barNavigation: @Composable () -> Unit = {
        if (isActionMode) {
            IconButton(onClick = onCancelActionMode) {
                Icon(
                    imageVector = MaterialSymbols.Rounded.Close,
                    contentDescription = stringResource(MR.strings.action_cancel),
                )
            }
        } else {
            navigateUp?.let {
                IconButton(onClick = it) {
                    UpIcon(navigationIcon = navigationIcon)
                }
            }
        }
    }
    val barActions: @Composable RowScope.() -> Unit = {
        if (isActionMode) actionModeActions() else actions()
    }
    if (LocalThemeSurfaceStyle.current == ThemeSurfaceStyle.GLASS) {
        CompositionLocalProvider(LocalGlassBar provides true) {
            GlassTopAppBar(
                title = if (isActionMode) actionModeCounter.toString() else title.orEmpty(),
                modifier = modifier,
                expandable = expandable && scrollBehavior != null && !isWideScreen && !isActionMode,
                subtitle = if (isActionMode) "" else subtitle.orEmpty(),
                scrollBehavior = scrollBehavior,
                backdrop = LocalContentBackdrop.current,
                progressiveBlur = true,
                titleAlpha = { if (isActionMode) 1f else titleAlpha() },
                backgroundAlpha = { if (isActionMode) 1f else backgroundAlpha() },
                navigationIcon = barNavigation,
                actions = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(if (LocalGlassBar.current) 8.dp else 0.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        content = barActions,
                    )
                },
                bottomContent = bottomContent,
            )
        }
    } else {
        SurfaceBar(backgroundAlpha = { if (isActionMode) 1f else backgroundAlpha() }) {
            MiuixTopAppBar(
                title = if (isActionMode) actionModeCounter.toString() else title.orEmpty(),
                modifier = modifier,
                expandable = expandable && scrollBehavior != null && !isWideScreen && !isActionMode,
                color = if (LocalContentBackdrop.current != null) {
                    surfaceBarColor()
                } else {
                    backgroundColor ?: MiuixTheme.colorScheme.surface
                },
                titleColor = MiuixTheme.colorScheme.onSurface.copy(alpha = if (isActionMode) 1f else titleAlpha()),
                largeTitleColor = MiuixTheme.colorScheme.onSurface.copy(alpha = if (isActionMode) 1f else titleAlpha()),
                subtitle = if (isActionMode) "" else subtitle.orEmpty(),
                scrollBehavior = scrollBehavior,
                navigationIcon = barNavigation,
                actions = barActions,
                bottomContent = bottomContent,
            )
        }
    }
}

@Composable
fun AppBar(
    // Title
    titleContent: @Composable () -> Unit,

    modifier: Modifier = Modifier,
    backgroundColor: Color? = null,
    // Up button
    navigateUp: (() -> Unit)? = null,
    navigationIcon: ImageVector? = null,
    // Menu
    actions: @Composable RowScope.() -> Unit = {},
    // Action mode
    isActionMode: Boolean = false,
    onCancelActionMode: () -> Unit = {},

    bottomContent: @Composable () -> Unit = {},
) {
    val containerColor = backgroundColor ?: surfaceBarColor()
    SurfaceBar(glassBackground = true) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(containerColor)
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isActionMode) {
                    IconButton(onClick = onCancelActionMode) {
                        Icon(
                            imageVector = MaterialSymbols.Rounded.Close,
                            contentDescription = stringResource(MR.strings.action_cancel),
                        )
                    }
                } else {
                    navigateUp?.let {
                        IconButton(onClick = it) {
                            UpIcon(navigationIcon = navigationIcon)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                ) {
                    titleContent()
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(if (LocalGlassBar.current) 8.dp else 0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    content = actions,
                )
            }
            bottomContent()
        }
    }
}

@Composable
fun AppBarTitle(
    title: String?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    Column(modifier = modifier) {
        title?.let {
            MiuixText(
                text = it,
                style = MiuixTheme.textStyles.title4,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        subtitle?.let {
            MiuixText(
                text = it,
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.basicMarquee(
                    repeatDelayMillis = 2_000,
                ),
            )
        }
    }
}

@Composable
fun AppBarActions(
    actions: List<AppBar.AppBarAction>,
) {
    var showMenu by remember { mutableStateOf(false) }

    actions.filterIsInstance<AppBar.Action>().forEach {
        TooltipBox(
            positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
            tooltip = {
                PlainTooltip {
                    Text(it.title)
                }
            },
            state = rememberTooltipState(),
            focusable = false,
        ) {
            IconButton(
                onClick = it.onClick,
                enabled = it.enabled,
            ) {
                Icon(
                    imageVector = it.icon,
                    tint = it.iconTint ?: LocalContentColor.current,
                    contentDescription = it.title,
                )
            }
        }
    }

    val overflowActions = actions.filterIsInstance<AppBar.OverflowAction>()
    if (overflowActions.isNotEmpty()) {
        Box {
            TooltipBox(
                positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
                tooltip = {
                    PlainTooltip {
                        Text(stringResource(MR.strings.action_menu_overflow_description))
                    }
                },
                state = rememberTooltipState(),
                focusable = false,
            ) {
                IconButton(
                    onClick = { showMenu = !showMenu },
                ) {
                    Icon(
                        MaterialSymbols.Rounded.MoreVert,
                        contentDescription = stringResource(MR.strings.action_menu_overflow_description),
                    )
                }
            }

            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
            ) {
                overflowActions.forEach {
                    DropdownMenuItem(
                        onClick = {
                            it.onClick()
                            showMenu = false
                        },
                        text = it.title,
                    )
                }
            }
        }
    }
}

@Composable
fun AppBarDropdownAction(
    title: String,
    icon: ImageVector,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color? = null,
    enabled: Boolean = true,
    content: @Composable ColumnScope.(closeMenu: () -> Unit) -> Unit,
) {
    Box(modifier) {
        TooltipBox(
            positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
            tooltip = { PlainTooltip { Text(title) } },
            state = rememberTooltipState(),
            focusable = false,
        ) {
            IconButton(
                onClick = { onExpandedChange(!expanded) },
                enabled = enabled,
            ) {
                Icon(
                    imageVector = icon,
                    tint = iconTint ?: LocalContentColor.current,
                    contentDescription = title,
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
        ) {
            content { onExpandedChange(false) }
        }
    }
}

/**
 * @param searchEnabled Set to false if you don't want to show search action.
 * @param searchQuery If null, use normal toolbar.
 * @param placeholderText If null, [MR.strings.action_search_hint] is used.
 */
@Composable
fun SearchToolbar(
    searchQuery: String?,
    onChangeSearchQuery: (String?) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    titleContent: @Composable () -> Unit = {},
    navigateUp: (() -> Unit)? = null,
    searchEnabled: Boolean = true,
    placeholderText: String? = null,
    onSearch: (String) -> Unit = {},
    onClickCloseSearch: () -> Unit = { onChangeSearchQuery(null) },
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: ScrollBehavior? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    bottomContent: @Composable () -> Unit = {},
) {
    if (searchQuery != null) {
        val focusManager = LocalFocusManager.current
        val keyboardController = LocalSoftwareKeyboardController.current
        val closeSearch = {
            focusManager.clearFocus()
            keyboardController?.hide()
            onClickCloseSearch()
        }
        SurfaceBar(glassBackground = true) {
            Column(
                modifier = modifier
                    .background(surfaceBarColor())
                    .statusBarsPadding(),
            ) {
                SearchBar(
                    modifier = Modifier.padding(vertical = 12.dp),
                    inputField = {
                        InputField(
                            query = searchQuery,
                            onQueryChange = onChangeSearchQuery,
                            onSearch = { query ->
                                if (query.isNotBlank()) {
                                    onSearch(query)
                                }
                                focusManager.clearFocus()
                                keyboardController?.hide()
                            },
                            expanded = true,
                            onExpandedChange = {},
                            label = placeholderText ?: stringResource(MR.strings.action_search_hint),
                            interactionSource = interactionSource,
                        )
                    },
                    expanded = true,
                    onExpandedChange = { expanded -> if (!expanded) closeSearch() },
                    outsideEndAction = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(if (LocalGlassBar.current) 8.dp else 0.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            actions()
                            Text(
                                text = stringResource(MR.strings.action_cancel),
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .clickable(
                                        interactionSource = null,
                                        indication = null,
                                        onClick = closeSearch,
                                    ),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MiuixTheme.colorScheme.primary,
                            )
                        }
                    },
                ) {}
                bottomContent()
            }
        }
        return
    }

    val toolbarActions: @Composable RowScope.() -> Unit = {
        if (searchEnabled) {
            TooltipBox(
                positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
                tooltip = { PlainTooltip { Text(stringResource(MR.strings.action_search)) } },
                state = rememberTooltipState(),
                focusable = false,
            ) {
                IconButton(onClick = { onChangeSearchQuery("") }) {
                    Icon(
                        MaterialSymbols.Rounded.Search,
                        contentDescription = stringResource(MR.strings.action_search),
                    )
                }
            }
        }
        actions()
    }
    if (title != null) {
        AppBar(
            title = title,
            modifier = modifier,
            navigateUp = navigateUp,
            actions = toolbarActions,
            scrollBehavior = scrollBehavior,
            bottomContent = bottomContent,
        )
    } else {
        AppBar(
            modifier = modifier,
            titleContent = titleContent,
            navigateUp = navigateUp,
            actions = toolbarActions,
            bottomContent = bottomContent,
        )
    }
}

@Composable
fun UpIcon(
    modifier: Modifier = Modifier,
    navigationIcon: ImageVector? = null,
) {
    val icon = navigationIcon
        ?: MaterialSymbols.AutoMirroredRounded.ArrowBack
    Icon(
        imageVector = icon,
        contentDescription = stringResource(MR.strings.action_bar_up_description),
        modifier = modifier,
    )
}

sealed interface AppBar {
    sealed interface AppBarAction

    data class Action(
        val title: String,
        val icon: ImageVector,
        val iconTint: Color? = null,
        val onClick: () -> Unit,
        val enabled: Boolean = true,
    ) : AppBarAction

    data class OverflowAction(
        val title: String,
        val onClick: () -> Unit,
    ) : AppBarAction
}
