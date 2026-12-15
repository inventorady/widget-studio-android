package com.m3widgetstudio.app.ui.navigation

import android.provider.Settings
import java.net.URLEncoder
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.m3widgetstudio.app.R
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetCategoryGroup
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.ui.M3StudioViewModel
import com.m3widgetstudio.app.ui.components.LauncherGuideSheet
import com.m3widgetstudio.app.ui.screens.about.AboutScreen
import com.m3widgetstudio.app.ui.screens.categories.CategoriesScreen
import com.m3widgetstudio.app.ui.screens.favorites.FavoritesScreen
import com.m3widgetstudio.app.ui.screens.folders.FolderStudioScreen
import com.m3widgetstudio.app.ui.screens.gallery.GalleryScreen
import com.m3widgetstudio.app.ui.screens.home.HomeScreen
import com.m3widgetstudio.app.ui.screens.mywidgets.MyWidgetsScreen
import com.m3widgetstudio.app.ui.screens.search.SearchWidgetStudioScreen
import com.m3widgetstudio.app.ui.screens.settings.FeedbackScreen
import com.m3widgetstudio.app.ui.screens.settings.PrivacyPolicyScreen
import com.m3widgetstudio.app.ui.screens.settings.SettingsScreen
import com.m3widgetstudio.app.ui.screens.settings.TroubleshootingWizardScreen
import com.m3widgetstudio.app.ui.screens.studio.CustomizationStudioScreen
import com.m3widgetstudio.app.ui.screens.templates.TemplateGalleryScreen
import com.m3widgetstudio.app.ui.theme.M3WidgetStudioTheme
import com.m3widgetstudio.app.widget.WidgetUpdateCoordinator

sealed class M3Route(val route: String, val labelRes: Int? = null, val icon: ImageVector? = null) {
    data object Home : M3Route("home", R.string.nav_home, Icons.Rounded.Home)
    data object Gallery : M3Route("gallery?group={group}", R.string.nav_gallery, Icons.Rounded.AutoAwesomeMosaic) {
        fun build(group: WidgetCategoryGroup? = null): String =
            if (group != null) "gallery?group=${URLEncoder.encode(group.name, "UTF-8")}" else "gallery"
    }
    data object Categories : M3Route("categories", R.string.nav_categories, Icons.Rounded.Category)
    data object Favorites : M3Route("favorites", R.string.nav_favorites, Icons.Rounded.Star)
    data object MyWidgets : M3Route("my_widgets", R.string.nav_my_widgets, Icons.Rounded.Bookmarks)
    data object Studio : M3Route("studio?widgetId={widgetId}&category={category}&width={width}&height={height}&appWidgetId={appWidgetId}") {
        fun build(
            widgetId: String? = null,
            category: WidgetCategory? = null,
            widthCells: Int? = null,
            heightCells: Int? = null,
            appWidgetId: Int? = null
        ): String {
            val args = buildList {
                if (!widgetId.isNullOrBlank()) add("widgetId=${URLEncoder.encode(widgetId, "UTF-8")}")
                if (category != null) add("category=${URLEncoder.encode(category.name, "UTF-8")}")
                if (widthCells != null) add("width=$widthCells")
                if (heightCells != null) add("height=$heightCells")
                if (appWidgetId != null && appWidgetId > 0) add("appWidgetId=$appWidgetId")
            }
            return if (args.isEmpty()) "studio" else "studio?${args.joinToString("&")}"
        }
    }
    data object Settings : M3Route("settings", R.string.nav_settings)
    data object About : M3Route("about", R.string.nav_about)
    data object PrivacyPolicy : M3Route("privacy_policy")
    data object Feedback : M3Route("feedback")
    data object FolderStudio : M3Route("folders?folderId={folderId}") {
        fun build(folderId: String? = null): String =
            if (!folderId.isNullOrBlank()) "folders?folderId=${URLEncoder.encode(folderId, "UTF-8")}" else "folders"
    }
    data object TemplateGallery : M3Route("templates")
    data object Troubleshooting : M3Route("troubleshooting")
    data object SearchStudio : M3Route("search_studio?widgetId={widgetId}&appWidgetId={appWidgetId}") {
        fun build(widgetId: String? = null, appWidgetId: Int? = null): String {
            val args = buildList {
                if (!widgetId.isNullOrBlank()) add("widgetId=${URLEncoder.encode(widgetId, "UTF-8")}")
                if (appWidgetId != null && appWidgetId > 0) add("appWidgetId=$appWidgetId")
            }
            return if (args.isEmpty()) "search_studio" else "search_studio?${args.joinToString("&")}"
        }
    }
}

private val BottomTabs = listOf(
    M3Route.Home,
    M3Route.Gallery,
    M3Route.Categories,
    M3Route.Favorites,
    M3Route.MyWidgets
)

@Composable
fun M3WidgetStudioRoot(
    initialWidgetId: String? = null,
    initialAppWidgetId: Int? = null,
    initialFolderId: String? = null,
    openFolderStudio: Boolean = false,
    onDeepLinkHandled: () -> Unit = {},
    vm: M3StudioViewModel = viewModel()
) {
    val uiState by vm.uiState.collectAsState()
    val navController = rememberNavController()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbar = remember { SnackbarHostState() }

    val sysScale = remember(context) {
        runCatching { Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) }.getOrDefault(1f)
    }
    val reducedMotion = uiState.settings.reducedMotion || sysScale == 0f

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, ev ->
            when (ev) {
                Lifecycle.Event.ON_START -> vm.setForegroundActive(true)
                Lifecycle.Event.ON_RESUME -> {
                    vm.setForegroundActive(true)
                    vm.refreshSignals()
                }
                Lifecycle.Event.ON_STOP -> vm.setForegroundActive(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(uiState.bannerMessage) {
        val msg = uiState.bannerMessage
        if (msg != null) {
            snackbar.showSnackbar(msg)
            vm.clearBanner()
        }
    }

    LaunchedEffect(initialWidgetId, initialAppWidgetId, initialFolderId, openFolderStudio) {
        if (openFolderStudio || !initialFolderId.isNullOrBlank()) {
            navController.navigate(M3Route.FolderStudio.build(initialFolderId))
            onDeepLinkHandled()
        } else if (!initialWidgetId.isNullOrBlank() || (initialAppWidgetId != null && initialAppWidgetId > 0)) {
            navController.navigate(M3Route.Studio.build(widgetId = initialWidgetId, appWidgetId = initialAppWidgetId))
            onDeepLinkHandled()
        }
    }

    var guideTarget by remember { mutableStateOf<Pair<Boolean, WidgetConfig?>>(false to null) }

    M3WidgetStudioTheme(
        themeMode = uiState.settings.themeMode,
        dynamicColorEnabled = uiState.settings.dynamicColorEnabled
    ) {
        val backEntry by navController.currentBackStackEntryAsState()
        val curDest = backEntry?.destination
        val showBottom = BottomTabs.any { t ->
            curDest?.hierarchy?.any { it.route?.startsWith(t.route.substringBefore("?")) == true } == true
        }

        if (guideTarget.first) {
            LauncherGuideSheet(
                targetWidget = guideTarget.second,
                supportsDirectPin = WidgetUpdateCoordinator.isPinSupported(context),
                onRequestDirectPin = {
                    guideTarget.second?.let { vm.requestPin(it) }
                    guideTarget = false to null
                },
                onDismiss = { guideTarget = false to null }
            )
        }

        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = {
                if (showBottom) {
                    NavigationBar {
                        BottomTabs.forEach { tab ->
                            val base = tab.route.substringBefore("?")
                            val selected = curDest?.hierarchy?.any { it.route?.startsWith(base) == true } == true
                            val title = tab.labelRes?.let { stringResource(it) } ?: tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route.substringBefore("?")) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { tab.icon?.let { Icon(it, contentDescription = title) } },
                                label = { Text(title, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = M3Route.Home.route,
                modifier = Modifier.padding(innerPadding),
                enterTransition = {
                    if (reducedMotion) fadeIn(tween(80))
                    else fadeIn(tween(220)) + slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(220))
                },
                exitTransition = { fadeOut(tween(if (reducedMotion) 80 else 180)) },
                popEnterTransition = { fadeIn(tween(if (reducedMotion) 80 else 200)) },
                popExitTransition = {
                    if (reducedMotion) fadeOut(tween(80))
                    else fadeOut(tween(180)) + slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(200))
                }
            ) {
                composable(M3Route.Home.route) {
                    HomeScreen(
                        uiState = uiState,
                        onOpenGallery = { navController.navigate(M3Route.Gallery.build()) },
                        onOpenCategories = { navController.navigate(M3Route.Categories.route) },
                        onOpenFavorites = { navController.navigate(M3Route.Favorites.route) },
                        onOpenMyWidgets = { navController.navigate(M3Route.MyWidgets.route) },
                        onOpenSettings = { navController.navigate(M3Route.Settings.route) },
                        onOpenFolderStudio = { navController.navigate(M3Route.FolderStudio.build()) },
                        onOpenTemplates = { navController.navigate(M3Route.TemplateGallery.route) },
                        onOpenTroubleshooting = { navController.navigate(M3Route.Troubleshooting.route) },
                        onOpenSearchStudio = { navController.navigate(M3Route.SearchStudio.build()) },
                        onDismissOnboarding = { vm.dismissOnboarding() },
                        onOpenStudioNew = { cat -> navController.navigate(M3Route.Studio.build(category = cat)) },
                        onEditSavedWidget = { id -> navController.navigate(M3Route.Studio.build(widgetId = id)) },
                        onSelectWallpaperPalette = { vm.setWallpaperPalette(it) },
                        onRefreshWidgets = { vm.refreshAllHomeWidgets() },
                        onShowLauncherGuide = { cfg -> guideTarget = true to cfg }
                    )
                }

                composable(
                    route = M3Route.Gallery.route,
                    arguments = listOf(navArgument("group") { type = NavType.StringType; nullable = true; defaultValue = null })
                ) { entry ->
                    val grpName = entry.arguments?.getString("group")
                    val grp = grpName?.let { runCatching { WidgetCategoryGroup.valueOf(it) }.getOrNull() }
                    GalleryScreen(
                        uiState = uiState,
                        initialGroupFilter = grp,
                        onCustomizeCategory = { cat, w, h ->
                            navController.navigate(M3Route.Studio.build(category = cat, widthCells = w, heightCells = h))
                        }
                    )
                }

                composable(M3Route.Categories.route) {
                    CategoriesScreen(
                        onOpenGroupInGallery = { grp -> navController.navigate(M3Route.Gallery.build(grp)) },
                        onSelectCategoryForStudio = { cat -> navController.navigate(M3Route.Studio.build(category = cat)) }
                    )
                }

                composable(M3Route.Favorites.route) {
                    FavoritesScreen(
                        uiState = uiState,
                        onEditWidget = { id -> navController.navigate(M3Route.Studio.build(widgetId = id)) },
                        onDuplicateWidget = { vm.duplicateWidget(it) },
                        onToggleFavorite = { vm.toggleFavorite(it) },
                        onShowLauncherGuide = { cfg -> guideTarget = true to cfg },
                        onExploreGallery = { navController.navigate(M3Route.Gallery.build()) }
                    )
                }

                composable(M3Route.MyWidgets.route) {
                    MyWidgetsScreen(
                        uiState = uiState,
                        onCreateNew = { cat -> navController.navigate(M3Route.Studio.build(category = cat)) },
                        onEditWidget = { id -> navController.navigate(M3Route.Studio.build(widgetId = id)) },
                        onEditInstance = { id, awId -> navController.navigate(M3Route.Studio.build(widgetId = id, appWidgetId = awId)) },
                        onDuplicateWidget = { vm.duplicateWidget(it) },
                        onToggleFavorite = { vm.toggleFavorite(it) },
                        onDeleteWidget = { vm.deleteWidget(it) },
                        onReassignInstance = { awId, sid -> vm.reassignInstance(awId, sid) },
                        onExportSingleJson = { vm.exportSingleWidgetJson(it) },
                        onShowLauncherGuide = { cfg -> guideTarget = true to cfg },
                        onOpenFolders = { navController.navigate(M3Route.FolderStudio.build()) },
                        onEditFolder = { fId -> navController.navigate(M3Route.FolderStudio.build(fId)) }
                    )
                }

                composable(
                    route = M3Route.Studio.route,
                    arguments = listOf(
                        navArgument("widgetId") { type = NavType.StringType; nullable = true; defaultValue = null },
                        navArgument("category") { type = NavType.StringType; nullable = true; defaultValue = null },
                        navArgument("width") { type = NavType.IntType; defaultValue = -1 },
                        navArgument("height") { type = NavType.IntType; defaultValue = -1 },
                        navArgument("appWidgetId") { type = NavType.IntType; defaultValue = -1 }
                    )
                ) { entry ->
                    val wArg = entry.arguments?.getInt("width")?.takeIf { it > 0 }
                    val hArg = entry.arguments?.getInt("height")?.takeIf { it > 0 }
                    val awIdArg = entry.arguments?.getInt("appWidgetId")?.takeIf { it > 0 }
                    CustomizationStudioScreen(
                        uiState = uiState,
                        widgetId = entry.arguments?.getString("widgetId"),
                        categoryName = entry.arguments?.getString("category"),
                        initialWidthCells = wArg,
                        initialHeightCells = hArg,
                        targetAppWidgetId = awIdArg,
                        compassFlow = vm.compassFlow,
                        onSave = { cfg, _, onSaved ->
                            if (awIdArg != null) vm.saveWidgetForInstance(awIdArg, cfg, onSaved)
                            else vm.saveWidget(cfg, onSaved)
                        },
                        onPin = { cfg -> guideTarget = true to cfg },
                        onMediaAction = { vm.handleMediaAction(it) },
                        onNextQuote = { vm.nextQuote() },
                        onTicTacToeCell = { vm.ticTacToeMove(it) },
                        onTicTacToeReset = { vm.ticTacToeReset() },
                        onRefreshWeather = { city, gps -> vm.refreshWeather(city, gps) },
                        onShiftStack = { delta, count -> vm.shiftStackPage(delta, count) },
                        onToggleHabit = { vm.toggleHabit(it) },
                        onAddHabit = { title, isHabit -> vm.addHabitNote(title, isHabit) },
                        onDeleteHabit = { vm.deleteHabitNote(it) },
                        onAddTodoList = { vm.addTodoList(it) },
                        onAddTodoTask = { lId, title -> vm.addTodoTask(lId, title) },
                        onToggleTodoTask = { vm.toggleTodoTask(it) },
                        onDeleteTodoTask = { vm.deleteTodoTask(it) },
                        onDeleteTodoList = { vm.deleteTodoList(it) },
                        onAddWater = { vm.addWater(it) },
                        onUpdateWaterGoal = { g, u -> vm.updateWaterGoal(g, u) },
                        onResetWaterToday = { vm.resetWaterToday() },
                        onFocusAction = { vm.handleFocusAction(it) },
                        onConfigureFocus = { f, b -> vm.configureFocusDurations(f, b) },
                        onSaveCountdown = { t, e, cHex -> vm.saveCountdown(t, e, cHex) },
                        onDeleteCountdown = { vm.deleteCountdown(it) },
                        onNextCountdown = { vm.shiftCountdown(1) },
                        onSaveAsTemplate = { n, d, cat, cfg -> vm.saveCustomTemplate(n, d, cat, cfg) },
                        onSaveColorTheme = { name, cfg -> vm.saveCustomColorTheme(name, cfg) },
                        onDeleteColorTheme = { vm.deleteCustomColorTheme(it) },
                        onApplyColorThemeToWidgets = { theme, ids -> vm.applyColorThemeToWidgets(theme, ids) },
                        onOpenSearchStudio = {
                            navController.navigate(
                                M3Route.SearchStudio.build(
                                    widgetId = entry.arguments?.getString("widgetId"),
                                    appWidgetId = awIdArg
                                )
                            )
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = M3Route.SearchStudio.route,
                    arguments = listOf(
                        navArgument("widgetId") { type = NavType.StringType; nullable = true; defaultValue = null },
                        navArgument("appWidgetId") { type = NavType.IntType; defaultValue = -1 }
                    )
                ) { entry ->
                    val awIdArg = entry.arguments?.getInt("appWidgetId")?.takeIf { it > 0 }
                    SearchWidgetStudioScreen(
                        uiState = uiState,
                        initialWidgetId = entry.arguments?.getString("widgetId"),
                        targetAppWidgetId = awIdArg,
                        onSaveWidget = { cfg, _, onSaved ->
                            if (awIdArg != null) vm.saveWidgetForInstance(awIdArg, cfg, onSaved)
                            else vm.saveWidget(cfg, onSaved)
                        },
                        onDuplicateWidget = { vm.duplicateWidget(it) },
                        onDeleteWidget = { vm.deleteWidget(it) },
                        onPinWidget = { cfg -> guideTarget = true to cfg },
                        onSetSearchHistoryEnabled = { vm.setSearchHistoryEnabled(it) },
                        onClearSearchHistory = { vm.clearSearchHistory() },
                        onSetDefaultSearchProvider = { vm.setDefaultSearchProvider(it) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(M3Route.Settings.route) {
                    SettingsScreen(
                        uiState = uiState,
                        hasLocationPermission = vm.hasLocationPermission(),
                        hasCalendarPermission = vm.hasCalendarPermission(),
                        hasActivityPermission = vm.hasActivityPermission(),
                        hasBluetoothPermission = vm.hasBluetoothPermission(),
                        hasMediaAccess = vm.hasMediaAccess(),
                        hasUsageAccess = vm.hasUsageAccess(),
                        onSetThemeMode = { vm.setThemeMode(it) },
                        onSetDynamicColor = { vm.setDynamicColorEnabled(it) },
                        onSetLanguage = { vm.setLanguageOption(it) },
                        onSetDefault24Hour = { vm.setDefault24Hour(it) },
                        onSetDefaultCelsius = { vm.setDefaultCelsius(it) },
                        onSetReducedMotion = { vm.setReducedMotion(it) },
                        onRefreshWeather = { city, gps -> vm.refreshWeather(city, gps) },
                        onRefreshSignals = { vm.refreshSignals() },
                        onOpenMediaSettings = { vm.openMediaSettings() },
                        onOpenUsageSettings = { vm.openUsageSettings() },
                        onOpenTroubleshooting = { navController.navigate(M3Route.Troubleshooting.route) },
                        onRefreshWidgets = { vm.refreshAllHomeWidgets() },
                        onExportBackupJson = { vm.exportBackupJson() },
                        onImportBackupJson = { json, restore -> vm.importBackupJson(json, restore) },
                        onOpenPrivacyPolicy = { navController.navigate(M3Route.PrivacyPolicy.route) },
                        onOpenFeedback = { navController.navigate(M3Route.Feedback.route) },
                        onOpenAbout = { navController.navigate(M3Route.About.route) },
                        onBack = { navController.popBackStack() },
                        onShowMessage = { vm.showBanner(it) }
                    )
                }

                composable(M3Route.About.route) {
                    AboutScreen(
                        onOpenLauncherGuide = { guideTarget = true to uiState.allWidgets.firstOrNull() },
                        onOpenPrivacy = { navController.navigate(M3Route.PrivacyPolicy.route) },
                        onOpenFeedback = { navController.navigate(M3Route.Feedback.route) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(M3Route.PrivacyPolicy.route) {
                    PrivacyPolicyScreen(
                        onClearAllLocalData = { vm.clearAllLocalData() },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(M3Route.Feedback.route) {
                    FeedbackScreen(
                        uiState = uiState,
                        onRecordFeedback = { cat, sum, method -> vm.recordFeedback(cat, sum, method) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = M3Route.FolderStudio.route,
                    arguments = listOf(navArgument("folderId") { type = NavType.StringType; nullable = true; defaultValue = null })
                ) { entry ->
                    FolderStudioScreen(
                        uiState = uiState,
                        initialFolderId = entry.arguments?.getString("folderId"),
                        onLoadInstalledApps = { vm.loadInstalledApps() },
                        onSaveFolder = { cfg, onSaved -> vm.saveFolder(cfg, onSaved) },
                        onDuplicateFolder = { vm.duplicateFolder(it) },
                        onDeleteFolder = { vm.deleteFolder(it) },
                        onPinFolder = { vm.pinFolder(it) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(M3Route.TemplateGallery.route) {
                    TemplateGalleryScreen(
                        uiState = uiState,
                        onApplyTemplate = { tpl ->
                            val newCopy = tpl.config.copy(
                                id = java.util.UUID.randomUUID().toString(),
                                name = tpl.name,
                                isPreset = false
                            )
                            vm.saveWidget(newCopy) { saved ->
                                navController.navigate(M3Route.Studio.build(widgetId = saved.id))
                            }
                        },
                        onToggleFavorite = { vm.toggleTemplateFavorite(it) },
                        onDeleteCustom = { vm.deleteCustomTemplate(it) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(M3Route.Troubleshooting.route) {
                    TroubleshootingWizardScreen(
                        isBatteryOptimizationIgnored = vm.isBatteryOptimizationIgnored(),
                        hasBluetoothPermission = vm.hasBluetoothPermission(),
                        hasLocationPermission = vm.hasLocationPermission(),
                        hasCalendarPermission = vm.hasCalendarPermission(),
                        hasActivityPermission = vm.hasActivityPermission(),
                        hasMediaAccess = vm.hasMediaAccess(),
                        hasUsageAccess = vm.hasUsageAccess(),
                        onOpenBatterySettings = { vm.openBatteryOptimizationSettings() },
                        onOpenAppSettings = { vm.openAppDetailsSettings() },
                        onOpenMediaSettings = { vm.openMediaSettings() },
                        onOpenUsageSettings = { vm.openUsageSettings() },
                        onRefreshSignals = { vm.refreshSignals() },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
