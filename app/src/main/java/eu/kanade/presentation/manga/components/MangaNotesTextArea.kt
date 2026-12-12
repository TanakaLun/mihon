package eu.kanade.presentation.manga.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import com.mohamedrejeb.richeditor.ui.BasicRichTextEditor
import eu.kanade.tachiyomi.ui.manga.notes.MangaNotesViewModel
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.FormatListBulleted
import mihon.icons.materialsymbols.rounded.FormatBold
import mihon.icons.materialsymbols.rounded.FormatItalic
import mihon.icons.materialsymbols.rounded.FormatListNumbered
import mihon.icons.materialsymbols.rounded.FormatUnderlined
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.MihonTheme
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.VerticalDivider
import kotlin.time.Duration.Companion.seconds

@Composable
fun MangaNotesTextArea(
    state: MangaNotesViewModel.State,
    onUpdate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val richTextState = rememberRichTextState()
    val primaryColor = MihonTheme.colorScheme.primary

    DisposableEffect(scope, richTextState) {
        snapshotFlow { richTextState.annotatedString }
            .debounce(0.25.seconds)
            .distinctUntilChanged()
            .map { richTextState.toMarkdown() }
            .onEach { onUpdate(it) }
            .launchIn(scope)

        onDispose {
            onUpdate(richTextState.toMarkdown())
        }
    }
    LaunchedEffect(Unit) {
        richTextState.setMarkdown(state.notes)
        richTextState.config.unorderedListIndent = 4
        richTextState.config.orderedListIndent = 20
    }
    LaunchedEffect(primaryColor) {
        richTextState.config.linkColor = primaryColor
    }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(focusRequester) {
        focusRequester.requestFocus()
    }
    val textLength = remember(richTextState.annotatedString) { richTextState.toText().length }

    Column(
        modifier = modifier
            .padding(horizontal = MihonTheme.padding.small)
            .fillMaxSize(),
    ) {
        BasicRichTextEditor(
            state = richTextState,
            textStyle = MihonTheme.typography.bodyLarge,
            decorationBox = { innerTextField ->
                Box {
                    if (richTextState.annotatedString.isEmpty()) {
                        Text(text = stringResource(MR.strings.notes_placeholder))
                    }
                    innerTextField()
                }
            },
            contentPadding = PaddingValues(
                horizontal = MihonTheme.padding.medium,
            ),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .focusRequester(focusRequester),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .padding(vertical = MihonTheme.padding.small)
                .fillMaxWidth(),
        ) {
            LazyRow(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                item {
                    MangaNotesTextAreaButton(
                        onClick = { richTextState.toggleSpanStyle(SpanStyle(fontWeight = FontWeight.Bold)) },
                        isSelected = richTextState.currentSpanStyle.fontWeight == FontWeight.Bold,
                        icon = MaterialSymbols.Rounded.FormatBold,
                    )
                }
                item {
                    MangaNotesTextAreaButton(
                        onClick = { richTextState.toggleSpanStyle(SpanStyle(fontStyle = FontStyle.Italic)) },
                        isSelected = richTextState.currentSpanStyle.fontStyle == FontStyle.Italic,
                        icon = MaterialSymbols.Rounded.FormatItalic,
                    )
                }
                item {
                    MangaNotesTextAreaButton(
                        onClick = {
                            richTextState.toggleSpanStyle(SpanStyle(textDecoration = TextDecoration.Underline))
                        },
                        isSelected = richTextState.currentSpanStyle.textDecoration
                            ?.contains(TextDecoration.Underline)
                            ?: false,
                        icon = MaterialSymbols.Rounded.FormatUnderlined,
                    )
                }
                item {
                    VerticalDivider(
                        modifier = Modifier
                            .padding(horizontal = MihonTheme.padding.extraSmall)
                            .height(MihonTheme.padding.large),
                    )
                }
                item {
                    MangaNotesTextAreaButton(
                        onClick = { richTextState.toggleUnorderedList() },
                        isSelected = richTextState.isUnorderedList,
                        icon = MaterialSymbols.AutoMirroredRounded.FormatListBulleted,
                    )
                }
                item {
                    MangaNotesTextAreaButton(
                        onClick = { richTextState.toggleOrderedList() },
                        isSelected = richTextState.isOrderedList,
                        icon = MaterialSymbols.Rounded.FormatListNumbered,
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = textLength.toString(),
                    modifier = Modifier.padding(MihonTheme.padding.extraSmall),
                )
            }
        }
    }
}

@Composable
fun MangaNotesTextAreaButton(
    onClick: () -> Unit,
    icon: ImageVector,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(MihonTheme.shapes.small)
            .clickable(
                onClick = onClick,
                enabled = true,
                role = Role.Button,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = icon.name,
            tint = if (isSelected) MihonTheme.colorScheme.onPrimary else MihonTheme.colorScheme.primary,
            modifier = Modifier
                .background(color = if (isSelected) MihonTheme.colorScheme.onBackground else Color.Transparent)
                .padding(MihonTheme.padding.extraSmall),
        )
    }
}
