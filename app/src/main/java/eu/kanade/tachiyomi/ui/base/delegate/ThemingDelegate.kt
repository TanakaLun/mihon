package eu.kanade.tachiyomi.ui.base.delegate

import android.app.Activity
import eu.kanade.tachiyomi.R
import mihon.app.di.appGraph

interface ThemingDelegate {
    fun applyAppTheme(activity: Activity)

    companion object {
        fun getThemeResIds(isDark: Boolean, isAmoled: Boolean): List<Int> {
            return buildList(2) {
                add(R.style.Theme_Tachiyomi)
                if (isDark && isAmoled) add(R.style.ThemeOverlay_Tachiyomi_Amoled)
            }
        }
    }
}

class ThemingDelegateImpl : ThemingDelegate {
    override fun applyAppTheme(activity: Activity) {
        val uiPreferences = activity.appGraph.uiPreferences
        val isDark = when (uiPreferences.themeColorMode.get()) {
            1, 4 -> false
            2, 5 -> true
            else ->
                activity.resources.configuration.uiMode and
                    android.content.res.Configuration.UI_MODE_NIGHT_MASK ==
                    android.content.res.Configuration.UI_MODE_NIGHT_YES
        }
        ThemingDelegate.getThemeResIds(isDark, uiPreferences.themeDarkAmoled.get())
            .forEach(activity::setTheme)
    }
}
