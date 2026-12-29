package com.jsuyog.zflipcoverwidget.ui

import android.app.Application
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.Display
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jsuyog.zflipcoverwidget.ZFlipCoverApp
import com.jsuyog.zflipcoverwidget.data.AppCatalog
import com.jsuyog.zflipcoverwidget.data.BatteryState
import com.jsuyog.zflipcoverwidget.data.CoverTheme
import com.jsuyog.zflipcoverwidget.data.InstalledAppInfo
import com.jsuyog.zflipcoverwidget.data.StorageHelper
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import com.jsuyog.zflipcoverwidget.service.BatteryMonitor
import com.jsuyog.zflipcoverwidget.service.CoverAccessibilityService
import com.jsuyog.zflipcoverwidget.widget.CoverWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class DeviceStatus(
    val modelName: String = "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
    val isGalaxyZFlip: Boolean = false,
    val hasCoverDisplay: Boolean = false,
    val androidVersion: String = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
    val accessibilityEnabled: Boolean = false,
    val overlayPermissionGranted: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ZFlipCoverApp
    private val repo = app.settingsRepository

    private val _config = MutableStateFlow(WidgetConfig())
    val config: StateFlow<WidgetConfig> = _config.asStateFlow()

    private val _battery = MutableStateFlow(BatteryMonitor.readCurrent(app))
    val battery: StateFlow<BatteryState> = _battery.asStateFlow()

    private val _deviceStatus = MutableStateFlow(readDeviceStatus())
    val deviceStatus: StateFlow<DeviceStatus> = _deviceStatus.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val batteryReceiver = BatteryMonitor.createReceiver { state ->
        _battery.value = state
    }

    init {
        viewModelScope.launch {
            val initial = repo.configFlow.first()
            _config.value = initial
            _loaded.value = true
        }
        viewModelScope.launch(Dispatchers.IO) {
            val apps = AppCatalog.loadLaunchableApps(app)
            _installedApps.value = apps
        }
        app.registerReceiver(batteryReceiver, IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
    }

    override fun onCleared() {
        super.onCleared()
        runCatching { app.unregisterReceiver(batteryReceiver) }
    }

    fun refreshDeviceStatus() {
        _deviceStatus.value = readDeviceStatus()
    }

    private fun readDeviceStatus(): DeviceStatus {
        val model = "${Build.MANUFACTURER} ${Build.MODEL}".trim()
        val isFlip = model.contains("flip", ignoreCase = true) ||
            Build.MODEL.startsWith("SM-F7", ignoreCase = true)
        val dm = app.getSystemService(DisplayManager::class.java)
        val hasSecondary = dm?.displays?.any { it.displayId != Display.DEFAULT_DISPLAY } ?: false
        return DeviceStatus(
            modelName = model,
            isGalaxyZFlip = isFlip,
            hasCoverDisplay = hasSecondary,
            accessibilityEnabled = com.jsuyog.zflipcoverwidget.service.FingerprintSafeLockActivity.canWriteSettings(app),
            overlayPermissionGranted = true
        )
    }

    private val undoStack = ArrayDeque<WidgetConfig>()
    private val redoStack = ArrayDeque<WidgetConfig>()
    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()
    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()
    private var lastUndoPushMs = 0L

    private fun syncUndoRedoState() {
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
    }

    fun updateConfig(transform: (WidgetConfig) -> WidgetConfig) {
        val prev = _config.value
        val next = transform(prev)
        if (next == prev) return
        val now = System.currentTimeMillis()
        if (undoStack.isEmpty() || now - lastUndoPushMs > 380L) {
            undoStack.addLast(prev)
            if (undoStack.size > 30) undoStack.removeFirst()
            lastUndoPushMs = now
        }
        redoStack.clear()
        _config.value = next
        syncUndoRedoState()
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        redoStack.addLast(_config.value)
        _config.value = undoStack.removeLast()
        lastUndoPushMs = 0L
        syncUndoRedoState()
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        undoStack.addLast(_config.value)
        _config.value = redoStack.removeLast()
        lastUndoPushMs = 0L
        syncUndoRedoState()
    }

    fun saveAndApply(refreshWidget: Boolean = true, message: String = "Applied to Cover Screen") {
        val snapshot = _config.value
        viewModelScope.launch {
            repo.saveConfig(snapshot)
            if (refreshWidget) {
                CoverWidgetProvider.updateAllWidgets(app)
            }
            _statusMessage.value = message
        }
    }

    fun applyThemePreset(theme: CoverTheme, saveImmediately: Boolean = true) {
        _config.value = _config.value.withThemePreset(theme)
        if (saveImmediately) {
            saveAndApply(message = "${theme.displayName} theme applied")
        }
    }

    fun completeOnboarding() {
        _config.value = _config.value.copy(onboardingComplete = true)
        saveAndApply(message = "Welcome! Cover widget is ready")
    }

    fun resetOnboarding() {
        _config.value = _config.value.copy(onboardingComplete = false)
        saveAndApply(refreshWidget = false, message = "Onboarding reset")
    }

    fun resetClockDefaults() {
        val current = _config.value
        val preset = WidgetConfig(
            onboardingComplete = current.onboardingComplete,
            hasCustomBackground = current.hasCustomBackground,
            bgVersion = current.bgVersion
        ).withThemePreset(current.theme)
        _config.value = current.copy(
            showTime = true,
            showDate = true,
            showBattery = true,
            timeFont = preset.timeFont,
            timeSizeSp = preset.timeSizeSp,
            timeOpacity = preset.timeOpacity,
            timeColor = preset.timeColor,
            timeOffsetX = preset.timeOffsetX,
            timeOffsetY = preset.timeOffsetY,
            dateFont = preset.dateFont,
            dateSizeSp = preset.dateSizeSp,
            dateOpacity = preset.dateOpacity,
            dateColor = preset.dateColor,
            dateOffsetX = preset.dateOffsetX,
            dateOffsetY = preset.dateOffsetY,
            batteryStyle = preset.batteryStyle,
            batterySizeSp = preset.batterySizeSp,
            batteryOpacity = preset.batteryOpacity,
            batteryColor = preset.batteryColor,
            batteryOffsetX = preset.batteryOffsetX,
            batteryOffsetY = preset.batteryOffsetY,
            openingAnimation = preset.openingAnimation,
            animationSpeed = 1.0f
        )
        _statusMessage.value = "Clock reset to theme defaults"
    }

    fun importBackgroundPhoto(uri: Uri) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                if (StorageHelper.saveRawBackgroundFromUri(app, uri)) {
                    StorageHelper.flattenBackground(app, _config.value)
                } else false
            }
            if (ok) {
                _config.value = _config.value.copy(
                    hasCustomBackground = true,
                    bgVersion = System.currentTimeMillis()
                )
                saveAndApply(message = "Photo imported & preview updated")
            } else {
                _statusMessage.value = "Could not load selected image"
            }
        }
    }

    fun saveBackgroundEdits() {
        viewModelScope.launch {
            val current = _config.value
            if (current.hasCustomBackground) {
                val ok = withContext(Dispatchers.IO) {
                    StorageHelper.flattenBackground(app, current)
                }
                if (ok) {
                    _config.value = current.copy(bgVersion = System.currentTimeMillis())
                }
            }
            saveAndApply(message = "Background saved & applied")
        }
    }

    fun resetBackground() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                StorageHelper.clearCustomBackground(app)
            }
            _config.value = _config.value.copy(
                hasCustomBackground = false,
                bgZoom = 1f,
                bgRotation = 0f,
                bgPanX = 0f,
                bgPanY = 0f,
                bgOpacity = 1f,
                bgDimming = 0.22f,
                bgBorderWidthDp = 0f,
                bgBorderBlur = 0f,
                bgCornerRadiusDp = 24f,
                bgFrameEffect = com.jsuyog.zflipcoverwidget.data.FrameEffect.NONE,
                bgVersion = System.currentTimeMillis()
            )
            saveAndApply(message = "Reset to default wallpaper")
        }
    }

    fun importCustomFont(uri: Uri) {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                StorageHelper.importCustomFont(app, uri)
            }
            if (res != null) {
                _config.value = _config.value.copy(
                    customFontPath = res.first,
                    customFontName = res.second,
                    timeFont = com.jsuyog.zflipcoverwidget.data.ClockFontOption.CUSTOM
                )
                saveAndApply(refreshWidget = false, message = "Font imported: ${res.second}")
            } else {
                _statusMessage.value = "Invalid TTF/OTF font file"
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
