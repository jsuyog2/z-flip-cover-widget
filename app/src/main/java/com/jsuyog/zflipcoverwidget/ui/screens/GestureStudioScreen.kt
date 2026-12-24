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

    fun appLabelFor(pkg: String): String {
        if (pkg.isBlank()) return "Default App"
        return installedApps.firstOrNull { it.packageName == pkg }?.label ?: pkg
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        StudioTopBar(
            title = "Gesture Studio",
            subtitle = "Customize clock tap, double-tap & triple-tap actions",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            GlassCard(paddingDp = 12) {
                ActionDropdownRow(
                    title = "Clock / Date Tap",
                    subtitle = if (config.showTime || config.showDate) {
                        if (config.singleTapAction == GestureAction.OPEN_APP) {
                            "Opens: ${appLabelFor(config.singleTapAppPackage)}"
                        } else {
                            "Default: Alarm (or choose any Clock / App)"
                        }
                    } else {
                        "Disabled because both Time & Date are hidden"
                    },
                    selected = config.singleTapAction,
                    onSelect = { action ->
                        onUpdate { it.copy(singleTapAction = action) }
                        if (action == GestureAction.OPEN_APP) pickingAppFor = "single"
                    }
                )
                if (config.singleTapAction == GestureAction.OPEN_APP) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Choose app (${appLabelFor(config.singleTapAppPackage)})",
                        color = AccentVioletLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable { pickingAppFor = "single" }
                            .padding(vertical = 3.dp)
                    )
                }

                Spacer(Modifier.height(12.dp))

                ActionDropdownRow(
                    title = "Double Tap",
                    subtitle = if (config.doubleTapAction == GestureAction.OPEN_APP) {
                        "Opens: ${appLabelFor(config.doubleTapAppPackage)}"
                    } else {
                        "Default: Lock Screen (requires Accessibility)"
                    },
                    selected = config.doubleTapAction,
                    onSelect = { action ->
                        onUpdate { it.copy(doubleTapAction = action) }
                        if (action == GestureAction.OPEN_APP) pickingAppFor = "double"
                    }
                )
                if (config.doubleTapAction == GestureAction.OPEN_APP) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Choose app (${appLabelFor(config.doubleTapAppPackage)})",
                        color = AccentVioletLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable { pickingAppFor = "double" }
                            .padding(vertical = 3.dp)
                    )
                }

                Spacer(Modifier.height(12.dp))

                ActionDropdownRow(
                    title = "Triple Tap",
                    subtitle = if (config.tripleTapAction == GestureAction.OPEN_APP) {
                        "Opens: ${appLabelFor(config.tripleTapAppPackage)}"
                    } else {
                        "Optional action (default: None)"
                    },
                    selected = config.tripleTapAction,
                    onSelect = { action ->
                        onUpdate { it.copy(tripleTapAction = action) }
                        if (action == GestureAction.OPEN_APP) pickingAppFor = "triple"
                    }
                )
                if (config.tripleTapAction == GestureAction.OPEN_APP) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Choose app (${appLabelFor(config.tripleTapAppPackage)})",
                        color = AccentVioletLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable { pickingAppFor = "triple" }
                            .padding(vertical = 3.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            GlassCard(paddingDp = 12) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        Icons.Rounded.Info,
                        contentDescription = null,
                        tint = AccentVioletLight,
                        modifier = Modifier.size(16.dp).padding(top = 2.dp)
                    )
                    Spacer(Modifier.padding(start = 8.dp))
                    Text(
                        "Select \"Alarm\" to use your default clock app, or \"Open App\" to pick a specific clock app (e.g., Samsung Clock or Google Clock). If triple-tap is assigned, the app waits briefly (~340ms) after tap 2.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        PrimaryActionButton(
            text = "Save Gestures",
            onClick = onSave,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .height(46.dp)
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
                    when (target) {
                        "single" -> c.copy(singleTapAppPackage = app.packageName)
                        "double" -> c.copy(doubleTapAppPackage = app.packageName)
                        else -> c.copy(tripleTapAppPackage = app.packageName)
                    }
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
        Text(title, color = TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
        Text(subtitle, color = TextSecondary, fontSize = 11.5.sp)
        Spacer(Modifier.height(6.dp))
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceElevated)
                    .clickable { expanded = true }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(selected.displayName, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 13.5.sp)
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
