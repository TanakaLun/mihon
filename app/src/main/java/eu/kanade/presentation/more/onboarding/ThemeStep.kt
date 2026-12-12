package eu.kanade.presentation.more.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import eu.kanade.presentation.more.settings.widget.ThemeModePreferenceWidget
import mihon.app.di.appGraph
import tachiyomi.presentation.core.util.collectAsState

internal class ThemeStep : OnboardingStep {

    override val isComplete: Boolean = true

    @Composable
    override fun Content() {
        val context = LocalContext.current
        val uiPreferences = remember { context.appGraph.uiPreferences }
        val colorMode by uiPreferences.themeColorMode.collectAsState()

        ThemeModePreferenceWidget(
            value = colorMode,
            onValueChange = uiPreferences::setThemeColorMode,
        )
    }
}
