package eu.kanade.presentation.more.settings.screen

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.domain.ui.model.TabletUiMode
import eu.kanade.domain.ui.model.ThemeMode
import eu.kanade.domain.ui.model.TimeFormat
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.presentation.more.settings.screen.appearance.getLangs
import eu.kanade.presentation.theme.KeyColors
import eu.kanade.presentation.util.rememberIs24HourSystem
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable
import mihon.app.di.appGraph
import mihon.core.navigation.LocalNavigator
import mihon.presentation.core.util.isTabletUi
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme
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
        val wide = isTabletUi()

        fun setMode(mode: Int) {
            colorModePref.set(mode)
            uiPreferences.themeMode.set(
                when (mode) {
                    1, 4 -> ThemeMode.LIGHT
                    2, 5 -> ThemeMode.DARK
                    else -> ThemeMode.SYSTEM
                },
            )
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

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ThemeModePreview(
                    title = stringResource(MR.strings.theme_mode_light),
                    dark = false,
                    wide = wide,
                    isSelected = !isDark,
                    onClick = { setMode(if (isMonet) 4 else 1) },
                    modifier = Modifier.weight(1f),
                )
                ThemeModePreview(
                    title = stringResource(MR.strings.theme_mode_dark),
                    dark = true,
                    wide = wide,
                    isSelected = isDark,
                    onClick = { setMode(if (isMonet) 5 else 2) },
                    modifier = Modifier.weight(1f),
                )
            }

            Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Column {
                    MiuixSwitchPreference(
                        title = stringResource(MR.strings.theme_mode_system),
                        checked = isSystem,
                        onCheckedChange = { followSystem ->
                            setMode(
                                if (followSystem) {
                                    if (isMonet) 3 else 0
                                } else {
                                    if (isMonet) {
                                        if (isDark) 5 else 4
                                    } else {
                                        if (isDark) 2 else 1
                                    }
                                },
                            )
                        },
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
                            setMode(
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
                        OverlayDropdownPreference(
                            title = stringResource(MR.strings.pref_theme_key_color),
                            items = keyColorLabels,
                            selectedIndex = seedIndex,
                            onSelectedIndexChange = { uiPreferences.themeSeedIndex.set(it) },
                        )
                    }
                    if (isMonet && seedIndex > 0) {
                        OverlayDropdownPreference(
                            title = stringResource(MR.strings.pref_theme_palette_style),
                            items = paletteLabels,
                            selectedIndex = paletteStyle,
                            onSelectedIndexChange = { uiPreferences.themePaletteStyle.set(it) },
                        )
                        OverlayDropdownPreference(
                            title = stringResource(MR.strings.pref_theme_color_spec),
                            items = colorSpecLabels,
                            selectedIndex = colorSpec,
                            onSelectedIndexChange = { uiPreferences.themeColorSpec.set(it) },
                        )
                    }
                }
            }
        }
    }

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
    private fun ThemeModePreview(
        title: String,
        dark: Boolean,
        wide: Boolean,
        isSelected: Boolean,
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
    ) {
        Card(
            modifier = modifier.semantics(mergeDescendants = true) {
                role = Role.RadioButton
                selected = isSelected
            },
            cornerRadius = 26.dp,
            insideMargin = PaddingValues(vertical = 6.dp),
            colors = CardDefaults.defaultColors(color = Color.Transparent),
            onClick = onClick,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .squircleBorder(
                        width = 3.dp,
                        color = if (isSelected) MiuixTheme.colorScheme.primary else Color.Transparent,
                        cornerRadius = 26.dp,
                    )
                    .padding(6.dp),
            ) {
                ThemeModeIllustration(dark = dark, wide = wide)
            }
            Text(
                text = title,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                color = if (isSelected) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceSecondary,
                style = MiuixTheme.textStyles.body2,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            )
        }
    }

    @Composable
    private fun ThemeModeIllustration(
        dark: Boolean,
        wide: Boolean,
        modifier: Modifier = Modifier,
    ) {
        Spacer(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(if (wide) 2f else 1f)
                .squircleClip(20.dp)
                .drawWithCache {
                    val bgBrush = Brush.verticalGradient(ThemeIllustrationGradientColors)
                    val panelColor = if (dark) Color.Black.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.2f)
                    val lineColor = if (dark) {
                        Color.White.copy(alpha = 0.35f)
                    } else {
                        Color(0xFF285ABC).copy(alpha = 0.6f)
                    }
                    onDrawBehind {
                        drawRect(brush = bgBrush)
                        val illustrationWidth = size.width * if (wide) 0.7f else 1f
                        val start = (size.width - illustrationWidth) / 2f
                        val unitX = illustrationWidth / 680f
                        val unitY = size.height / 680f
                        val cornerUnit = minOf(unitX, unitY)
                        val panelSize = Size(584f * unitX, 176f * unitY)
                        val panelCorner = CornerRadius(44f * cornerUnit)
                        val lineCorner = CornerRadius(12f * cornerUnit)
                        val lineX = start + 112f * unitX
                        val lineH = 24f * unitY
                        for (rowTop in ThemeIllustrationRowTops) {
                            drawRoundRect(
                                color = panelColor,
                                topLeft = Offset(start + 48f * unitX, rowTop * unitY),
                                size = panelSize,
                                cornerRadius = panelCorner,
                            )
                            for (j in ThemeIllustrationLineOffsets.indices) {
                                drawRoundRect(
                                    color = lineColor,
                                    topLeft = Offset(lineX, (rowTop + ThemeIllustrationLineOffsets[j]) * unitY),
                                    size = Size(ThemeIllustrationLineWidths[j] * unitX, lineH),
                                    cornerRadius = lineCorner,
                                )
                            }
                        }
                    }
                },
        )
    }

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
                    OverlayDropdownPreference(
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

private val ThemeIllustrationGradientColors = listOf(Color(0xFF406EFF), Color(0xFF55B9FA))
private val ThemeIllustrationRowTops = floatArrayOf(148f, 356f)
private val ThemeIllustrationLineOffsets = floatArrayOf(52f, 100f)
private val ThemeIllustrationLineWidths = floatArrayOf(460f, 312f)
