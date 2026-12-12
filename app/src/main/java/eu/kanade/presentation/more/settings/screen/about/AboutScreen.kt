// Adapted from https://github.com/compose-miuix-ui/miuix
// Copyright 2025-2026, compose-miuix-ui contributors, Apache-2.0

package eu.kanade.presentation.more.settings.screen.about

import android.content.Context
import android.text.format.DateFormat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.presentation.components.UpIcon
import eu.kanade.presentation.more.settings.screen.about.effect.BgEffectBackground
import eu.kanade.tachiyomi.BuildConfig
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.data.updater.RELEASE_URL
import eu.kanade.tachiyomi.util.lang.toDateTimestampString
import eu.kanade.tachiyomi.util.system.isFossBuildType
import eu.kanade.tachiyomi.util.system.isNightlyBuildType
import eu.kanade.tachiyomi.util.system.toast
import eu.kanade.tachiyomi.util.system.updaterEnabled
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import logcat.LogPriority
import mihon.app.di.appGraph
import mihon.core.navigation.LocalBackButtonVisibility
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.NewUpdateRoute
import mihon.core.navigation.OpenSourceLicensesRoute
import tachiyomi.core.common.Constants
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.release.interactor.GetApplicationRelease
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.FastScrollLazyColumn
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.miuix.CircularProgressIndicator
import tachiyomi.presentation.core.components.miuix.IconButton
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurBlendMode
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.util.Locale
import kotlin.time.Instant

@Composable
fun AboutScreen() {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val backVisibility = LocalBackButtonVisibility.current
    val navigator = LocalNavigator.current
    var isCheckingUpdates by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val headerHeight = 320.dp
    val headerHeightPx = with(LocalDensity.current) { headerHeight.toPx() }
    val scrollProgress = remember(listState, headerHeightPx) {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) {
                1f
            } else {
                (listState.firstVisibleItemScrollOffset / headerHeightPx).coerceIn(0f, 1f)
            }
        }
    }
    val showTitle by remember { derivedStateOf { scrollProgress.value >= 0.45f } }
    val collapsed by remember { derivedStateOf { scrollProgress.value == 1f } }
    val titleAlpha by animateFloatAsState(if (showTitle) 1f else 0f)
    val backdrop = if (isRuntimeShaderSupported()) rememberLayerBackdrop() else null

    Scaffold(
        topBar = { scrollBehavior ->
            TopAppBar(
                title = stringResource(MR.strings.pref_category_about),
                expandable = false,
                color = if (collapsed) MiuixTheme.colorScheme.surface else Color.Transparent,
                titleColor = MiuixTheme.colorScheme.onSurface.copy(alpha = titleAlpha),
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    if (backVisibility) {
                        IconButton(onClick = { navigator.pop() }) { UpIcon() }
                    }
                },
            )
        },
    ) { contentPadding ->
        BgEffectBackground(
            dynamicBackground = true,
            isFullSize = true,
            modifier = Modifier.fillMaxSize(),
            bgModifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier,
            alpha = { 1f - scrollProgress.value },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .padding(top = contentPadding.calculateTopPadding() + 40.dp)
                    .graphicsLayer {
                        alpha = 1f - (scrollProgress.value / 0.5f).coerceIn(0f, 1f)
                        translationY = -listState.firstVisibleItemScrollOffset.toFloat() * 0.25f
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AboutLogo(backdrop = backdrop)
                Text(
                    text = stringResource(MR.strings.app_name),
                    modifier = Modifier.padding(top = 12.dp, bottom = 5.dp).aboutForegroundBlur(backdrop),
                    fontWeight = FontWeight.Bold,
                    fontSize = 35.sp,
                )
                Text(
                    text = getVersionName(buildTime = null),
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    fontSize = 14.sp,
                )
            }
            FastScrollLazyColumn(
                state = listState,
                contentPadding = contentPadding,
                modifier = Modifier.fillMaxSize(),
            ) {
                item(key = "header") { Spacer(Modifier.height(headerHeight)) }
                item(key = "preferences") {
                    Box {
                        Spacer(Modifier.fillParentMaxHeight())
                        Column {
                            if (updaterEnabled || !BuildConfig.DEBUG) {
                                GlassCard(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                                    if (updaterEnabled) {
                                        ArrowPreference(
                                            title = stringResource(MR.strings.check_for_updates),
                                            endActions = {
                                                AnimatedVisibility(visible = isCheckingUpdates) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(28.dp),
                                                        strokeWidth = 3.dp,
                                                    )
                                                }
                                            },
                                            onClick = {
                                                if (!isCheckingUpdates) {
                                                    scope.launch {
                                                        isCheckingUpdates = true
                                                        checkVersion(
                                                            context = context,
                                                            onAvailableUpdate = { result ->
                                                                navigator.push(
                                                                    NewUpdateRoute(
                                                                        versionName = result.release.version,
                                                                        changelogInfo = result.release.info,
                                                                        releaseLink = result.release.releaseLink,
                                                                        downloadLink = result.release.downloadLink,
                                                                    ),
                                                                )
                                                            },
                                                            onFinish = { isCheckingUpdates = false },
                                                        )
                                                    }
                                                }
                                            },
                                        )
                                    }
                                    if (!BuildConfig.DEBUG) {
                                        ArrowPreference(
                                            title = stringResource(MR.strings.whats_new),
                                            onClick = { uriHandler.openUri(RELEASE_URL) },
                                        )
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                            }
                            GlassCard(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                                ArrowPreference(
                                    title = stringResource(MR.strings.website),
                                    onClick = { uriHandler.openUri("https://mihon.app") },
                                )
                                ArrowPreference(
                                    title = "Discord",
                                    onClick = { uriHandler.openUri(Constants.URL_DISCORD) },
                                )
                                ArrowPreference(
                                    title = "X",
                                    onClick = { uriHandler.openUri("https://x.com/mihonapp") },
                                )
                                ArrowPreference(
                                    title = "Facebook",
                                    onClick = { uriHandler.openUri("https://facebook.com/mihonapp") },
                                )
                                ArrowPreference(
                                    title = "Reddit",
                                    onClick = { uriHandler.openUri("https://www.reddit.com/r/mihonapp") },
                                )
                                ArrowPreference(
                                    title = "GitHub",
                                    onClick = { uriHandler.openUri("https://github.com/mihonapp") },
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            GlassCard(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                                ArrowPreference(
                                    title = stringResource(MR.strings.licenses),
                                    onClick = { navigator.push(OpenSourceLicensesRoute) },
                                )
                                ArrowPreference(
                                    title = stringResource(MR.strings.privacy_policy),
                                    onClick = { uriHandler.openUri("https://mihon.app/privacy/") },
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Modifier.aboutForegroundBlur(backdrop: top.yukonga.miuix.kmp.blur.Backdrop?): Modifier {
    val isDark = MiuixTheme.colorScheme.background.luminance() < 0.5f
    val blendColors = remember(isDark) {
        if (isDark) {
            listOf(
                BlendColorEntry(Color(0xe6a1a1a1), BlurBlendMode.ColorDodge),
                BlendColorEntry(Color(0x4de6e6e6), BlurBlendMode.LinearLight),
                BlendColorEntry(Color(0xff1af500), BlurBlendMode.Lab),
            )
        } else {
            listOf(
                BlendColorEntry(Color(0xcc4a4a4a), BlurBlendMode.ColorBurn),
                BlendColorEntry(Color(0xff4f4f4f), BlurBlendMode.LinearLight),
                BlendColorEntry(Color(0xff1af200), BlurBlendMode.Lab),
            )
        }
    }
    return then(
        if (backdrop != null) {
            Modifier.textureBlur(
                backdrop = backdrop,
                shape = RectangleShape,
                blurRadius = 100f,
                colors = BlurDefaults.blurColors(blendColors = blendColors),
                contentBlendMode = BlendMode.DstIn,
            )
        } else {
            Modifier
        },
    )
}

@Composable
private fun AboutLogo(backdrop: top.yukonga.miuix.kmp.blur.Backdrop?) {
    Icon(
        painter = painterResource(R.drawable.ic_mihon),
        contentDescription = null,
        tint = MiuixTheme.colorScheme.onBackground,
        modifier = Modifier.size(88.dp).aboutForegroundBlur(backdrop),
    )
}

/**
 * Checks version and shows a user prompt if an update is available.
 */
private suspend fun checkVersion(
    context: Context,
    onAvailableUpdate: (GetApplicationRelease.Result.NewUpdate) -> Unit,
    onFinish: () -> Unit,
) {
    val updateChecker = context.appGraph.updateChecker
    withContext(Dispatchers.Main) {
        try {
            when (val result = updateChecker.checkForUpdate(forceCheck = true)) {
                is GetApplicationRelease.Result.NewUpdate -> {
                    onAvailableUpdate(result)
                }
                is GetApplicationRelease.Result.NoNewUpdate -> {
                    context.toast(MR.strings.update_check_no_new_updates)
                }
                is GetApplicationRelease.Result.OsTooOld -> {
                    context.toast(MR.strings.update_check_eol)
                }
            }
        } catch (e: Exception) {
            context.toast(e.message)
            logcat(LogPriority.ERROR, e)
        } finally {
            onFinish()
        }
    }
}

fun getVersionName(buildTime: String?): String {
    return when {
        BuildConfig.DEBUG -> {
            "Debug ${BuildConfig.COMMIT_SHA}".let {
                if (buildTime != null) {
                    "$it ($buildTime)"
                } else {
                    it
                }
            }
        }
        isNightlyBuildType -> {
            "Nightly r${BuildConfig.COMMIT_COUNT}".let {
                if (buildTime != null) {
                    "$it (${BuildConfig.COMMIT_SHA}, $buildTime)"
                } else {
                    "$it (${BuildConfig.COMMIT_SHA})"
                }
            }
        }
        else -> {
            val channel = if (isFossBuildType) "FOSS" else "Stable"
            "$channel v${BuildConfig.VERSION_NAME}".let {
                if (buildTime != null) {
                    "$it ($buildTime)"
                } else {
                    it
                }
            }
        }
    }
}

internal fun getFormattedBuildTime(context: Context): String {
    return try {
        val uiPreferences = context.appGraph.uiPreferences
        Instant.parse(BuildConfig.BUILD_TIME)
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .toDateTimestampString(
                UiPreferences.dateTimeFormat(
                    uiPreferences.dateFormat.get(),
                    uiPreferences.timeFormat.get(),
                    Locale.getDefault(),
                    DateFormat.is24HourFormat(context),
                ),
            )
    } catch (_: Exception) {
        BuildConfig.BUILD_TIME
    }
}
