package com.jsuyog.zflipcoverwidget.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jsuyog.zflipcoverwidget.data.BatteryState
import com.jsuyog.zflipcoverwidget.data.CoverTheme
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import com.jsuyog.zflipcoverwidget.ui.DeviceStatus
import com.jsuyog.zflipcoverwidget.ui.components.CoverScreenPreview
import com.jsuyog.zflipcoverwidget.ui.components.PrimaryActionButton
import com.jsuyog.zflipcoverwidget.ui.theme.AccentVioletLight
import com.jsuyog.zflipcoverwidget.ui.theme.BgDark
import com.jsuyog.zflipcoverwidget.ui.theme.BorderSubtle
import com.jsuyog.zflipcoverwidget.ui.theme.SuccessGreen
import com.jsuyog.zflipcoverwidget.ui.theme.SurfaceCard
import com.jsuyog.zflipcoverwidget.ui.theme.TextPrimary
import com.jsuyog.zflipcoverwidget.ui.theme.TextSecondary

@Composable
fun HomeDashboardScreen(
    config: WidgetConfig,
    battery: BatteryState,
    deviceStatus: DeviceStatus,
    onOpenClockStudio: () -> Unit,
    onOpenBackgroundStudio: () -> Unit,
    onOpenShortcutStudio: () -> Unit,
    onOpenGestureStudio: () -> Unit,
    onOpenPreview: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectTheme: (CoverTheme) -> Unit,
    onApplyToCover: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Z Flip Cover Widget",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (deviceStatus.accessibilityEnabled) SuccessGreen else AccentVioletLight)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (deviceStatus.accessibilityEnabled) {
                            "${deviceStatus.modelName} • Overlay Ready"
                        } else {
                            "${deviceStatus.modelName} • Widget Ready"
                        },
                        color = TextSecondary,
                        fontSize = 11.5.sp
                    )
                }
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(SurfaceCard)
                    .border(1.dp, BorderSubtle, CircleShape)
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = TextPrimary, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(Modifier.height(10.dp))

        // Compact Live Preview so entire dashboard fits comfortably with minimal scrolling
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            CoverScreenPreview(
                config = config,
                battery = battery,
                interactive = false,
                liveBackgroundEdit = true,
                modifier = Modifier
                    .height(225.dp)
                    .clickable { onOpenPreview() }
            )
        }

        Spacer(Modifier.height(5.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenPreview() },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Visibility, contentDescription = null, tint = AccentVioletLight, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(4.dp))
            Text("Tap preview to test gestures & shortcuts", color = AccentVioletLight, fontSize = 11.5.sp)
        }

        Spacer(Modifier.height(10.dp))

        // Compact Quick Actions 2x2 grid
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickActionTile("Edit Clock", "Fonts & drag pos", Icons.Rounded.AccessTime, onOpenClockStudio, Modifier.weight(1f))
            QuickActionTile("Wallpaper", "Photo & frames", Icons.Rounded.Image, onOpenBackgroundStudio, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickActionTile("Shortcuts", "Floating buttons", Icons.Rounded.TouchApp, onOpenShortcutStudio, Modifier.weight(1f))
            QuickActionTile("Gestures", "Tap actions", Icons.Rounded.Gesture, onOpenGestureStudio, Modifier.weight(1f))
        }

        Spacer(Modifier.height(12.dp))

        // Horizontal compact theme cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CoverTheme.entries.forEach { theme ->
                val selected = config.theme == theme
                Column(
                    modifier = Modifier
                        .width(114.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) Color(0xFF26184C) else SurfaceCard)
                        .border(
                            width = if (selected) 1.8.dp else 1.dp,
                            color = if (selected) AccentVioletLight else BorderSubtle,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelectTheme(theme) }
                        .padding(horizontal = 10.dp, vertical = 9.dp)
                ) {
                    Text(theme.displayName, color = TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    Text(theme.subtitle, color = TextSecondary, fontSize = 10.5.sp)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        PrimaryActionButton(
            text = "Apply to Cover Screen",
            icon = Icons.Rounded.CheckCircle,
            onClick = onApplyToCover,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
        )
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceCard)
            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0x287C3AED)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = AccentVioletLight, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = TextSecondary, fontSize = 10.5.sp)
        }
    }
}
