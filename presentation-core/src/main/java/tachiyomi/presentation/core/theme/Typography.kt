package tachiyomi.presentation.core.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import tachiyomi.presentation.core.theme.AppTypography
import tachiyomi.presentation.core.theme.MihonTheme

val AppTypography.header: TextStyle
    @Composable
    get() = bodyMedium.copy(
        color = MihonTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.SemiBold,
    )
