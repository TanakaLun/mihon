package tachiyomi.presentation.core.components.material

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.theme.MihonTheme

val topSmallPaddingValues = PaddingValues(top = MihonTheme.padding.small)

const val DISABLED_ALPHA = .38f
const val SECONDARY_ALPHA = .78f

class Padding {

    val extraLarge = 32.dp

    val large = 24.dp

    val medium = 16.dp

    val small = 8.dp

    val extraSmall = 4.dp
}

val MihonTheme.padding: Padding
    get() = Padding()
