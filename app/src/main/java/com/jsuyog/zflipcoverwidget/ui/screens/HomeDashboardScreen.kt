package com.jsuyog.zflipcoverwidget.ui.screens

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
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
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
import com.jsuyog.zflipcoverwidget.ui.theme.AccentViolet
import com.jsuyog.zflipcoverwidget.ui.theme.BgDark
import com.jsuyog.zflipcoverwidget.ui.theme.BorderSubtle
import com.jsuyog.zflipcoverwidget.ui.theme.SurfaceCard
import com.jsuyog.zflipcoverwidget.ui.theme.SurfaceElevated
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
    onTogglePreviewMode: (Boolean) -> Unit,
    onOpenSettings: () -> Unit,
    onSelectTheme: (CoverTheme) -> Unit,
    onApplyToCover: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp)
    ) {
        // Header with solid circular Preview button (matches blue-circled button in reference)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Z Flip Cover",
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${deviceStatus.modelName} • Widget Ready",
                    color = TextSecondary,
                    fontSize = 11.5.sp
                )
            }
            // 4x4 / 4x2 preview aspect toggle pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(SurfaceElevated)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(50))
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(false to "4×4", true to "4×2").forEach { (is4x2, label) ->
                    val active = config.previewMode4x2 == is4x2
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (active) SurfaceCard else Color.Transparent)
                            .clickable { onTogglePreviewMode(is4x2) }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            color = if (active) TextPrimary else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            // Solid circular Preview button (replaces duplicate Settings button!)
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(TextPrimary)
                    .clickable(onClick = onOpenPreview),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Visibility,
                    contentDescription = "Preview",
                    tint = SurfaceCard,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Full-width widget preview (1:1 for 4x4, 2:1 for 4x2)
        val ratio = if (config.previewMode4x2) 2.0f else 1.0f
        CoverScreenPreview(
            config = config,
            battery = battery,
            interactive = false,
            liveBackgroundEdit = true,
            showDeviceFrame = !config.previewMode4x2,
            aspectRatio = ratio,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .clickable { onOpenPreview() }
        )

        Spacer(Modifier.height(14.dp))

        // Exact Swiss 2x2 hairline grid tiles (matches red-boxed tiles in reference!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                SwissGridTile(
                    title = "Clock",
                    subtitle = if (config.use24HourFormat) "24h" else "12h",
                    icon = Icons.Rounded.AccessTime,
                    highlight = false,
                    onClick = onOpenClockStudio,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(118.dp)
                        .background(BorderSubtle)
                )
                SwissGridTile(
                    title = "Background",
                    subtitle = if (config.hasCustomBackground) "Photo" else "None",
                    icon = Icons.Rounded.Image,
                    highlight = true,
                    onClick = onOpenBackgroundStudio,
                    modifier = Modifier.weight(1f)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(BorderSubtle)
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                SwissGridTile(
                    title = "Shortcuts",
                    subtitle = "Buttons",
                    icon = Icons.Rounded.TouchApp,
                    highlight = false,
                    onClick = onOpenShortcutStudio,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(118.dp)
                        .background(BorderSubtle)
                )
                SwissGridTile(
                    title = "Gestures",
                    subtitle = "Tap",
                    icon = Icons.Rounded.Gesture,
                    highlight = false,
                    onClick = onOpenGestureStudio,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun SwissGridTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    highlight: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(118.dp)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, color = TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = TextSecondary, fontSize = 11.sp)
        }
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (highlight) AccentViolet else TextPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (highlight) Color.White else SurfaceCard,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}
