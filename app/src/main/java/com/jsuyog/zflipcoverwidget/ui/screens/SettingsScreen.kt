package com.jsuyog.zflipcoverwidget.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jsuyog.zflipcoverwidget.BuildConfig
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import com.jsuyog.zflipcoverwidget.service.CoverDeviceAdminReceiver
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
    var showHelp by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { onRefreshStatus() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        StudioTopBar(
            title = "Settings",
            subtitle = "UPI & Banking Safe • No Accessibility permission required"
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            GlassCard(paddingDp = 14) {
                Text("Appearance", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    com.jsuyog.zflipcoverwidget.data.AppThemeMode.entries.forEach { mode ->
                        val active = config.appThemeMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                                .background(
                                    if (active) com.jsuyog.zflipcoverwidget.ui.theme.TextPrimary
                                    else com.jsuyog.zflipcoverwidget.ui.theme.SurfaceElevated
                                )
                                .clickable { onUpdateAndSave { it.copy(appThemeMode = mode) } }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.displayName,
                                color = if (active) com.jsuyog.zflipcoverwidget.ui.theme.SurfaceCard else TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            GlassCard(paddingDp = 14) {
                Text("Widget Visibility", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                SettingToggleRow(
                    title = "Show Time",
                    subtitle = "Hidden items take no space or taps",
                    checked = config.showTime,
                    onCheckedChange = { on -> onUpdateAndSave { it.copy(showTime = on) } }
                )
                SettingToggleRow(
                    title = "Show Date",
                    subtitle = if (!config.showTime && !config.showDate) "Clock tap disabled" else "Tap to run configured action",
                    checked = config.showDate,
                    onCheckedChange = { on -> onUpdateAndSave { it.copy(showDate = on) } }
                )
                SettingToggleRow(
                    title = "Show Battery",
                    subtitle = "Uses Android battery broadcast (no polling)",
                    checked = config.showBattery,
                    onCheckedChange = { on -> onUpdateAndSave { it.copy(showBattery = on) } }
                )
            }

            Spacer(Modifier.height(10.dp))

            GlassCard(paddingDp = 12) {
                Text("Permissions (UPI & Bank Safe)", color = AccentVioletLight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                PermissionLinkRow(
                    title = "Accessibility Service",
                    status = "Removed ✓",
                    isGood = true
                ) {}
                Spacer(Modifier.height(8.dp))
                PermissionLinkRow(
                    title = "Fingerprint-Safe Lock (Modify Settings)",
                    status = if (deviceStatus.accessibilityEnabled) "Active ✓" else "Enable ▸",
                    isGood = deviceStatus.accessibilityEnabled
                ) {
                    runCatching {
                        context.startActivity(
                            com.jsuyog.zflipcoverwidget.service.FingerprintSafeLockActivity.buildSettingsIntent(context)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showHelp = true }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Why UPI & Bank Apps Work Now", color = TextPrimary, fontSize = 13.5.sp)
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TextSecondary)
                }
            }

            Spacer(Modifier.height(10.dp))

            GlassCard(paddingDp = 12) {
                Text("About & Privacy", color = AccentVioletLight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Version", color = TextSecondary, fontSize = 13.sp)
                    Text("v${BuildConfig.VERSION_NAME}", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "All photos and custom fonts stay strictly on your device. Accessibility Service and Display Over Other Apps permissions have been completely removed so PhonePe, GPay, Paytm, BHIM & banking apps open normally.",
                    color = TextSecondary,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onResetOnboarding() }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Run Onboarding Setup Again", color = AccentVioletLight, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = AccentVioletLight)
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showHelp) {
        AlertDialog(
            onDismissRequest = { showHelp = false },
            containerColor = SurfaceCard,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("UPI & Banking Compatibility") },
            text = {
                Text(
                    "Starting in v1.0.7, this app no longer uses Android Accessibility Service or Overlay permissions.\n\n" +
                        "• PhonePe, Google Pay, Paytm, BHIM & banking apps will NOT be blocked.\n" +
                        "• Double-tap to Lock Screen uses standard Android Device Admin (optional — only enable it if you want double-tap lock).\n" +
                        "• To uninstall later while Device Admin is active, disable it in Settings → Security → Device admin apps."
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelp = false }) {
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
        Text(title, color = TextPrimary, fontSize = 13.5.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                status,
                color = if (isGood) SuccessGreen else WarningAmber,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TextSecondary)
        }
    }
}
