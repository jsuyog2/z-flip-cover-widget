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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.jsuyog.zflipcoverwidget.data.ButtonCorner
import com.jsuyog.zflipcoverwidget.data.InstalledAppInfo
import com.jsuyog.zflipcoverwidget.data.ShortcutIconType
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import com.jsuyog.zflipcoverwidget.ui.components.GlassCard
import com.jsuyog.zflipcoverwidget.ui.components.LabeledSlider
import com.jsuyog.zflipcoverwidget.ui.components.PrimaryActionButton
import com.jsuyog.zflipcoverwidget.ui.components.SettingToggleRow
import com.jsuyog.zflipcoverwidget.ui.components.StudioTopBar
import com.jsuyog.zflipcoverwidget.ui.components.shortcutIconVector
import com.jsuyog.zflipcoverwidget.ui.theme.AccentViolet
import com.jsuyog.zflipcoverwidget.ui.theme.AccentVioletLight
import com.jsuyog.zflipcoverwidget.ui.theme.BgDark
import com.jsuyog.zflipcoverwidget.ui.theme.BorderSubtle
import com.jsuyog.zflipcoverwidget.ui.theme.SurfaceCard
import com.jsuyog.zflipcoverwidget.ui.theme.SurfaceElevated
import com.jsuyog.zflipcoverwidget.ui.theme.TextPrimary
import com.jsuyog.zflipcoverwidget.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun ShortcutStudioScreen(
    config: WidgetConfig,
    installedApps: List<InstalledAppInfo>,
    onUpdate: ((WidgetConfig) -> WidgetConfig) -> Unit,
    onSave: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    var pickingForSlot by remember { mutableStateOf<Int?>(null) }
    val tabs = listOf("Button 1", "Button 2", "Drag")
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        StudioTopBar(
            title = "Shortcut Studio",
            subtitle = "Drag inward to launch • tap only nudges as hint",
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            tabs.forEachIndexed { idx, title ->
                val active = idx == selectedTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (active) AccentViolet else Color.Transparent)
                        .clickable { selectedTab = idx }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(title, color = if (active) Color.White else TextSecondary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            GlassCard(paddingDp = 12) {
                when (selectedTab) {
                    0 -> {
                        SettingToggleRow(
                            title = "Enable Primary Button",
                            subtitle = "Main corner shortcut on cover screen",
                            checked = config.button1Enabled,
                            onCheckedChange = { on -> onUpdate { it.copy(button1Enabled = on) } }
                        )
                        if (config.button1Enabled) {
                            Spacer(Modifier.height(6.dp))
                            AppPickerRow("Primary App", config.button1Label) { pickingForSlot = 1 }
                            Spacer(Modifier.height(10.dp))
                            IconTypeRow(config.button1Icon) { icon -> onUpdate { it.copy(button1Icon = icon) } }
                            Spacer(Modifier.height(10.dp))
                            CornerRow(config.button1Corner) { corner -> onUpdate { it.copy(button1Corner = corner) } }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                LabeledSlider("Size", "${config.button1SizeDp.roundToInt()}dp", config.button1SizeDp, 32f..64f, Modifier.weight(1f)) { v ->
                                    onUpdate { it.copy(button1SizeDp = v) }
                                }
                                LabeledSlider("Opacity", "${(config.button1Opacity * 100).roundToInt()}%", config.button1Opacity, 0.3f..1f, Modifier.weight(1f)) { v ->
                                    onUpdate { it.copy(button1Opacity = v) }
                                }
                            }
                        }
                    }

                    1 -> {
                        SettingToggleRow(
                            title = "Enable Second Button",
                            subtitle = "Optional shortcut in opposite corner",
                            checked = config.button2Enabled,
                            onCheckedChange = { on -> onUpdate { it.copy(button2Enabled = on) } }
                        )
                        if (config.button2Enabled) {
                            Spacer(Modifier.height(6.dp))
                            AppPickerRow("Secondary App", config.button2Label) { pickingForSlot = 2 }
                            Spacer(Modifier.height(10.dp))
                            IconTypeRow(config.button2Icon) { icon -> onUpdate { it.copy(button2Icon = icon) } }
                            Spacer(Modifier.height(10.dp))
                            CornerRow(config.button2Corner) { corner -> onUpdate { it.copy(button2Corner = corner) } }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                LabeledSlider("Size", "${config.button2SizeDp.roundToInt()}dp", config.button2SizeDp, 32f..64f, Modifier.weight(1f)) { v ->
                                    onUpdate { it.copy(button2SizeDp = v) }
                                }
                                LabeledSlider("Opacity", "${(config.button2Opacity * 100).roundToInt()}%", config.button2Opacity, 0.3f..1f, Modifier.weight(1f)) { v ->
                                    onUpdate { it.copy(button2Opacity = v) }
                                }
                            }
                        }
                    }

                    else -> {
                        Text("Floating Button Trigger", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            com.jsuyog.zflipcoverwidget.data.ShortcutTriggerMode.entries.forEach { mode ->
                                val active = config.shortcutTriggerMode == mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) AccentViolet else SurfaceElevated)
                                        .border(1.dp, if (active) AccentViolet else BorderSubtle, RoundedCornerShape(10.dp))
                                        .clickable {
                                            onUpdate {
                                                it.copy(
                                                    shortcutTriggerMode = mode,
                                                    shortcutHoldToOpen = mode == com.jsuyog.zflipcoverwidget.data.ShortcutTriggerMode.HOLD_TO_OPEN
                                                )
                                            }
                                        }
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        mode.displayName,
                                        color = if (active) Color.White else TextPrimary,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        when (config.shortcutTriggerMode) {
                            com.jsuyog.zflipcoverwidget.data.ShortcutTriggerMode.HOLD_TO_OPEN -> {
                                LabeledSlider(
                                    label = "Hold Duration",
                                    valueText = "${config.shortcutHoldSeconds.roundToInt()}s",
                                    value = config.shortcutHoldSeconds.coerceIn(1f, 10f),
                                    valueRange = 1f..10f
                                ) { v ->
                                    onUpdate { it.copy(shortcutHoldSeconds = v.roundToInt().toFloat()) }
                                }
                                Text(
                                    "Shows a circular loading ring around the button while holding on Cover Overlay & Preview.",
                                    color = TextSecondary,
                                    fontSize = 11.5.sp
                                )
                            }
                            com.jsuyog.zflipcoverwidget.data.ShortcutTriggerMode.DRAG_INWARD -> {
                                LabeledSlider(
                                    label = "Drag Threshold",
                                    valueText = "${config.dragThresholdDp.roundToInt()}dp",
                                    value = config.dragThresholdDp,
                                    valueRange = 28f..96f
                                ) { v ->
                                    onUpdate { it.copy(dragThresholdDp = v) }
                                }
                                Text(
                                    "Drag inward past threshold to launch. Springs back if released early.",
                                    color = TextSecondary,
                                    fontSize = 11.5.sp
                                )
                            }
                            com.jsuyog.zflipcoverwidget.data.ShortcutTriggerMode.DOUBLE_TAP -> {
                                Text(
                                    "Double-tap the floating button to launch its assigned app (works on both Home Screen Widget & Cover Overlay).",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            com.jsuyog.zflipcoverwidget.data.ShortcutTriggerMode.TRIPLE_TAP -> {
                                Text(
                                    "Triple-tap the floating button to launch its assigned app (works on both Home Screen Widget & Cover Overlay).",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        PrimaryActionButton(
            text = "Save Shortcuts",
            onClick = onSave,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .height(46.dp)
        )
    }

    if (pickingForSlot != null) {
        AppSelectorDialog(
            apps = installedApps,
            onDismiss = { pickingForSlot = null },
            onSelect = { app ->
                val slot = pickingForSlot
                pickingForSlot = null
                onUpdate { c ->
                    if (slot == 1) c.copy(button1Package = app.packageName, button1Label = app.label)
                    else c.copy(button2Package = app.packageName, button2Label = app.label)
                }
            }
        )
    }
}

@Composable
private fun AppPickerRow(title: String, selectedLabel: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.Apps, contentDescription = null, tint = AccentVioletLight, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(10.dp))
        Text(title, color = TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(selectedLabel.ifBlank { "Default Camera" }, color = AccentVioletLight, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TextSecondary)
    }
}

@Composable
private fun IconTypeRow(selected: ShortcutIconType, onSelect: (ShortcutIconType) -> Unit) {
    val options = listOf(
        ShortcutIconType.CAMERA,
        ShortcutIconType.MUSIC,
        ShortcutIconType.FLASHLIGHT,
        ShortcutIconType.PHONE,
        ShortcutIconType.MESSAGES,
        ShortcutIconType.MAPS,
        ShortcutIconType.CALENDAR,
        ShortcutIconType.STAR
    )
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { icon ->
            val active = icon == selected
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (active) AccentViolet else SurfaceElevated)
                    .border(1.dp, if (active) Color.White else BorderSubtle, CircleShape)
                    .clickable { onSelect(icon) },
                contentAlignment = Alignment.Center
            ) {
                Icon(shortcutIconVector(icon), contentDescription = icon.displayName, tint = Color.White, modifier = Modifier.size(19.dp))
            }
        }
    }
}

@Composable
private fun CornerRow(selected: ButtonCorner, onSelect: (ButtonCorner) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ButtonCorner.entries.forEach { corner ->
            val active = corner == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (active) AccentViolet else SurfaceElevated)
                    .clickable { onSelect(corner) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(corner.displayName, color = if (active) Color.White else TextPrimary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun AppSelectorDialog(
    apps: List<InstalledAppInfo>,
    onDismiss: () -> Unit,
    onSelect: (InstalledAppInfo) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(apps, query) {
        if (query.isBlank()) apps
        else apps.filter { it.label.contains(query, ignoreCase = true) || it.packageName.contains(query, ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        titleContentColor = TextPrimary,
        title = { Text("Select App") },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search installed apps...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    items(filtered, key = { it.packageName }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(app) }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SurfaceElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(app.label.take(1).uppercase(), color = AccentVioletLight, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(app.label, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(app.packageName, color = TextSecondary, fontSize = 11.sp, maxLines = 1)
                            }
                        }
                    }
                    if (filtered.isEmpty()) {
                        item {
                            Text("No matching apps found", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(vertical = 16.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = AccentVioletLight)
            }
        }
    )
}
