package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Gamepad
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.AccountsManagementSheet
import com.example.ui.components.FloatingFpsOverlayPill
import com.example.ui.components.GameDetailLaunchSheet
import com.example.ui.components.GameHubAmbientBackground
import com.example.ui.components.InAppCloudStreamDeck
import com.example.ui.components.LiquidGlassContainer
import com.example.ui.screens.ControllerScreen
import com.example.ui.screens.HubScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PerformanceCloudScreen
import com.example.ui.theme.CloudPlayTheme
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.viewmodel.CloudPlayViewModel

private const val ROUTE_HUB = "hub"
private const val ROUTE_LIBRARY = "library"
private const val ROUTE_PERFORMANCE = "performance"
private const val ROUTE_CONTROLLER = "controller"

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val navTabs = listOf(
    NavTab(ROUTE_HUB, "Hub", Icons.Rounded.Home, Icons.Outlined.Home, "nav_hub"),
    NavTab(ROUTE_LIBRARY, "Library", Icons.Rounded.SportsEsports, Icons.Outlined.SportsEsports, "nav_library"),
    NavTab(ROUTE_PERFORMANCE, "Perf & Pass", Icons.Rounded.Tune, Icons.Outlined.Tune, "nav_performance"),
    NavTab(ROUTE_CONTROLLER, "Gamepad", Icons.Rounded.Gamepad, Icons.Outlined.Gamepad, "nav_controller"),
)

@Composable
fun CloudPlayApp(viewModel: CloudPlayViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    CloudPlayTheme(liquidGlassEnabled = uiState.settings.liquidGlassEnabled) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HUB

        fun navigateTo(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        GameHubAmbientBackground {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 840.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = if (uiState.settings.liquidGlassEnabled) {
                                SlateSurface.copy(alpha = 0.72f)
                            } else {
                                SlateSurface
                            },
                            contentColor = TextPrimary,
                        ) {
                            navTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ElectricCyan,
                                        selectedTextColor = ElectricCyan,
                                        indicatorColor = ElectricCyan.copy(alpha = 0.16f),
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted,
                                    ),
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }

                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        bottomBar = {
                            if (!useNavigationRail) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .navigationBarsPadding()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    LiquidGlassContainer(
                                        shape = RoundedCornerShape(26.dp),
                                        elevated = true,
                                        accentColor = ElectricCyan,
                                        modifier = Modifier.widthIn(max = 560.dp),
                                    ) {
                                        NavigationBar(
                                            containerColor = Color.Transparent,
                                            tonalElevation = 0.dp,
                                            windowInsets = WindowInsets(0, 0, 0, 0),
                                        ) {
                                            navTabs.forEach { tab ->
                                                val selected = currentRoute == tab.route
                                                NavigationBarItem(
                                                    selected = selected,
                                                    onClick = { navigateTo(tab.route) },
                                                    icon = {
                                                        Icon(
                                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                            contentDescription = tab.label,
                                                        )
                                                    },
                                                    label = {
                                                        Text(
                                                            text = tab.label,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            maxLines = 1,
                                                        )
                                                    },
                                                    colors = NavigationBarItemDefaults.colors(
                                                        selectedIconColor = ElectricCyan,
                                                        selectedTextColor = ElectricCyan,
                                                        indicatorColor = ElectricCyan.copy(alpha = 0.18f),
                                                        unselectedIconColor = TextMuted,
                                                        unselectedTextColor = TextMuted,
                                                    ),
                                                    modifier = Modifier.testTag(tab.testTag),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        },
                    ) { innerPadding ->
                        Box(modifier = Modifier.fillMaxSize()) {
                            val screenPadding = PaddingValues(
                                top = innerPadding.calculateTopPadding() +
                                    if (uiState.settings.showFpsOverlay) 36.dp else 0.dp,
                                bottom = innerPadding.calculateBottomPadding(),
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding(),
                            ) {
                                NavHost(
                                    navController = navController,
                                    startDestination = ROUTE_HUB,
                                ) {
                                    composable(ROUTE_HUB) {
                                        HubScreen(
                                            uiState = uiState,
                                            onSelectPlatform = viewModel::selectPlatform,
                                            onToggleLiquidGlass = viewModel::toggleLiquidGlass,
                                            onOpenGame = viewModel::openGameDetail,
                                            onToggleFavorite = viewModel::toggleFavorite,
                                            onRefreshSteam = viewModel::refreshSteamCatalog,
                                            onOpenSubscriptionsAndPerf = { navigateTo(ROUTE_PERFORMANCE) },
                                            onOpenAccounts = viewModel::openAccountsSheet,
                                            contentPadding = screenPadding,
                                        )
                                    }
                                    composable(ROUTE_LIBRARY) {
                                        LibraryScreen(
                                            uiState = uiState,
                                            onSearchChange = viewModel::updateSearchQuery,
                                            onSelectPlatform = viewModel::selectPlatform,
                                            onOpenGame = viewModel::openGameDetail,
                                            onToggleFavorite = viewModel::toggleFavorite,
                                            onOpenAccounts = viewModel::openAccountsSheet,
                                            contentPadding = screenPadding,
                                        )
                                    }
                                    composable(ROUTE_PERFORMANCE) {
                                        PerformanceCloudScreen(
                                            uiState = uiState,
                                            onToggleLiquidGlass = viewModel::toggleLiquidGlass,
                                            onSetShowFpsOverlay = viewModel::setShowFpsOverlay,
                                            onApplyProfile = viewModel::applyPerformanceProfile,
                                            onSetTargetFps = viewModel::setTargetFps,
                                            onSetResolution = viewModel::setResolution,
                                            onSetBitrate = viewModel::setBitrateMbps,
                                            onSetCodec = viewModel::setVideoCodec,
                                            onSetLowLatencyBoost = viewModel::setLowLatencyBoost,
                                            onSetHardwareDecoder = viewModel::setHardwareDecoder,
                                            onSetPsCloudTier = viewModel::setPsCloudTier,
                                            onSetSteamCloudTier = viewModel::setSteamCloudTier,
                                            onRunLatencyProbe = viewModel::runLatencyProbe,
                                            onSaveAccountLinks = viewModel::saveAccountLinks,
                                            onOpenAccounts = viewModel::openAccountsSheet,
                                            contentPadding = screenPadding,
                                        )
                                    }
                                    composable(ROUTE_CONTROLLER) {
                                        ControllerScreen(
                                            uiState = uiState,
                                            onSetControllerLayout = viewModel::setControllerLayout,
                                            onSetVibrationHaptics = viewModel::setVibrationHaptics,
                                            contentPadding = screenPadding,
                                        )
                                    }
                                }
                            }

                            // Live Choreographer FPS Counter Overlay Pill
                            androidx.compose.animation.AnimatedVisibility(
                                visible = uiState.settings.showFpsOverlay && uiState.activeStreamGame == null,
                                enter = fadeIn(),
                                exit = fadeOut(),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .statusBarsPadding()
                                    .padding(top = 6.dp, end = 20.dp),
                            ) {
                                FloatingFpsOverlayPill(
                                    liveFps = uiState.telemetry.liveFps,
                                    frameTimeMs = uiState.telemetry.frameTimeMs,
                                    pingMs = uiState.telemetry.steamPingMs ?: uiState.telemetry.psnPingMs,
                                    profile = uiState.settings.performanceProfile,
                                )
                            }
                        }
                    }
                }
            }

            // Game Detail & Cloud Launch Sheet
            uiState.selectedGameForDetail?.let { selectedGame ->
                GameDetailLaunchSheet(
                    game = selectedGame,
                    uiState = uiState,
                    onDismiss = viewModel::dismissGameDetail,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onLaunchExternal = viewModel::launchExternalProvider,
                    onStartInAppDeck = viewModel::startInAppCloudDeck,
                )
            }

            // Steam & PlayStation Accounts Sheet
            if (uiState.isAccountsSheetVisible) {
                AccountsManagementSheet(
                    uiState = uiState,
                    onDismiss = viewModel::dismissAccountsSheet,
                    onConnectSteam = viewModel::connectSteamAccount,
                    onDisconnectSteam = viewModel::disconnectSteamAccount,
                    onConnectPsn = viewModel::connectPsnAccount,
                    onDisconnectPsn = viewModel::disconnectPsnAccount,
                )
            }

            // Fullscreen In-App GameHub Stream & Virtual DualSense HUD
            val streamGame = uiState.activeStreamGame
            val streamProvider = uiState.activeStreamProvider
            if (streamGame != null && streamProvider != null) {
                InAppCloudStreamDeck(
                    game = streamGame,
                    provider = streamProvider,
                    uiState = uiState,
                    onToggleLiquidGlass = viewModel::toggleLiquidGlass,
                    onToggleFpsOverlay = { viewModel.setShowFpsOverlay(!uiState.settings.showFpsOverlay) },
                    onApplyProfile = viewModel::applyPerformanceProfile,
                    onLaunchExternal = viewModel::launchExternalProvider,
                    onExit = viewModel::stopInAppCloudDeck,
                )
            }
        }
    }
}
