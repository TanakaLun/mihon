package eu.kanade.presentation.more

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import eu.kanade.tachiyomi.R
import tachiyomi.presentation.core.theme.MihonTheme
import top.yukonga.miuix.kmp.basic.Icon

@Composable
fun LogoHeader() {
    Box(
        modifier = Modifier.fillMaxWidth().height(184.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_mihon),
            contentDescription = null,
            tint = MihonTheme.colorScheme.onBackground,
            modifier = Modifier.size(88.dp),
        )
    }
}
