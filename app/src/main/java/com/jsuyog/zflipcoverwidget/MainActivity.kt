package com.jsuyog.zflipcoverwidget

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.jsuyog.zflipcoverwidget.ui.MainViewModel
import com.jsuyog.zflipcoverwidget.ui.components.GlassCard
import com.jsuyog.zflipcoverwidget.ui.components.StudioTopBar
import com.jsuyog.zflipcoverwidget.ui.screens.BackgroundStudioScreen
import com.jsuyog.zflipcoverwidget.ui.screens.ClockStudioScreen
import com.jsuyog.zflipcoverwidget.ui.screens.CoverPreviewScreen
import com.jsuyog.zflipcoverwidget.ui.screens.GestureStudioScreen
import com.jsuyog.zflipcoverwidget.ui.screens.HomeDashboardScreen
import com.jsuyog.zflipcoverwidget.ui.screens.OnboardingFlow
import com.jsuyog.zflipcoverwidget.ui.screens.SettingsScreen
import com.jsuyog.zflipcoverwidget.ui.screens.ShortcutStudioScreen
import com.jsuyog.zflipcoverwidget.ui.screens.ThemesStudioScreen
import com.jsuyog.zflipcoverwidget.ui.theme.AccentViolet
import com.jsuyog.zflipcoverwidget.ui.theme.AccentVioletLight
import com.jsuyog.zflipcoverwidget.ui.theme.BgDark
import com.jsuyog.zflipcoverwidget.ui.theme.SurfaceDark
import com.jsuyog.zflipcoverwidget.ui.theme.TextPrimary
import com.jsuyog.zflipcoverwidget.ui.theme.TextSecondary
import com.jsuyog.zflipcoverwidget.ui.theme.ZFlipCoverWidgetTheme

object Routes {
    const val HOME = "home"
    const val STUDIO = "studio"
    const val THEMES = "themes"
    const val SETTINGS = "settings"
    const val CLOCK_STUDIO = "clock_studio"
    const val BACKGROUND_STUDIO = "background_studio"
    const val SHORTCUT_STUDIO = "shortcut_studio"
    const val GESTURE_STUDIO = "gesture_studio"
    const val PREVIEW = "preview"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent?.action == android.appwidget.AppWidgetManager.ACTION_APPWIDGET_CONFIGURE) {
            val appWidgetId = intent.getIntExtra(
                android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID,
                android.appwidget.AppWidgetManager.INVALID_APPWIDGET_ID
            )
            if (appWidgetId != android.appwidget.AppWidgetManager.INVALID_APPWIDGET_ID) {
                setResult(
                    RESULT_OK,
                    android.content.Intent().putExtra(
                        android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID,
                        appWidgetId
                    )
                )
            }
        }
        com.jsuyog.zflipcoverwidget.service.FingerprintSafeLockActivity.restoreTimeoutIfNeeded(this)
        enableEdgeToEdge()
        setContent {
            ZFlipCoverRoot()
        }
    }
}

@Composable
private fun ZFlipCoverRoot(vm: MainViewModel = viewModel()) {
    val loaded by vm.loaded.collectAsState()
    val config by vm.config.collectAsState()
    val battery by vm.battery.collectAsState()
    val deviceStatus by vm.deviceStatus.collectAsState()
    val installedApps by vm.installedApps.collectAsState()
    val statusMessage by vm.statusMessage.collectAsState()
    val canUndo by vm.canUndo.collectAsState()
    val canRedo by vm.canRedo.collectAsState()

    ZFlipCoverWidgetTheme(themeMode = config.appThemeMode) {
        val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearStatusMessage()
        }
    }

    if (!loaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BgDark),
            contentAlignment = Alignment.Center
        ) {
            Text("Z Flip Cover Widget", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        return@ZFlipCoverWidgetTheme
    }

    if (!config.onboardingComplete) {
        Box(modifier = Modifier.fillMaxSize().background(BgDark).statusBarsPadding()) {
            OnboardingFlow(
                config = config,
                battery = battery,
                deviceStatus = deviceStatus,
                onRefreshStatus = { vm.refreshDeviceStatus() },
                onSelectTheme = { vm.applyThemePreset(it, saveImmediately = false) },
                onFinish = { vm.completeOnboarding() }
            )
        }
        return@ZFlipCoverWidgetTheme
    }

    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.HOME

    // Removed Studio tab — only 3 clean tabs: Home, Themes, Settings
    val showBottomBar = currentRoute in setOf(Routes.HOME, Routes.THEMES, Routes.SETTINGS)

    Scaffold(
        containerColor = BgDark,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 44.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .clip(RoundedCornerShape(30.dp))
                            .background(SurfaceDark)
                            .border(1.dp, com.jsuyog.zflipcoverwidget.ui.theme.BorderSubtle, RoundedCornerShape(30.dp))
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FloatingNavPillItem("Home", Icons.Rounded.Home, currentRoute == Routes.HOME) {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.HOME) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                        FloatingNavPillItem("Themes", Icons.Rounded.Palette, currentRoute == Routes.THEMES) {
                            navController.navigate(Routes.THEMES) { launchSingleTop = true }
                        }
                        FloatingNavPillItem("Settings", Icons.Rounded.Settings, currentRoute == Routes.SETTINGS) {
                            navController.navigate(Routes.SETTINGS) { launchSingleTop = true }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            composable(Routes.HOME) {
                HomeDashboardScreen(
                    config = config,
                    battery = battery,
                    deviceStatus = deviceStatus,
                    onOpenClockStudio = { navController.navigate(Routes.CLOCK_STUDIO) },
                    onOpenBackgroundStudio = { navController.navigate(Routes.BACKGROUND_STUDIO) },
                    onOpenShortcutStudio = { navController.navigate(Routes.SHORTCUT_STUDIO) },
                    onOpenGestureStudio = { navController.navigate(Routes.GESTURE_STUDIO) },
                    onOpenPreview = { navController.navigate(Routes.PREVIEW) },
                    onTogglePreviewMode = { is4x2 -> vm.updateConfig { it.copy(previewMode4x2 = is4x2) } },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onSelectTheme = { vm.applyThemePreset(it) },
                    onApplyToCover = { vm.saveAndApply() }
                )
            }
            composable(Routes.STUDIO) {
                StudioHubScreen(
                    onOpenClock = { navController.navigate(Routes.CLOCK_STUDIO) },
                    onOpenBackground = { navController.navigate(Routes.BACKGROUND_STUDIO) },
                    onOpenShortcuts = { navController.navigate(Routes.SHORTCUT_STUDIO) },
                    onOpenGestures = { navController.navigate(Routes.GESTURE_STUDIO) },
                    onOpenPreview = { navController.navigate(Routes.PREVIEW) }
                )
            }
            composable(Routes.THEMES) {
                ThemesStudioScreen(
                    config = config,
                    battery = battery,
                    onSelectTheme = { vm.applyThemePreset(it) }
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    config = config,
                    deviceStatus = deviceStatus,
                    onRefreshStatus = { vm.refreshDeviceStatus() },
                    onUpdateAndSave = { transform ->
                        vm.updateConfig(transform)
                        vm.saveAndApply(message = "Settings saved")
                    },
                    onResetOnboarding = { vm.resetOnboarding() }
                )
            }
            composable(Routes.CLOCK_STUDIO) {
                ClockStudioScreen(
                    config = config,
                    battery = battery,
                    onUpdate = { vm.updateConfig(it) },
                    onImportFont = { vm.importCustomFont(it) },
                    onReset = { vm.resetClockDefaults() },
                    onSave = { vm.saveAndApply(refreshWidget = false, message = "Clock saved") },
                    onApply = { vm.saveAndApply(message = "Clock applied to Cover Screen") },
                    canUndo = canUndo,
                    canRedo = canRedo,
                    onUndo = { vm.undo() },
                    onRedo = { vm.redo() },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.BACKGROUND_STUDIO) {
                BackgroundStudioScreen(
                    config = config,
                    battery = battery,
                    onUpdate = { vm.updateConfig(it) },
                    onPickPhoto = { vm.importBackgroundPhoto(it) },
                    onSaveBackground = { vm.saveBackgroundEdits() },
                    onResetBackground = { vm.resetBackground() },
                    canUndo = canUndo,
                    canRedo = canRedo,
                    onUndo = { vm.undo() },
                    onRedo = { vm.redo() },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.SHORTCUT_STUDIO) {
                ShortcutStudioScreen(
                    config = config,
                    battery = battery,
                    installedApps = installedApps,
                    onUpdate = { vm.updateConfig(it) },
                    onSave = { vm.saveAndApply(message = "Shortcuts saved & applied") },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.GESTURE_STUDIO) {
                GestureStudioScreen(
                    config = config,
                    installedApps = installedApps,
                    onUpdate = { vm.updateConfig(it) },
                    onSave = { vm.saveAndApply(message = "Gestures saved & applied") },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.PREVIEW) {
                CoverPreviewScreen(
                    config = config,
                    battery = battery,
                    onApply = { vm.saveAndApply(message = "Applied to Cover Screen") },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
    }
}

@Composable
private fun FloatingNavPillItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(androidx.compose.foundation.shape.CircleShape)
            .background(if (selected) TextPrimary else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) SurfaceDark else TextSecondary,
            modifier = Modifier.size(21.dp)
        )
    }
}

@Composable
private fun StudioHubScreen(
    onOpenClock: () -> Unit,
    onOpenBackground: () -> Unit,
    onOpenShortcuts: () -> Unit,
    onOpenGestures: () -> Unit,
    onOpenPreview: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(BgDark)) {
        StudioTopBar(
            title = "Customization Studios",
            subtitle = "Personalize every layer of your cover screen"
        )
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StudioHubCard("Clock Studio", "Typography, TTF/OTF fonts, X/Y position, battery style & animations", Icons.Rounded.AccessTime, onOpenClock)
            StudioHubCard("Background Studio", "Photo picker, crop shapes, feathered blur, borders & frames", Icons.Rounded.Image, onOpenBackground)
            StudioHubCard("Shortcut Studio", "Floating corner buttons, app selector, icons & triggers", Icons.Rounded.TouchApp, onOpenShortcuts)
            StudioHubCard("Gesture Studio", "Double-tap & triple-tap actions with timing buffer", Icons.Rounded.Gesture, onOpenGestures)
            StudioHubCard("Cover Preview", "Interactive Flex Window simulator with live gesture testing", Icons.Rounded.Visibility, onOpenPreview)
        }
    }
}

@Composable
private fun StudioHubCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    GlassCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(Color(0x26F36835)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = AccentVioletLight)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, color = TextSecondary, fontSize = 12.sp)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TextSecondary)
        }
    }
}
