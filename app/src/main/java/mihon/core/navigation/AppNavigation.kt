package mihon.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import eu.kanade.presentation.more.settings.screen.SettingsAdvancedScreen
import eu.kanade.presentation.more.settings.screen.SettingsAppearanceScreen
import eu.kanade.presentation.more.settings.screen.SettingsBrowseScreen
import eu.kanade.presentation.more.settings.screen.SettingsDataScreen
import eu.kanade.presentation.more.settings.screen.SettingsDownloadScreen
import eu.kanade.presentation.more.settings.screen.SettingsLibraryScreen
import eu.kanade.presentation.more.settings.screen.SettingsMainScreen
import eu.kanade.presentation.more.settings.screen.SettingsReaderScreen
import eu.kanade.presentation.more.settings.screen.SettingsSearchScreen
import eu.kanade.presentation.more.settings.screen.SettingsSecurityScreen
import eu.kanade.presentation.more.settings.screen.SettingsTrackingScreen
import eu.kanade.tachiyomi.ui.home.TopLevelRoute
import eu.kanade.tachiyomi.ui.manga.track.TrackChapterSelectorRoute
import eu.kanade.tachiyomi.ui.manga.track.TrackDateRemoverRoute
import eu.kanade.tachiyomi.ui.manga.track.TrackDateSelectorRoute
import eu.kanade.tachiyomi.ui.manga.track.TrackInfoDialogHomeRoute
import eu.kanade.tachiyomi.ui.manga.track.TrackScoreSelectorRoute
import eu.kanade.tachiyomi.ui.manga.track.TrackStatusSelectorRoute
import eu.kanade.tachiyomi.ui.manga.track.TrackerRemoveRoute
import eu.kanade.tachiyomi.ui.manga.track.TrackerSearchRoute
import kotlinx.serialization.KSerializer
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
import top.yukonga.miuix.kmp.nav.core.NavBackStack
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.NavEntryBuilder
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.navBackStackOf
import top.yukonga.miuix.kmp.nav.core.rememberNavSystemCornerRadius
import top.yukonga.miuix.kmp.nav.transition.NavTransition
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.reflect.KClass

/**
 * Every route that can be saved in a back stack. Miuix persists stacks as polymorphic JSON, so
 * routes from every sealed hierarchy the app pushes (root, tabs, track sheet) are registered here.
 */
private val routeEntries: List<Pair<KClass<out NavKey>, KSerializer<out NavKey>>> = listOf(
    HomeRoute::class to HomeRoute.serializer(),
    DeepLinkRoute::class to DeepLinkRoute.serializer(),
    WebViewRoute::class to WebViewRoute.serializer(),
    MangaNotesRoute::class to MangaNotesRoute.serializer(),
    MangaRoute::class to MangaRoute.serializer(),
    GlobalSearchRoute::class to GlobalSearchRoute.serializer(),
    UpcomingRoute::class to UpcomingRoute.serializer(),
    BrowseSourceRoute::class to BrowseSourceRoute.serializer(),
    ExtensionDetailsRoute::class to ExtensionDetailsRoute.serializer(),
    ExtensionFilterRoute::class to ExtensionFilterRoute.serializer(),
    MigrateMangaRoute::class to MigrateMangaRoute.serializer(),
    MigrateSearchRoute::class to MigrateSearchRoute.serializer(),
    MigrateSourceSearchRoute::class to MigrateSourceSearchRoute.serializer(),
    MigrationConfigRoute::class to MigrationConfigRoute.serializer(),
    MigrationListRoute::class to MigrationListRoute.serializer(),
    SourcesFilterRoute::class to SourcesFilterRoute.serializer(),
    SourcePreferencesRoute::class to SourcePreferencesRoute.serializer(),
    CategoryRoute::class to CategoryRoute.serializer(),
    DownloadQueueRoute::class to DownloadQueueRoute.serializer(),
    NewUpdateRoute::class to NewUpdateRoute.serializer(),
    OnboardingRoute::class to OnboardingRoute.serializer(),
    StatsRoute::class to StatsRoute.serializer(),
    SupportUsRoute::class to SupportUsRoute.serializer(),
    AboutRoute::class to AboutRoute.serializer(),
    BackupSchemaRoute::class to BackupSchemaRoute.serializer(),
    ClearDatabaseRoute::class to ClearDatabaseRoute.serializer(),
    CreateBackupRoute::class to CreateBackupRoute.serializer(),
    DebugInfoRoute::class to DebugInfoRoute.serializer(),
    ExtensionStoresRoute::class to ExtensionStoresRoute.serializer(),
    OpenSourceLicensesRoute::class to OpenSourceLicensesRoute.serializer(),
    RestoreBackupRoute::class to RestoreBackupRoute.serializer(),
    SettingsSearchRoute::class to SettingsSearchRoute.serializer(),
    WorkerInfoRoute::class to WorkerInfoRoute.serializer(),
    SettingsMainScreen::class to SettingsMainScreen.serializer(),
    SettingsAdvancedScreen::class to SettingsAdvancedScreen.serializer(),
    SettingsAppearanceScreen::class to SettingsAppearanceScreen.serializer(),
    SettingsBrowseScreen::class to SettingsBrowseScreen.serializer(),
    SettingsDataScreen::class to SettingsDataScreen.serializer(),
    SettingsDownloadScreen::class to SettingsDownloadScreen.serializer(),
    SettingsLibraryScreen::class to SettingsLibraryScreen.serializer(),
    SettingsReaderScreen::class to SettingsReaderScreen.serializer(),
    SettingsSecurityScreen::class to SettingsSecurityScreen.serializer(),
    SettingsTrackingScreen::class to SettingsTrackingScreen.serializer(),
    TrackInfoDialogHomeRoute::class to TrackInfoDialogHomeRoute.serializer(),
    TrackChapterSelectorRoute::class to TrackChapterSelectorRoute.serializer(),
    TrackDateRemoverRoute::class to TrackDateRemoverRoute.serializer(),
    TrackDateSelectorRoute::class to TrackDateSelectorRoute.serializer(),
    TrackScoreSelectorRoute::class to TrackScoreSelectorRoute.serializer(),
    TrackStatusSelectorRoute::class to TrackStatusSelectorRoute.serializer(),
    TrackerRemoveRoute::class to TrackerRemoveRoute.serializer(),
    TrackerSearchRoute::class to TrackerSearchRoute.serializer(),
    TopLevelRoute.Library::class to TopLevelRoute.Library.serializer(),
    TopLevelRoute.Updates::class to TopLevelRoute.Updates.serializer(),
    TopLevelRoute.History::class to TopLevelRoute.History.serializer(),
    TopLevelRoute.Browse::class to TopLevelRoute.Browse.serializer(),
    TopLevelRoute.More::class to TopLevelRoute.More.serializer(),
)

private val NavKeyPolymorphicSerializer = PolymorphicSerializer(NavKey::class)

private val appNavJson = Json {
    ignoreUnknownKeys = true
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            routeEntries.forEach { (keyClass, serializer) ->
                @Suppress("UNCHECKED_CAST")
                subclass(keyClass as KClass<NavKey>, serializer as KSerializer<NavKey>)
            }
        }
    }
}

private val appNavSaver: Saver<NavBackStack, String> = Saver(
    save = { stack ->
        appNavJson.encodeToString(ListSerializer(NavKeyPolymorphicSerializer), stack.toList())
    },
    restore = { encoded ->
        appNavJson.decodeFromString(ListSerializer(NavKeyPolymorphicSerializer), encoded).toMutableStateList()
    },
)

@Composable
fun rememberNavigator(root: NavKey): Navigator {
    val backStack = rememberSaveable(saver = appNavSaver) { navBackStackOf(root) }
    return remember(backStack) { Navigator(backStack) }
}

@Composable
fun NavigatorDisplay(
    navigator: Navigator,
    modifier: Modifier = Modifier,
    transition: NavTransition = NavTransitions.MiuixDefault,
    effects: NavDisplayEffects = NavDisplayEffects(
        cornerClipRadius = rememberNavSystemCornerRadius(),
        blockInputDuringTransition = true,
        backdropColor = MiuixTheme.colorScheme.surface,
    ),
    content: NavEntryBuilder.() -> Unit,
) {
    NavDisplay(
        backStack = navigator.backStack,
        modifier = modifier,
        onBack = { navigator.pop() },
        transition = transition,
        effects = effects,
        content = content,
    )
}
