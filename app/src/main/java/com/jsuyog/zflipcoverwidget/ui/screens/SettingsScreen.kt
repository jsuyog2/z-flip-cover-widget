package com.jsuyog.zflipcoverwidget.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jsuyog.zflipcoverwidget.BuildConfig
import com.jsuyog.zflipcoverwidget.data.AppThemeMode
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import com.jsuyog.zflipcoverwidget.service.FingerprintSafeLockActivity
import com.jsuyog.zflipcoverwidget.ui.DeviceStatus
import com.jsuyog.zflipcoverwidget.ui.components.SettingToggleRow
import com.jsuyog.zflipcoverwidget.ui.theme.AccentViolet
import com.jsuyog.zflipcoverwidget.ui.theme.AccentVioletLight
import com.jsuyog.zflipcoverwidget.ui.theme.BgDark
import com.jsuyog.zflipcoverwidget.ui.theme.BorderSubtle
import com.jsuyog.zflipcoverwidget.ui.theme.SuccessGreen
import com.jsuyog.zflipcoverwidget.ui.theme.SurfaceCard
import com.jsuyog.zflipcoverwidget.ui.theme.SurfaceElevated
import com.jsuyog.zflipcoverwidget.ui.theme.TextPrimary
import com.jsuyog.zflipcoverwidget.ui.theme.TextSecondary

/**
 * Redesigned Settings screen following all 6 requested design principles:
 * 1. 8-point grid (8 / 16 / 24 / 32 dp rhythm)
 * 2. Layered glass surfaces with hairline borders
 * 3. Clear type scale (28sp hero, 11sp tracked labels, 15sp rows, 12sp captions)
 * 4. Full-bleed hero header
 * 5. Subtle ambient radial light glow behind hero
 * 6. Strong visual hierarchy with grouped cards & dividers
 */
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
            .verticalScroll(rememberScrollState())
    ) {
        // 4. Full-bleed hero header with 5. Ambient light glow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
                .background(BgDark)
        ) {
            val ambientColor = AccentViolet
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ambientColor.copy(alpha = 0.24f),
                            ambientColor.copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.15f),
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.85f, size.height * 0.15f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ambientColor.copy(alpha = 0.10f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.15f, size.height * 0.90f),
                        radius = size.width * 0.50f
                    ),
                    radius = size.width * 0.50f,
                    center = Offset(size.width * 0.15f, size.height * 0.90f)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AccentViolet.copy(alpha = 0.16f))
                            .border(1.dp, AccentViolet.copy(alpha = 0.35f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "v${BuildConfig.VERSION_NAME}",
                            color = AccentVioletLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = deviceStatus.modelName,
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Settings",
                    color = TextPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                )
            }
            // Crisp bottom hairline separator
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(BorderSubtle)
            )
        }

        // Body — strict 8-point spacing grid (16dp outer, 24dp section gap, 8dp inner)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Section 1: Appearance
            SettingsSectionGroup(label = "APPEARANCE") {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Theme Mode",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Switch between light, dark, or system",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceElevated.copy(alpha = 0.65f))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AppThemeMode.entries.forEach { mode ->
                            val active = config.appThemeMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (active) SurfaceCard else Color.Transparent)
                                    .border(
                                        width = if (active) 1.dp else 0.dp,
                                        color = if (active) BorderSubtle else Color.Transparent,
                                        shape = RoundedCornerShape(9.dp)
                                    )
                                    .clickable { onUpdateAndSave { it.copy(appThemeMode = mode) } }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.displayName,
                                    color = if (active) TextPrimary else TextSecondary,
                                    fontSize = 13.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Section 2: Widget Visibility
            SettingsSectionGroup(label = "WIDGET VISIBILITY") {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    SettingToggleRow(
                        title = "Show Time",
                        subtitle = "Display clock on cover & home widget",
                        checked = config.showTime,
                        onCheckedChange = { on -> onUpdateAndSave { it.copy(showTime = on) } }
                    )
                    HairlineDivider()
                    SettingToggleRow(
                        title = "Show Date",
                        subtitle = if (!config.showTime && !config.showDate) "Clock tap disabled" else "Tap to run configured action",
                        checked = config.showDate,
                        onCheckedChange = { on -> onUpdateAndSave { it.copy(showDate = on) } }
                    )
                    HairlineDivider()
                    SettingToggleRow(
                        title = "Show Battery",
                        subtitle = "Live battery broadcast (zero polling)",
                        checked = config.showBattery,
                        onCheckedChange = { on -> onUpdateAndSave { it.copy(showBattery = on) } }
                    )
                }
            }

            // Section 3: Permissions & Security
            SettingsSectionGroup(label = "PERMISSIONS & SAFETY") {
                Column(modifier = Modifier.padding(16.dp)) {
                    StatusActionRow(
                        title = "Accessibility Service",
                        subtitle = "Removed so UPI & banking apps work",
                        badge = "Safe",
                        isGood = true
                    ) {}
                    Spacer(Modifier.height(12.dp))
                    HairlineDivider()
                    Spacer(Modifier.height(12.dp))
                    StatusActionRow(
                        title = "Fingerprint-Safe Lock",
                        subtitle = "Modify system settings for natural lock",
                        badge = if (deviceStatus.accessibilityEnabled) "Active" else "Enable",
                        isGood = deviceStatus.accessibilityEnabled
                    ) {
                        runCatching {
                            context.startActivity(FingerprintSafeLockActivity.buildSettingsIntent(context))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    HairlineDivider()
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showHelp = true }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Why UPI & Bank Apps Work",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TextSecondary)
                    }
                }
            }

            // Section 4: About & Privacy
            SettingsSectionGroup(label = "ABOUT & PRIVACY") {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("App Version", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text("v${BuildConfig.VERSION_NAME}", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Photos and custom fonts stay strictly on your device. No Accessibility or overlay permissions are used.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    HairlineDivider()
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onResetOnboarding() }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Run Onboarding Setup Again",
                            color = AccentVioletLight,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = AccentVioletLight)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }

    if (showHelp) {
        AlertDialog(
            onDismissRequest = { showHelp = false },
            containerColor = SurfaceCard,
            title = { Text("UPI & Banking App Safe", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Accessibility Service and Display Over Other Apps were removed so PhonePe, GPay, Paytm, BHIM, and banking apps open normally.\n\n" +
                        "Double-tap lock uses the optional 'Modify system settings' permission to trigger your phone's natural screen-off timeout so fingerprint unlock stays enabled.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelp = false }) {
                    Text("Got It", color = AccentVioletLight, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionGroup(
    label: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            modifier = Modifier.padding(start = 8.dp)
        )
        // 2. Layered glass card surface with crisp 1dp border
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SurfaceCard.copy(alpha = 0.88f))
                .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp))
        ) {
            content()
        }
    }
}

@Composable
private fun HairlineDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(BorderSubtle.copy(alpha = 0.7f))
    )
}

@Composable
private fun StatusActionRow(
    title: String,
    subtitle: String,
    badge: String,
    isGood: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (isGood) SuccessGreen else AccentViolet)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = TextSecondary, fontSize = 12.sp)
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (isGood) SuccessGreen.copy(alpha = 0.14f) else AccentViolet.copy(alpha = 0.14f))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = badge,
                color = if (isGood) SuccessGreen else AccentVioletLight,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
