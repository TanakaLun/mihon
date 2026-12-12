package eu.kanade.presentation.more.onboarding

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.getSystemService
import androidx.core.net.toUri
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import eu.kanade.presentation.util.rememberRequestPackageInstallsPermissionState
import eu.kanade.tachiyomi.util.system.launchRequestPackageInstallsPermission
import eu.kanade.tachiyomi.util.system.startActivityOrToast
import eu.kanade.tachiyomi.util.system.telemetryIncluded
import mihon.app.di.appGraph
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Check
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

internal class PermissionStep : OnboardingStep {

    private var notificationGranted by mutableStateOf(false)
    private var batteryGranted by mutableStateOf(false)

    override val isComplete: Boolean = true

    @Composable
    override fun Content() {
        val context = LocalContext.current
        val privacyPreferences = remember { context.appGraph.privacyPreferences }
        val lifecycleOwner = LocalLifecycleOwner.current

        val installGranted = rememberRequestPackageInstallsPermissionState()

        DisposableEffect(lifecycleOwner.lifecycle) {
            val observer = object : DefaultLifecycleObserver {
                override fun onResume(owner: LifecycleOwner) {
                    notificationGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                            PackageManager.PERMISSION_GRANTED
                    } else {
                        true
                    }
                    batteryGranted = context.getSystemService<PowerManager>()!!
                        .isIgnoringBatteryOptimizations(context.packageName)
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                PermissionPreference(
                    title = stringResource(MR.strings.onboarding_permission_install_apps),
                    summary = stringResource(MR.strings.onboarding_permission_install_apps_description),
                    granted = installGranted,
                    onClick = { context.launchRequestPackageInstallsPermission() },
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val permissionRequester = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestPermission(),
                        onResult = { notificationGranted = it },
                    )
                    PermissionPreference(
                        title = stringResource(MR.strings.onboarding_permission_notifications),
                        summary = stringResource(MR.strings.onboarding_permission_notifications_description),
                        granted = notificationGranted,
                        onClick = { permissionRequester.launch(Manifest.permission.POST_NOTIFICATIONS) },
                    )
                }
                PermissionPreference(
                    title = stringResource(MR.strings.onboarding_permission_ignore_battery_opts),
                    summary = stringResource(MR.strings.onboarding_permission_ignore_battery_opts_description),
                    granted = batteryGranted,
                    onClick = {
                        @SuppressLint("BatteryLife")
                        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                            data = "package:${context.packageName}".toUri()
                        }
                        context.startActivityOrToast(intent, MR.strings.battery_optimization_setting_activity_not_found)
                    },
                )
            }
            if (telemetryIncluded) {
                val crashlyticsPref = privacyPreferences.crashlytics
                val crashlytics by crashlyticsPref.collectAsState()
                val analyticsPref = privacyPreferences.analytics
                val analytics by analyticsPref.collectAsState()

                Card(modifier = Modifier.fillMaxWidth()) {
                    SwitchPreference(
                        title = stringResource(MR.strings.onboarding_permission_crashlytics),
                        summary = stringResource(MR.strings.onboarding_permission_crashlytics_description),
                        checked = crashlytics,
                        onCheckedChange = crashlyticsPref::set,
                    )
                    SwitchPreference(
                        title = stringResource(MR.strings.onboarding_permission_analytics),
                        summary = stringResource(MR.strings.onboarding_permission_analytics_description),
                        checked = analytics,
                        onCheckedChange = analyticsPref::set,
                    )
                }
            }
        }
    }

    @Composable
    private fun PermissionPreference(
        title: String,
        summary: String,
        granted: Boolean,
        onClick: () -> Unit,
    ) {
        if (granted) {
            BasicComponent(
                title = title,
                summary = summary,
                endActions = {
                    Icon(
                        imageVector = MaterialSymbols.Rounded.Check,
                        contentDescription = stringResource(MR.strings.completed),
                        tint = MiuixTheme.colorScheme.primary,
                    )
                },
            )
        } else {
            ArrowPreference(
                title = title,
                summary = summary,
                onClick = onClick,
            )
        }
    }
}
