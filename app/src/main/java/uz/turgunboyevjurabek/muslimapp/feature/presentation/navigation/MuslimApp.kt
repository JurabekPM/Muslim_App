package uz.turgunboyevjurabek.muslimapp.feature.presentation.navigation

import uz.turgunboyevjurabek.muslimapp.core.utils.AppLanguage
import androidx.compose.animation.core.tween
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.screenFadeInMillis
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.screenFadeOutMillis
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.PrayerPrism
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.PrayerPrismPulse
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.PrismSource
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.prayerPrismAccent
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.prayerPrismRefraction
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.rememberPrayerPrismProgress
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.rememberPrismAccent
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.DayOf30Screen
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.Dayof7Screen
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.MainScreen
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.TasbexScreen
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.MenuScreen
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.AppAppearanceScreen
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.AlarmStyleScreen
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.PrayerReminderScreen
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.PrayerAlarmOverlay
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.reminderSubtitle
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.PrayerReminders
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.AppThemeMode
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.AppAppearance
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.HomeStyle
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.preferences.CounterViewModel
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.preferences.MosqueBrowseViewModel
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.PrayerScheduleViewModel
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.preferences.SelectRegionViewModel
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.qibla.QiblaViewModel
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.MuslimAppTheme
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.LocalLightweightRendering
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.prefersLightweightTasbex
import uz.turgunboyevjurabek.muslimapp.feature.data.location.QiblaSensors
import uz.turgunboyevjurabek.muslimapp.feature.data.location.RegionLocationLookup
import uz.turgunboyevjurabek.muslimapp.feature.data.local.MosqueCatalog
import uz.turgunboyevjurabek.muslimapp.feature.data.network.InternetConnection
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.MyTopBar
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.MyBottomNavigationBar
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.CenteredContent
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.MaxListWidth
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.menuPageWidth
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.isTabletWindow
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.schedulePageWidth
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.displayName

@Composable
internal fun MuslimApp(
    reminders: PrayerReminders,
    scheduleViewModel: PrayerScheduleViewModel,
    regionViewModel: SelectRegionViewModel,
    counterViewModel: CounterViewModel,
    qiblaViewModel: QiblaViewModel,
    regionLocationLookup: RegionLocationLookup,
    mosqueCatalog: MosqueCatalog,
    mosqueBrowseViewModel: MosqueBrowseViewModel,
    qiblaSensors: QiblaSensors,
    permissionsManager: PermissionsManager,
    displayRotation: () -> Int,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
) {
    val context = LocalContext.current
    var appearance by remember(context) { mutableStateOf(AppAppearance.load(context)) }
    val darkTheme = when (appearance.mode) {
        AppThemeMode.System -> isSystemInDarkTheme()
        AppThemeMode.Light -> false
        AppThemeMode.Dark -> true
    }
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    MuslimAppTheme(
        darkTheme = darkTheme,
        appearance = appearance,
        updateSystemBars = entry?.destination?.route != AppRoute.APPEARANCE,
    ) {
        val lightweight = LocalLightweightRendering.current
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val chromeBackdrop = rememberHazeState()
            var manualRegionChanged by remember { mutableStateOf(false) }
            val selection by regionViewModel.selection.collectAsStateWithLifecycle()
            val regionSlug = selection?.region?.slug
            var displayedRegion by remember { mutableStateOf<String?>(null) }
            var pendingRegion by remember { mutableStateOf<String?>(null) }
            var regionAccent by remember { mutableIntStateOf(0) }
            var themeAccent by remember { mutableIntStateOf(0) }
            LaunchedEffect(regionSlug) {
                if (regionSlug != null) {
                    if (displayedRegion != null && displayedRegion != regionSlug) pendingRegion = regionSlug
                    displayedRegion = regionSlug
                }
            }
            val confirmRegion: (String) -> Unit = { slug ->
                if (pendingRegion == slug) {
                    pendingRegion = null
                    regionAccent++
                }
            }
            val regionProgress = rememberPrismAccent(regionAccent)
            val themeProgress = rememberPrismAccent(themeAccent)
            val arrivalProgress by PrayerAlarmOverlay.foregroundWave
            var tasbexPulse by remember(entry) { mutableStateOf<Pair<Long, PrismSource>?>(null) }
            val tasbexSource = tasbexPulse?.second ?: PrismSource()
            val tasbexProgress = tasbexPulse?.let { (event, _) ->
                key(event) {
                    rememberPrayerPrismProgress(PrayerPrism.Tasbex) { tasbexPulse = null }
                }
            }
            val hasOwnBars = when (entry?.destination?.route) {
                AppRoute.REGIONS, AppRoute.MOSQUES, AppRoute.REMINDERS, AppRoute.ALARM_STYLE, AppRoute.APPEARANCE -> true
                else -> false
            }

            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .prayerPrismRefraction(
                        if (arrivalProgress != null) PrayerPrism.Arrival else PrayerPrism.Tasbex,
                        arrivalProgress ?: tasbexProgress,
                        if (arrivalProgress != null) PrismSource() else tasbexSource,
                    )
                    .prayerPrismAccent(
                        themeProgress.takeIf { arrivalProgress == null },
                        MaterialTheme.colorScheme.tertiary, "prayer_prism_theme",
                    ),
                topBar = {
                    if (!hasOwnBars) {
                        val route = entry?.destination?.route
                        val connection by scheduleViewModel.connection.collectAsStateWithLifecycle()
                        val refreshing = scheduleViewModel.refreshing(route)?.collectAsStateWithLifecycle()
                        MyTopBar(
                            modifier = Modifier,
                            route = route,
                            region = selection?.region,
                            backdrop = chromeBackdrop,
                            connection = connection,
                            refreshing = refreshing?.value == true,
                            panorama = route == AppRoute.HOME && appearance.home == HomeStyle.Panorama,
                            regionConfirmed = manualRegionChanged,
                            onRegionConfirmationShown = { manualRegionChanged = false },
                            regionPrism = regionProgress,
                            onRegionClick = {
                                navController.navigate(AppRoute.REGIONS) { launchSingleTop = true }
                            },
                            onBackClick = { navController.popBackStack() },
                        )
                    }
                },
                bottomBar = {
                    if (!hasOwnBars) MyBottomNavigationBar(
                        navController = navController,
                        backdrop = chromeBackdrop,
                    )
                }
            ) { innerPadding ->
                val direction = LocalLayoutDirection.current
                val dockPadding = innerPadding.calculateBottomPadding()
                val topPadding = innerPadding.calculateTopPadding()
                Column(
                    modifier = Modifier
                        .padding(
                            start = innerPadding.calculateStartPadding(direction),
                            end = innerPadding.calculateEndPadding(direction),
                        )
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = AppRoute.HOME,
                        enterTransition = {
                            if (lightweight) EnterTransition.None
                            else fadeIn(tween(screenFadeInMillis, delayMillis = screenFadeOutMillis))
                        },
                        exitTransition = { if (lightweight) ExitTransition.None else fadeOut(tween(screenFadeOutMillis)) },
                        predictivePopEnterTransition = {
                            if (lightweight) EnterTransition.None else fadeIn(tween(screenFadeInMillis))
                        },
                        predictivePopExitTransition = {
                            if (lightweight) ExitTransition.None else fadeOut(tween(screenFadeOutMillis))
                        },
                        modifier = Modifier.fillMaxSize()
                            .then(if (lightweight) Modifier else Modifier.hazeSource(chromeBackdrop))
                            .background(MaterialTheme.colorScheme.background),
                    ) {
                        composable(AppRoute.REGIONS) {
                            CenteredContent(if (isTabletWindow()) schedulePageWidth() else MaxListWidth) {
                                RegionSelectionRoute(
                                    viewModel = regionViewModel,
                                    lookupLocation = regionLocationLookup::find,
                                    onManualRegionSaved = { manualRegionChanged = true },
                                    onClose = { navController.popBackStack() },
                                )
                            }
                        }
                        composable(AppRoute.HOME) {
                            MainScreen(
                                selectRegionViewModel = regionViewModel,
                                schedule = scheduleViewModel,
                                bottomPadding = dockPadding,
                                topPadding = topPadding,
                                pendingRegion = pendingRegion.takeIf { entry?.destination?.route == AppRoute.HOME },
                                regionPrism = regionProgress,
                                onRegionScheduleReady = confirmRegion,
                                onNearbyMosques = {
                                    mosqueBrowseViewModel.openNearby()
                                    navController.navigate(AppRoute.MOSQUES) { launchSingleTop = true }
                                },
                                onQibla = {
                                    navController.navigate(AppRoute.QIBLA) { launchSingleTop = true }
                                },
                            )
                        }
                        composable(AppRoute.TASBEX) {
                            val lightweightTasbex = remember(context, lightweight) {
                                lightweight || context.prefersLightweightTasbex()
                            }
                            Box(Modifier.padding(top = topPadding, bottom = dockPadding)) {
                                CompositionLocalProvider(LocalLightweightRendering provides lightweightTasbex) {
                                    TasbexScreen(
                                        viewModel = counterViewModel,
                                        completionProgress = tasbexProgress,
                                        onGoalReached = { origin ->
                                            tasbexPulse = System.nanoTime() to origin
                                        },
                                    )
                                }
                            }
                        }
                        composable(AppRoute.WEEKLY) {
                            CenteredContent(schedulePageWidth()) {
                                Dayof7Screen(
                                    selectRegionViewModel = regionViewModel,
                                    schedule = scheduleViewModel,
                                    bottomPadding = dockPadding,
                                    topPadding = topPadding,
                                    pendingRegion = pendingRegion.takeIf { entry?.destination?.route == AppRoute.WEEKLY },
                                    onRegionScheduleReady = confirmRegion,
                                )
                            }
                        }
                        composable(AppRoute.MONTHLY) {
                            DayOf30Screen(
                                selectRegionViewModel = regionViewModel,
                                schedule = scheduleViewModel,
                                bottomPadding = dockPadding,
                                topPadding = topPadding,
                                pendingRegion = pendingRegion.takeIf { entry?.destination?.route == AppRoute.MONTHLY },
                                onRegionScheduleReady = confirmRegion,
                            )
                        }
                        composable(AppRoute.REMINDERS) {
                            PrayerReminderScreen(reminders, onOpenStyle = {
                                navController.navigate(AppRoute.ALARM_STYLE) { launchSingleTop = true }
                            }) { navController.popBackStack() }
                        }
                        composable(AppRoute.ALARM_STYLE) {
                            CenteredContent(schedulePageWidth()) {
                                AlarmStyleScreen(reminders) { navController.popBackStack() }
                            }
                        }
                        composable(AppRoute.MENU) {
                            val reminderSettings by reminders.settings.collectAsStateWithLifecycle()
                            val reminderStatus by reminders.status.collectAsStateWithLifecycle()
                            androidx.lifecycle.compose.LifecycleResumeEffect(Unit) {
                                reminders.sync()
                                onPauseOrDispose { }
                            }
                            CenteredContent(menuPageWidth()) {
                                MenuScreen(
                                    reminderSummary = reminderSubtitle(reminderSettings, reminderStatus),
                                    onReminders = { navController.navigate(AppRoute.REMINDERS) { launchSingleTop = true } },
                                    appearanceName = stringResource(appearance.palette.label),
                                    onAppearance = { navController.navigate(AppRoute.APPEARANCE) { launchSingleTop = true } },
                                    language = language,
                                    onLanguageChange = onLanguageChange,
                                    topPadding = topPadding,
                                    bottomPadding = dockPadding,
                                )
                            }
                        }
                        composable(AppRoute.APPEARANCE) {
                            AppAppearanceScreen(
                                initial = appearance,
                                region = selection?.region?.displayName(),
                                onApply = { chosen ->
                                    if (chosen != appearance) themeAccent++
                                    chosen.save(context)
                                    appearance = chosen
                                    navController.popBackStack()
                                },
                                onBack = { navController.popBackStack() },
                            )
                        }
                        composable(AppRoute.MOSQUES) {
                            val connection by scheduleViewModel.connection.collectAsStateWithLifecycle()
                            val preferences by mosqueBrowseViewModel.preferences.collectAsStateWithLifecycle()
                            preferences?.let { selection ->
                                NearbyMosquesRoute(
                                    loadCatalog = mosqueCatalog::load,
                                    findDeviceLocation = mosqueBrowseViewModel::findDeviceLocation,
                                    language = language,
                                    darkTheme = darkTheme,
                                    canLoadMap = connection == InternetConnection.Online,
                                    preferences = selection,
                                    onPreferencesChange = mosqueBrowseViewModel::update,
                                    onClose = { navController.popBackStack() },
                                )
                            }
                        }
                        composable(AppRoute.QIBLA) { backStackEntry ->
                            QiblaRoute(
                                lifecycle = backStackEntry.lifecycle,
                                viewModel = qiblaViewModel,
                                sensors = qiblaSensors,
                                permissionsManager = permissionsManager,
                                displayRotation = displayRotation,
                                modifier = Modifier.padding(bottom = dockPadding),
                                topPadding = topPadding,
                            )
                        }
                    }
                }
            }
            if (tasbexProgress != null) {
                PrayerPrismPulse(PrayerPrism.Tasbex, 0xFFFFB54F.toInt(), tasbexProgress,
                    Modifier.fillMaxSize(), tasbexSource)
            }
        }
    }
}
