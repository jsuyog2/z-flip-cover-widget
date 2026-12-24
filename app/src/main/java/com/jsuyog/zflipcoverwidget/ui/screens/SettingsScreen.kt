package com.jsuyog.zflipcoverwidget.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jsuyog.zflipcoverwidget.BuildConfig
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import com.jsuyog.zflipcoverwidget.ui.DeviceStatus
import com.jsuyog.zflipcoverwidget.ui.components.GlassCard
import com.jsuyog.zflipcoverwidget.ui.components.SettingToggleRow
import com.jsuyog.zflipcoverwidget.ui.components.StudioTopBar
import com.jsuyog.zflipcoverwidget.ui.theme.AccentVioletLight
import com.jsuyog.zflipcoverwidget.ui.theme.BgDark
import com.jsuyog.zflipcoverwidget.ui.theme.SuccessGreen
import com.jsuyog.zflipcoverwidget.ui.theme.SurfaceCard
import com.jsuyog.zflipcoverwidget.ui.theme.TextPrimary
import com.jsuyog.zflipcoverwidget.ui.theme.TextSecondary
import com.jsuyog.zflipcoverwidget.ui.theme.WarningAmber

@Composable
fun SettingsScreen(
    config: WidgetConfig,
    deviceStatus: DeviceStatus,
    onRefreshStatus: () -> Unit,
    onUpdateAndSave: ((WidgetConfig) -> WidgetConfig) -> Unit,
    onResetOnboarding: () -> Unit
) {
    val context = LocalContext.current
    var showTroubleshoot by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { onRefreshStatus() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        StudioTopBar(
            title = "Settings",
            subtitle = "Visibility switches, permissions & privacy"
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            GlassCard {
                Text("Cover Screen Visibility", color = AccentVioletLight, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                SettingToggleRow(
                    title = "Show Time",
                    subtitle = "Hidden items take no space or taps",
                    checked = config.showTime,
                    onCheckedChange = { on -> onUpdateAndSave { it.copy(showTime = on) } }
                )
                SettingToggleRow(
                    title = "Show Date",
                    subtitle = if (!config.showTime && !config.showDate) "Alarm tap is now disabled" else "Tap to open alarms",
                    checked = config.showDate,
                    onCheckedChange = { on -> onUpdateAndSave { it.copy(showDate = on) } }
                )
                SettingToggleRow(
                    title = "Show Battery",
                    subtitle = "Uses Android battery broadcast (no polling)",
                    checked = config.showBattery,
                    onCheckedChange = { on -> onUpdateAndSave { it.copy(showBattery = on) } }
                )
                SettingToggleRow(
                    title = "Styled Accessibility Overlay",
                    subtitle = "Enables custom fonts, animations & swipe shortcuts",
                    checked = config.overlayEnabled,
                    onCheckedChange = { on -> onUpdateAndSave { it.copy(overlayEnabled = on) } }
                )
            }

            Spacer(Modifier.height(12.dp))

            GlassCard {
                Text("Permissions Status", color = AccentVioletLight, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                PermissionLinkRow(
                    title = "Accessibility Service",
                    status = if (deviceStatus.accessibilityEnabled) "Active" else "Off",
                    isGood = deviceStatus.accessibilityEnabled
                ) {
                    runCatching { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
                }
                Spacer(Modifier.height(10.dp))
                PermissionLinkRow(
                    title = "Display Over Other Apps",
                    status = if (deviceStatus.overlayPermissionGranted) "Allowed" else "Off",
                    isGood = deviceStatus.overlayPermissionGranted
                ) {
                    runCatching {
                        context.startActivity(
                            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showTroubleshoot = true }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Permission Troubleshooting Guide", color = TextPrimary, fontSize = 14.sp)
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TextSecondary)
                }
            }

            Spacer(Modifier.height(12.dp))

            GlassCard {
                Text("About & Privacy", color = AccentVioletLight, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Version", color = TextSecondary, fontSize = 13.5.sp)
                    Text("v${BuildConfig.VERSION_NAME}", color = TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Privacy guarantee: Selected photos and custom fonts remain strictly on your device. The Accessibility Service has canRetrieveWindowContent=\"false\" and never reads screen content.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onResetOnboarding() }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Run Onboarding Setup Again", color = AccentVioletLight, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = AccentVioletLight)
                }
            }

            Spacer(Modifier.height(18.dp))
        }
    }

    if (showTroubleshoot) {
        AlertDialog(
            onDismissRequest = { showTroubleshoot = false },
            containerColor = SurfaceCard,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("Permission Troubleshooting") },
            text = {
                Text(
                    "• On Samsung One UI, if the Accessibility Service turns off after a reboot or update, open Settings → Accessibility → Installed apps → Z Flip Cover Widget and re-enable it.\n\n" +
                        "• Set Battery usage to \"Unrestricted\" for this app so One UI doesn't pause the cover overlay.\n\n" +
                        "• Add the Z Flip Cover Widget from your cover screen widget picker as the fallback widget underneath the overlay.\n\n" +
                        "• On Android 13+, if Accessibility is greyed out (Restricted setting), open App Info → ⋮ menu → Allow restricted settings."
                )
            },
            confirmButton = {
                TextButton(onClick = { showTroubleshoot = false }) {
                    Text("Got it", color = AccentVioletLight)
                }
            }
        )
    }
}

@Composable
private fun PermissionLinkRow(
    title: String,
    status: String,
    isGood: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = TextPrimary, fontSize = 14.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                status,
                color = if (isGood) SuccessGreen else WarningAmber,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TextSecondary)
        }
    }
}
