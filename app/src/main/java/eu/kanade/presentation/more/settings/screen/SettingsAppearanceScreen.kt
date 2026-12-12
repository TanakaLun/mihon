package eu.kanade.presentation.more.settings.screen

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.domain.ui.model.TabletUiMode
import eu.kanade.domain.ui.model.TimeFormat
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.presentation.more.settings.screen.appearance.getLangs
import eu.kanade.presentation.more.settings.widget.ThemeModePreferenceWidget
import eu.kanade.presentation.util.rememberIs24HourSystem
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable
import mihon.app.di.appGraph
import mihon.core.navigation.LocalNavigator
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.miuix.DropdownPreference
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.ThemeSurfaceStyle
import tachiyomi.presentation.core.util.collectAsState
import top.yukonga.miuix.kmp.theme.ThemeColorSpec
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle
import kotlin.time.Clock
import top.yukonga.miuix.kmp.preference.SwitchPreference as MiuixSwitchPreference

@Serializable
data object SettingsAppearanceScreen : SearchableSettings {

    @ReadOnlyComposable
    @Composable
    override fun getTitleRes() = MR.strings.pref_category_appearance

    @Composable
    override fun getPreferences(): List<Preference> {
        val context = LocalContext.current
        val uiPreferences = remember { context.appGraph.uiPreferences }

        return listOf(
            getThemeGroup(uiPreferences = uiPreferences),
            getDisplayGroup(uiPreferences = uiPreferences),
        )
    }

    @Composable
    private fun getThemeGroup(
        uiPreferences: UiPreferences,
    ): Preference.PreferenceGroup {
        return Preference.PreferenceGroup(
            title = "",
            isCard = false,
            preferenceItems = listOf(
                Preference.PreferenceItem.CustomPreference(
                    title = "",
                ) {
                    ThemeSettingsSection(uiPreferences)
                },
            ),
        )
    }

    @Composable
    private fun ThemeSettingsSection(
        uiPreferences: UiPreferences,
    ) {
        val colorModePref = uiPreferences.themeColorMode
        val colorMode by colorModePref.collectAsState()
        val surfaceStyle by uiPreferences.themeSurfaceStyle.collectAsState()
        val seedIndex by uiPreferences.themeSeedIndex.collectAsState()
        val paletteStyle by uiPreferences.themePaletteStyle.collectAsState()
        val colorSpec by uiPreferences.themeColorSpec.collectAsState()
        val amoled by uiPreferences.themeDarkAmoled.collectAsState()
        val isMonet = colorMode in 3..5
        val isSystem = colorMode == 0 || colorMode == 3
        val isDark = when (colorMode) {
            1, 4 -> false
            2, 5 -> true
            else -> isSystemInDarkTheme()
        }

        val keyColorLabels = listOf(
            stringResource(MR.strings.label_default),
            stringResource(MR.strings.key_color_blue),
            stringResource(MR.strings.key_color_green),
            stringResource(MR.strings.key_color_purple),
            stringResource(MR.strings.key_color_yellow),
            stringResource(MR.strings.key_color_orange),
            stringResource(MR.strings.key_color_pink),
            stringResource(MR.strings.key_color_teal),
        )
        val paletteLabels = ThemePaletteStyle.entries.map { paletteStyleLabel(it) }
        val colorSpecLabels = ThemeColorSpec.entries.map { colorSpecLabel(it) }

        ThemeModePreferenceWidget(
            value = colorMode,
            onValueChange = uiPreferences::setThemeColorMode,
            modifier = Modifier.padding(horizontal = 12.dp),
        ) {
            DropdownPreference(
                title = stringResource(MR.strings.pref_theme_surface_style),
                items = ThemeSurfaceStyle.entries.map { surfaceStyleLabel(it) },
                selectedIndex = ThemeSurfaceStyle.entries.indexOf(surfaceStyle),
                onSelectedIndexChange = { uiPreferences.themeSurfaceStyle.set(ThemeSurfaceStyle.entries[it]) },
            )
            MiuixSwitchPreference(
                title = stringResource(MR.strings.pref_dark_theme_pure_black),
                checked = amoled,
                onCheckedChange = { uiPreferences.themeDarkAmoled.set(it) },
            )
            MiuixSwitchPreference(
                title = stringResource(MR.strings.pref_theme_monet),
                checked = isMonet,
                onCheckedChange = { enableMonet ->
                    uiPreferences.setThemeColorMode(
                        when {
                            enableMonet && isSystem -> 3
                            enableMonet && isDark -> 5
                            enableMonet -> 4
                            isSystem -> 0
                            isDark -> 2
                            else -> 1
                        },
                    )
                },
            )
            if (isMonet) {
                DropdownPreference(
                    title = stringResource(MR.strings.pref_theme_key_color),
                    items = keyColorLabels,
                    selectedIndex = seedIndex,
                    onSelectedIndexChange = { uiPreferences.themeSeedIndex.set(it) },
                )
            }
            if (isMonet && seedIndex > 0) {
                DropdownPreference(
                    title = stringResource(MR.strings.pref_theme_palette_style),
                    items = paletteLabels,
                    selectedIndex = paletteStyle,
                    onSelectedIndexChange = { uiPreferences.themePaletteStyle.set(it) },
                )
                DropdownPreference(
                    title = stringResource(MR.strings.pref_theme_color_spec),
                    items = colorSpecLabels,
                    selectedIndex = colorSpec,
                    onSelectedIndexChange = { uiPreferences.themeColorSpec.set(it) },
                )
            }
        }
    }

    @Composable
    private fun surfaceStyleLabel(style: ThemeSurfaceStyle) = stringResource(
        when (style) {
            ThemeSurfaceStyle.NONE -> MR.strings.theme_surface_style_none
            ThemeSurfaceStyle.BLUR -> MR.strings.theme_surface_style_blur
            ThemeSurfaceStyle.GLASS -> MR.strings.theme_surface_style_glass
        },
    )

    @Composable
    private fun paletteStyleLabel(style: ThemePaletteStyle) = stringResource(
        when (style) {
            ThemePaletteStyle.TonalSpot -> MR.strings.palette_tonal_spot
            ThemePaletteStyle.Neutral -> MR.strings.palette_neutral
            ThemePaletteStyle.Vibrant -> MR.strings.palette_vibrant
            ThemePaletteStyle.Expressive -> MR.strings.palette_expressive
            ThemePaletteStyle.Rainbow -> MR.strings.palette_rainbow
            ThemePaletteStyle.FruitSalad -> MR.strings.palette_fruit_salad
            ThemePaletteStyle.Monochrome -> MR.strings.palette_monochrome
            ThemePaletteStyle.Fidelity -> MR.strings.palette_fidelity
            ThemePaletteStyle.Content -> MR.strings.palette_content
            ThemePaletteStyle.Cmf -> MR.strings.palette_cmf
        },
    )

    @Composable
    private fun colorSpecLabel(spec: ThemeColorSpec) = stringResource(
        when (spec) {
            ThemeColorSpec.Spec2021 -> MR.strings.color_spec_2021
            ThemeColorSpec.Spec2025 -> MR.strings.color_spec_2025
        },
    )

    @Composable
    private fun getDisplayGroup(
        uiPreferences: UiPreferences,
    ): Preference.PreferenceGroup {
        val context = LocalContext.current
        val navigator = LocalNavigator.current
        val locale = LocalLocale.current
        val is24HourSystem = rememberIs24HourSystem()

        val now = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).toJavaLocalDateTime() }

        val dateFormat by uiPreferences.dateFormat.collectAsState()
        val formattedDateNow = remember(dateFormat) {
            UiPreferences.dateFormat(dateFormat, locale.platformLocale).format(now)
        }

        return Preference.PreferenceGroup(
            title = stringResource(MR.strings.pref_category_display),
            preferenceItems = listOf(
                Preference.PreferenceItem.CustomPreference(title = "") {
                    val languageContext = LocalContext.current
                    val languages = remember { getLangs(languageContext) }
                    var currentLanguage by remember {
                        mutableStateOf(
                            AppCompatDelegate.getApplicationLocales().get(0)?.toLanguageTag() ?: "",
                        )
                    }
                    LaunchedEffect(currentLanguage) {
                        val locale = if (currentLanguage.isEmpty()) {
                            LocaleListCompat.getEmptyLocaleList()
                        } else {
                            LocaleListCompat.forLanguageTags(currentLanguage)
                        }
                        AppCompatDelegate.setApplicationLocales(locale)
                    }
                    DropdownPreference(
                        title = stringResource(MR.strings.pref_app_language),
                        items = languages.map { it.displayName },
                        selectedIndex = languages.indexOfFirst { it.langTag == currentLanguage }.coerceAtLeast(0),
                        onSelectedIndexChange = { currentLanguage = languages[it].langTag },
                    )
                },
                Preference.PreferenceItem.ListPreference(
                    preference = uiPreferences.tabletUiMode,
                    entries = TabletUiMode.entries
                        .associateWith { stringResource(it.titleRes) },
                    title = stringResource(MR.strings.pref_tablet_ui_mode),
                    onValueChanged = {
                        context.toast(MR.strings.requires_app_restart)
                        true
                    },
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = uiPreferences.dateFormat,
                    entries = DateFormats
                        .associateWith {
                            val formattedDate = UiPreferences.dateFormat(it, locale.platformLocale).format(now)
                            "${it.ifEmpty { stringResource(MR.strings.label_default) }} ($formattedDate)"
                        },
                    title = stringResource(MR.strings.pref_date_format),
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = uiPreferences.timeFormat,
                    entries = TimeFormat.entries
                        .associateWith {
                            val formattedTime = UiPreferences.timeFormat(
                                it,
                                locale.platformLocale,
                                is24HourSystem,
                            ).format(now)
                            "${stringResource(it.titleRes)} ($formattedTime)"
                        },
                    title = stringResource(MR.strings.pref_time_format),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = uiPreferences.relativeTime,
                    title = stringResource(MR.strings.pref_relative_format),
                    subtitle = stringResource(
                        MR.strings.pref_relative_format_summary,
                        stringResource(MR.strings.relative_time_today),
                        formattedDateNow,
                    ),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = uiPreferences.imagesInDescription,
                    title = stringResource(MR.strings.pref_display_images_description),
                ),
            ),
        )
    }
}

private val DateFormats = listOf(
    "", // Default
    "MM/dd/yy",
    "dd/MM/yy",
    "yyyy-MM-dd",
    "dd MMM yyyy",
    "MMM dd, yyyy",
)
