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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jsuyog.zflipcoverwidget.data.GestureAction
import com.jsuyog.zflipcoverwidget.data.InstalledAppInfo
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import com.jsuyog.zflipcoverwidget.ui.components.GlassCard
import com.jsuyog.zflipcoverwidget.ui.components.PrimaryActionButton
import com.jsuyog.zflipcoverwidget.ui.components.StudioTopBar
import com.jsuyog.zflipcoverwidget.ui.theme.AccentVioletLight
import com.jsuyog.zflipcoverwidget.ui.theme.BgDark
import com.jsuyog.zflipcoverwidget.ui.theme.SurfaceCard
import com.jsuyog.zflipcoverwidget.ui.theme.SurfaceElevated
import com.jsuyog.zflipcoverwidget.ui.theme.TextPrimary
import com.jsuyog.zflipcoverwidget.ui.theme.TextSecondary

@Composable
fun GestureStudioScreen(
    config: WidgetConfig,
    installedApps: List<InstalledAppInfo>,
    onUpdate: ((WidgetConfig) -> WidgetConfig) -> Unit,
    onSave: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    var pickingAppFor by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        StudioTopBar(
            title = "Gesture Studio",
            subtitle = "Configure double-tap & triple-tap cover screen actions",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Single Tap (Time / Date)", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            if (config.showTime || config.showDate) "Opens Android Alarms & Clock"
                            else "Disabled because both Time & Date are hidden",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        if (config.showTime || config.showDate) "Alarms" else "Off",
                        color = AccentVioletLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            GlassCard {
                ActionDropdownRow(
                    title = "Double Tap",
                    subtitle = "Default: Lock Screen (requires Accessibility)",
                    selected = config.doubleTapAction,
                    onSelect = { action ->
                        onUpdate { it.copy(doubleTapAction = action) }
                        if (action == GestureAction.OPEN_APP) pickingAppFor = "double"
                    }
                )
                Spacer(Modifier.height(14.dp))
                ActionDropdownRow(
                    title = "Triple Tap",
                    subtitle = "Optional action (default: None)",
                    selected = config.tripleTapAction,
                    onSelect = { action ->
                        onUpdate { it.copy(tripleTapAction = action) }
                        if (action == GestureAction.OPEN_APP) pickingAppFor = "triple"
                    }
                )
            }

            Spacer(Modifier.height(12.dp))

            GlassCard {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        Icons.Rounded.Info,
                        contentDescription = null,
                        tint = AccentVioletLight,
                        modifier = Modifier.size(18.dp).padding(top = 2.dp)
                    )
                    Spacer(Modifier.padding(start = 8.dp))
                    Text(
                        "Available actions: Lock Screen, Open App, Camera, Alarm, Flashlight, or None.\n\nTiming note: If triple-tap is assigned, the app waits briefly (~340ms) after tap 2 before running the double-tap action.",
                        color = TextSecondary,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        PrimaryActionButton(
            text = "Save Gestures",
            onClick = onSave,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }

    if (pickingAppFor != null) {
        AppSelectorDialog(
            apps = installedApps,
            onDismiss = { pickingAppFor = null },
            onSelect = { app ->
                val target = pickingAppFor
                pickingAppFor = null
                onUpdate { c ->
                    if (target == "double") c.copy(doubleTapAppPackage = app.packageName)
                    else c.copy(tripleTapAppPackage = app.packageName)
                }
            }
        )
    }
}

@Composable
private fun ActionDropdownRow(
    title: String,
    subtitle: String,
    selected: GestureAction,
    onSelect: (GestureAction) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        Text(title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Text(subtitle, color = TextSecondary, fontSize = 11.5.sp)
        Spacer(Modifier.height(8.dp))
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceElevated)
                    .clickable { expanded = true }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(selected.displayName, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Icon(Icons.Rounded.ArrowDropDown, contentDescription = null, tint = AccentVioletLight)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(SurfaceCard)
            ) {
                GestureAction.entries.forEach { action ->
                    DropdownMenuItem(
                        text = { Text(action.displayName, color = TextPrimary) },
                        onClick = {
                            expanded = false
                            onSelect(action)
                        }
                    )
                }
            }
        }
    }
}
