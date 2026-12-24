package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.CommandUiState
import com.example.ui.components.ActionConfirmationDialog
import com.example.ui.components.CinematicBootOverlay
import com.example.ui.screens.ApiVaultScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ControlCenterScreen
import com.example.ui.screens.CoreHudScreen
import com.example.ui.screens.MemoryVaultScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.PrivacyDashboardScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.VoiceStudioScreen
import com.example.ui.screens.YouTubeStudioScreen
import com.example.ui.theme.CarbonGlass
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.TitaniumWhite
import com.example.ui.theme.UltronTheme
import com.example.ui.viewmodel.MainViewModel

private const val ROUTE_CORE = "core"
private const val ROUTE_VOICE = "voice"
private const val ROUTE_CONTROL = "control"
private const val ROUTE_MEMORY = "memory"
private const val ROUTE_MORE = "more"
private const val ROUTE_YOUTUBE = "youtube_studio"
private const val ROUTE_API_VAULT = "api_vault"
private const val ROUTE_PRIVACY = "privacy"
private const val ROUTE_PROFILE = "profile"

private data class NavTab(
    val route: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
)

private val primaryTabs = listOf(
    NavTab(ROUTE_CORE, "Core", Icons.Rounded.Radar, Icons.Outlined.Radar),
    NavTab(ROUTE_VOICE, "Voice", Icons.Rounded.GraphicEq, Icons.Outlined.GraphicEq),
    NavTab(ROUTE_CONTROL, "Control", Icons.Rounded.AccessibilityNew, Icons.Outlined.AccessibilityNew),
    NavTab(ROUTE_MEMORY, "Memory", Icons.Rounded.Memory, Icons.Outlined.Memory),
    NavTab(ROUTE_MORE, "Hub", Icons.Rounded.GridView, Icons.Outlined.GridView)
)

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            UltronTheme {
                UltronRoot(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshTelemetry()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UltronRoot(viewModel: MainViewModel) {
    var showBoot by remember { mutableStateOf(true) }

    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val hasLocalAccount by viewModel.hasLocalAccount.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val reactorState by viewModel.reactorState.collectAsStateWithLifecycle()
    val commandState by viewModel.commandState.collectAsStateWithLifecycle()
    val networkStatus by viewModel.networkStatus.collectAsStateWithLifecycle()
    val batteryStatus by viewModel.batteryStatus.collectAsStateWithLifecycle()
    val flashlightOn by viewModel.flashlightOn.collectAsStateWithLifecycle()
    val accessibility by viewModel.accessibilitySnapshot.collectAsStateWithLifecycle()
    val wakeRunning by viewModel.wakeWordRunning.collectAsStateWithLifecycle()
    val overlayVisible by viewModel.overlayVisible.collectAsStateWithLifecycle()
    val lastHeard by viewModel.lastHeardTranscript.collectAsStateWithLifecycle()
    val micLevel by viewModel.micRmsLevel.collectAsStateWithLifecycle()
    val voices by viewModel.ttsVoices.collectAsStateWithLifecycle()
    val ttsSpeaking by viewModel.ttsSpeaking.collectAsStateWithLifecycle()
    val ttsReady by viewModel.ttsReady.collectAsStateWithLifecycle()
    val memories by viewModel.memories.collectAsStateWithLifecycle()
    val recentCommands by viewModel.recentCommands.collectAsStateWithLifecycle()
    val creatorProjects by viewModel.creatorProjects.collectAsStateWithLifecycle()
    val isGeneratingBlueprint by viewModel.isGeneratingBlueprint.collectAsStateWithLifecycle()
    val exportedMemoryJson by viewModel.exportedMemoryJson.collectAsStateWithLifecycle()
    val apiEntries by viewModel.apiEntries.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        if (!profile.isSignedIn) {
            AuthScreen(
                hasLocalAccount = hasLocalAccount,
                authError = authError,
                aiNotice = viewModel.aiNotice,
                onRegister = viewModel::registerLocalProfile,
                onLogin = viewModel::loginLocalProfile,
                onQuickEnter = viewModel::enterQuickLocalSession,
                onClearError = viewModel::clearAuthError
            )
        } else {
            val navController = rememberNavController()
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route ?: ROUTE_CORE
            val isSubRoute = currentRoute in setOf(ROUTE_YOUTUBE, ROUTE_API_VAULT, ROUTE_PRIVACY, ROUTE_PROFILE)

            fun navigateTab(route: String) {
                navController.navigate(route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Image(
                    painter = painterResource(id = R.drawable.img_core_backdrop_1798036318244),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alpha = 0.65f
                )

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        if (isSubRoute) {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = when (currentRoute) {
                                            ROUTE_YOUTUBE -> "YOUTUBE STUDIO"
                                            ROUTE_API_VAULT -> "API VAULT"
                                            ROUTE_PRIVACY -> "PRIVACY & CONTROL"
                                            ROUTE_PROFILE -> "PROFILE"
                                            else -> "ULTRON"
                                        },
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TitaniumWhite
                                    )
                                },
                                navigationIcon = {
                                    IconButton(onClick = { navController.popBackStack() }) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = "Navigate back",
                                            tint = TitaniumWhite
                                        )
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(containerColor = CarbonGlass.copy(alpha = 0.85f))
                            )
                        }
                    },
                    bottomBar = {
                        if (!useRail && !isSubRoute) {
                            NavigationBar(
                                containerColor = CarbonGlass.copy(alpha = 0.96f),
                                tonalElevation = 0.dp
                            ) {
                                primaryTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = {
                                            Text(tab.label, style = MaterialTheme.typography.labelSmall)
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = LaserCrimson,
                                            selectedTextColor = TitaniumWhite,
                                            indicatorColor = LaserCrimson.copy(alpha = 0.18f),
                                            unselectedIconColor = SlateMuted,
                                            unselectedTextColor = SlateMuted
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail && !isSubRoute) {
                            NavigationRail(
                                containerColor = CarbonGlass.copy(alpha = 0.92f),
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                primaryTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = LaserCrimson,
                                            selectedTextColor = TitaniumWhite,
                                            indicatorColor = LaserCrimson.copy(alpha = 0.18f),
                                            unselectedIconColor = SlateMuted,
                                            unselectedTextColor = SlateMuted
                                        )
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = ROUTE_CORE,
                                modifier = Modifier.widthIn(max = 760.dp)
                            ) {
                                composable(ROUTE_CORE) {
                                    CoreHudScreen(
                                        profile = profile,
                                        reactorState = reactorState,
                                        commandState = commandState,
                                        networkStatus = networkStatus,
                                        batteryStatus = batteryStatus,
                                        accessibility = accessibility,
                                        wakeWordRunning = wakeRunning,
                                        overlayVisible = overlayVisible,
                                        micRmsLevel = micLevel,
                                        lastHeard = lastHeard,
                                        aiNotice = viewModel.aiNotice,
                                        isCloudAiAvailable = viewModel.isCloudAiAvailable,
                                        onSubmitCommand = viewModel::submitCommand,
                                        onStartWakeWord = viewModel::startWakeWordService,
                                        onStopWakeWord = viewModel::stopWakeWordService,
                                        onToggleOverlay = viewModel::toggleFloatingOverlay,
                                        onEmergencyStop = viewModel::emergencyStop,
                                        onOpenControl = { navigateTab(ROUTE_CONTROL) },
                                        onOpenVoice = { navigateTab(ROUTE_VOICE) },
                                        onOpenMemory = { navigateTab(ROUTE_MEMORY) },
                                        onOpenYouTube = { navController.navigate(ROUTE_YOUTUBE) },
                                        onOpenApiVault = { navController.navigate(ROUTE_API_VAULT) }
                                    )
                                }

                                composable(ROUTE_VOICE) {
                                    VoiceStudioScreen(
                                        profile = profile,
                                        voices = voices,
                                        isSpeaking = ttsSpeaking,
                                        isTtsReady = ttsReady,
                                        onSelectEmotion = { viewModel.selectEmotion(it) },
                                        onSaveVoiceSettings = viewModel::updateVoiceSettings,
                                        onPreviewVoice = { viewModel.previewVoice() },
                                        onStopSpeaking = viewModel::stopSpeaking
                                    )
                                }

                                composable(ROUTE_CONTROL) {
                                    ControlCenterScreen(
                                        snapshot = accessibility,
                                        recentCommands = recentCommands,
                                        flashlightOn = flashlightOn,
                                        onOpenAccessibilitySettings = viewModel::openAccessibilitySettings,
                                        onRefreshScreen = viewModel::refreshTelemetry,
                                        onToggleFlashlight = viewModel::toggleFlashlight,
                                        onBack = { viewModel.triggerBack() },
                                        onHome = { viewModel.triggerHome() },
                                        onScrollDown = { viewModel.triggerScroll(true) },
                                        onScrollUp = { viewModel.triggerScroll(false) },
                                        onOpenYouTube = { viewModel.openYouTube() },
                                        onOpenYouTubeStudio = { viewModel.openYouTubeStudio() },
                                        onOpenWhatsApp = { viewModel.openWhatsApp() },
                                        onOpenChrome = { viewModel.openChrome() },
                                        onOpenSettings = { viewModel.openSystemSettings() },
                                        onSubmitDialConfirm = { viewModel.submitCommand("Call contact") },
                                        onSubmitWhatsAppDraft = { viewModel.submitCommand("WhatsApp Rahul ko Hello bhejo") },
                                        onClickNode = { viewModel.clickNode(it) }
                                    )
                                }

                                composable(ROUTE_MEMORY) {
                                    MemoryVaultScreen(
                                        memories = memories,
                                        exportedJson = exportedMemoryJson,
                                        onAddMemory = viewModel::addMemory,
                                        onUpdateMemory = viewModel::updateMemory,
                                        onTogglePin = viewModel::toggleMemoryPin,
                                        onDeleteMemory = viewModel::deleteMemory,
                                        onExportJson = viewModel::exportMemories,
                                        onClearExportedJson = viewModel::clearExportedJson,
                                        onRestoreJson = viewModel::restoreMemories
                                    )
                                }

                                composable(ROUTE_MORE) {
                                    MoreHubScreen(
                                        onOpenYouTube = { navController.navigate(ROUTE_YOUTUBE) },
                                        onOpenApiVault = { navController.navigate(ROUTE_API_VAULT) },
                                        onOpenPrivacy = { navController.navigate(ROUTE_PRIVACY) },
                                        onOpenProfile = { navController.navigate(ROUTE_PROFILE) }
                                    )
                                }

                                composable(ROUTE_YOUTUBE) {
                                    YouTubeStudioScreen(
                                        profile = profile,
                                        projects = creatorProjects,
                                        isGenerating = isGeneratingBlueprint,
                                        aiNotice = viewModel.aiNotice,
                                        isCloudAiAvailable = viewModel.isCloudAiAvailable,
                                        onUpdateConfig = viewModel::updateYouTubeConfig,
                                        onGenerateBlueprint = viewModel::generateCreatorBlueprint,
                                        onDeleteProject = viewModel::deleteCreatorProject,
                                        onOpenYouTube = { viewModel.openYouTube() },
                                        onOpenYouTubeStudio = { viewModel.openYouTubeStudio() }
                                    )
                                }

                                composable(ROUTE_API_VAULT) {
                                    ApiVaultScreen(
                                        entries = apiEntries,
                                        aiNotice = viewModel.aiNotice,
                                        onSaveKey = viewModel::saveApiKey,
                                        onRemoveKey = viewModel::removeApiKey,
                                        onVerifyKey = viewModel::testApiVaultEntry,
                                        onAddProvider = viewModel::addCustomApiProvider
                                    )
                                }

                                composable(ROUTE_PRIVACY) {
                                    PrivacyDashboardScreen(
                                        profile = profile,
                                        accessibility = accessibility,
                                        wakeWordRunning = wakeRunning,
                                        canDrawOverlays = viewModel.canDrawOverlays(),
                                        memoryCount = memories.size,
                                        commandCount = recentCommands.size,
                                        onToggleExternalScreenText = viewModel::updateExternalScreenTextAllowed,
                                        onToggleConfirmSensitive = viewModel::updateConfirmSensitiveActions,
                                        onOpenAccessibilitySettings = viewModel::openAccessibilitySettings,
                                        onOpenOverlaySettings = viewModel::openOverlaySettings,
                                        onOpenAppDetails = viewModel::openAppDetails,
                                        onClearCommandLogs = viewModel::clearCommandLogs,
                                        onEmergencyStop = viewModel::emergencyStop
                                    )
                                }

                                composable(ROUTE_PROFILE) {
                                    ProfileScreen(
                                        profile = profile,
                                        onSaveName = viewModel::updateDisplayName,
                                        onSelectLanguage = viewModel::updateLanguage,
                                        onUpdateAutoHideSec = viewModel::updateAutoHideOverlaySec,
                                        onSignOut = viewModel::signOut
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Mandatory Confirmation Gate for Sensitive Actions
        val pending = commandState
        if (pending is CommandUiState.AwaitingConfirmation) {
            ActionConfirmationDialog(
                plan = pending.plan,
                onConfirm = viewModel::confirmPendingPlan,
                onCancel = viewModel::cancelPendingPlan
            )
        }

        if (showBoot) {
            CinematicBootOverlay(onFinished = { showBoot = false })
        }
    }
}
