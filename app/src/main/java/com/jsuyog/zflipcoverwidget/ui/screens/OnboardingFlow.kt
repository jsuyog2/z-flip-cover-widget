package com.jsuyog.zflipcoverwidget.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jsuyog.zflipcoverwidget.data.BatteryState
import com.jsuyog.zflipcoverwidget.data.CoverTheme
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import com.jsuyog.zflipcoverwidget.ui.DeviceStatus
import com.jsuyog.zflipcoverwidget.ui.components.CoverScreenPreview
import com.jsuyog.zflipcoverwidget.ui.components.GlassCard
import com.jsuyog.zflipcoverwidget.ui.components.PrimaryActionButton
import com.jsuyog.zflipcoverwidget.ui.theme.AccentViolet
import com.jsuyog.zflipcoverwidget.ui.theme.AccentVioletLight
import com.jsuyog.zflipcoverwidget.ui.theme.BgDark
import com.jsuyog.zflipcoverwidget.ui.theme.BorderSubtle
import com.jsuyog.zflipcoverwidget.ui.theme.SuccessGreen
import com.jsuyog.zflipcoverwidget.ui.theme.SurfaceCard
import com.jsuyog.zflipcoverwidget.ui.theme.SurfaceElevated
import com.jsuyog.zflipcoverwidget.ui.theme.TextPrimary
import com.jsuyog.zflipcoverwidget.ui.theme.TextSecondary

@Composable
fun OnboardingFlow(
    config: WidgetConfig,
    battery: BatteryState,
    deviceStatus: DeviceStatus,
    onRefreshStatus: () -> Unit,
    onSelectTheme: (CoverTheme) -> Unit,
    onFinish: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var showConsentFor by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    LaunchedEffect(step) {
        if (step == 2) onRefreshStatus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Step progress dots
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(4) { idx ->
                val active = idx == step
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(6.dp)
                        .width(if (active) 24.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (active) AccentVioletLight else SurfaceElevated)
                )
            }
        }

        AnimatedContent(
            targetState = step,
            modifier = Modifier.weight(1f),
            label = "onboardingStep"
        ) { currentStep ->
            when (currentStep) {
                0 -> WelcomeStep(config, battery)
                1 -> CompatibilityStep(deviceStatus)
                2 -> PermissionsStep(
                    deviceStatus = deviceStatus,
                    onRequestAccessibility = { showConsentFor = "accessibility" },
                    onRequestOverlay = { showConsentFor = "overlay" }
                )
                else -> ThemeSelectionStep(
                    selectedTheme = config.theme,
                    onSelectTheme = onSelectTheme
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (step > 0) {
                TextButton(
                    onClick = { step -= 1 },
                    modifier = Modifier.height(50.dp)
                ) {
                    Text("Back", color = TextSecondary)
                }
            }
            PrimaryActionButton(
                text = when (step) {
                    0 -> "Get Started"
                    1, 2 -> "Continue"
                    else -> "Customize My Cover Screen"
                },
                onClick = {
                    if (step < 3) step += 1 else onFinish()
                },
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showConsentFor != null) {
        val isAcc = showConsentFor == "accessibility"
        AlertDialog(
            onDismissRequest = { showConsentFor = null },
            containerColor = SurfaceCard,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Text(if (isAcc) "Accessibility Permission Disclosure" else "Display Over Other Apps")
            },
            text = {
                Text(
                    if (isAcc) {
                        "Z Flip Cover Widget uses Android's Accessibility Service strictly to:\n\n" +
                            "• Show your custom clock overlay & floating shortcut buttons on the cover screen\n" +
                            "• Perform double-tap / triple-tap screen lock (GLOBAL_ACTION_LOCK_SCREEN)\n\n" +
                            "This service does NOT read screen content, capture keystrokes, or send data off your device."
                    } else {
                        "Overlay permission allows the styled clock, custom fonts, animations, and draggable floating shortcut buttons to appear cleanly above the cover screen fallback widget."
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showConsentFor = null
                    val intent = if (isAcc) {
                        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    } else {
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                    }
                    runCatching { context.startActivity(intent) }
                }) {
                    Text("Agree & Open Settings", color = AccentVioletLight, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConsentFor = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun WelcomeStep(config: WidgetConfig, battery: BatteryState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Z Flip Cover Widget",
            color = AccentVioletLight,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Customize Your Cover",
            color = TextPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(18.dp))

        CoverScreenPreview(
            config = config,
            battery = battery,
            interactive = false,
            modifier = Modifier.fillMaxWidth(0.76f)
        )

        Spacer(Modifier.height(22.dp))
        GlassCard {
            BenefitLine("Custom clock, date, fonts & opening animations")
            BenefitLine("Photo background editor with frame effects")
            BenefitLine("Swipeable floating corner app shortcuts")
            BenefitLine("Double-tap to lock & tap time/date for alarms")
        }
    }
}

@Composable
private fun BenefitLine(text: String) {
    Row(
        modifier = Modifier.padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = AccentVioletLight, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, color = TextPrimary, fontSize = 13.5.sp)
    }
}

@Composable
private fun CompatibilityStep(status: DeviceStatus) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(Color(0x2222C55E))
                .border(2.dp, SuccessGreen, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Smartphone, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(34.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = if (status.isGalaxyZFlip) "Galaxy Z Flip Detected" else "Device Compatibility Check",
            color = TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(status.modelName, color = AccentVioletLight, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(20.dp))

        GlassCard {
            StatusRow("Hardware Check", "Passed")
            Spacer(Modifier.height(8.dp))
            StatusRow("System", status.androidVersion)
            Spacer(Modifier.height(8.dp))
            StatusRow("One UI Cover Support", if (status.hasCoverDisplay || status.isGalaxyZFlip) "Ready" else "Standard Widget Mode")
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "Designed for Galaxy Z Flip5 and newer. Cover-screen behavior and widget dimensions may vary slightly across One UI versions. On non-Flip phones, you can still use the full widget & interactive preview.",
            color = TextSecondary,
            fontSize = 12.5.sp,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun StatusRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextSecondary, fontSize = 13.5.sp)
        Text(value, color = SuccessGreen, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PermissionsStep(
    deviceStatus: DeviceStatus,
    onRequestAccessibility: () -> Unit,
    onRequestOverlay: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Permissions Setup", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            "Each toggle shows an explicit in-app explanation before opening Android Settings. You can also skip and enable them later.",
            color = TextSecondary,
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
        Spacer(Modifier.height(18.dp))

        PermissionCard(
            icon = Icons.Rounded.AccessibilityNew,
            title = "Accessibility Service",
            description = "Lock gesture & floating shortcut button behavior",
            enabled = deviceStatus.accessibilityEnabled,
            onToggle = onRequestAccessibility
        )
        Spacer(Modifier.height(12.dp))
        PermissionCard(
            icon = Icons.Rounded.Layers,
            title = "Display Over Other Apps",
            description = "Styled clock, fonts & opening animation overlay",
            enabled = deviceStatus.overlayPermissionGranted,
            onToggle = onRequestOverlay
        )
        Spacer(Modifier.height(12.dp))
        PermissionCard(
            icon = Icons.Rounded.PhotoLibrary,
            title = "Photo Access",
            description = "Uses Android Photo Picker — no broad storage permission needed!",
            enabled = true,
            onToggle = {}
        )
    }
}

@Composable
private fun PermissionCard(
    icon: ImageVector,
    title: String,
    description: String,
    enabled: Boolean,
    onToggle: () -> Unit
) {
    GlassCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggle() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x287C3AED)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = AccentVioletLight)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = TextPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                Text(description, color = TextSecondary, fontSize = 12.sp)
            }
            Switch(
                checked = enabled,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = AccentViolet,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = SurfaceElevated
                )
            )
        }
    }
}

@Composable
private fun ThemeSelectionStep(
    selectedTheme: CoverTheme,
    onSelectTheme: (CoverTheme) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(Modifier.height(10.dp))
        Text("Choose Starting Theme", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            "Themes style time, date, and battery together. Every element stays fully customizable afterward.",
            color = TextSecondary,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(16.dp))

        CoverTheme.entries.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { theme ->
                    val isSelected = theme == selectedTheme
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(SurfaceCard)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) AccentVioletLight else BorderSubtle,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onSelectTheme(theme) }
                            .padding(14.dp)
                    ) {
                        Text(theme.displayName, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(2.dp))
                        Text(theme.subtitle, color = AccentVioletLight, fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("Battery: ${theme.batteryDescription}", color = TextSecondary, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
