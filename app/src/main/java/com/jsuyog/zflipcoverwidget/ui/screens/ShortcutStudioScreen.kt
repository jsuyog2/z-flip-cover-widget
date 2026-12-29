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
import com.jsuyog.zflipcoverwidget.data.BatteryState
import com.jsuyog.zflipcoverwidget.data.GestureAction
import com.jsuyog.zflipcoverwidget.data.InstalledAppInfo
import com.jsuyog.zflipcoverwidget.data.ShortcutIconType
import com.jsuyog.zflipcoverwidget.data.ShortcutTriggerMode
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import com.jsuyog.zflipcoverwidget.ui.components.CoverScreenPreview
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
    battery: BatteryState = BatteryState(84, false),
    installedApps: List<InstalledAppInfo>,
    onUpdate: ((WidgetConfig) -> WidgetConfig) -> Unit,
    onSave: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    var pickingForSlot by remember { mutableStateOf<Int?>(null) }
    val tabs = listOf("Button 1", "Button 2", "Trigger")
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        StudioTopBar(
            title = "Shortcut Studio",
            subtitle = "Drag either floating button anywhere on preview",
            onBack = onBack
        )

        // LIVE 1:1 (4x4 grid) Preview with draggable floating buttons!
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            CoverScreenPreview(
                config = config,
                battery = battery,
                interactive = false,
                allowShortcutDrag = true,
                liveBackgroundEdit = true,
                aspectRatio = 1.0f,
                onElementDrag = { target, nx, ny ->
                    onUpdate { c ->
                        when (target) {
                            "button1" -> c.copy(button1OffsetX = nx, button1OffsetY = ny)
                            "button2" -> c.copy(button2OffsetX = nx, button2OffsetY = ny)
                            else -> c
                        }
                    }
                },
                modifier = Modifier.height(235.dp)
            )
        }

        Spacer(Modifier.height(10.dp))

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

        Spacer(Modifier.height(8.dp))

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
                            checked = config.button1Enabled,
                            onCheckedChange = { on -> onUpdate { it.copy(button1Enabled = on) } }
                        )
                        if (config.button1Enabled) {
                            ActionTypeRow(
                                selected = config.button1Action,
                                onSelect = { action ->
                                    onUpdate {
                                        val nextIcon = when (action) {
                                            GestureAction.CAMERA -> ShortcutIconType.CAMERA
                                            GestureAction.FLASHLIGHT -> ShortcutIconType.FLASHLIGHT
                                            GestureAction.ALARM -> ShortcutIconType.CALENDAR
                                            else -> it.button1Icon
                                        }
                                        val nextLabel = if (action == GestureAction.OPEN_APP) {
                                            it.button1Label
                                        } else {
                                            action.displayName
                                        }
                                        it.copy(button1Action = action, button1Label = nextLabel, button1Icon = nextIcon)
                                    }
                                }
                            )
                            Spacer(Modifier.height(8.dp))
                            if (config.button1Action == GestureAction.OPEN_APP) {
                                AppPickerRow("Primary App", config.button1Label) { pickingForSlot = 1 }
                                Spacer(Modifier.height(8.dp))
                            }
                            IconTypeRow(config.button1Icon) { icon -> onUpdate { it.copy(button1Icon = icon) } }
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                LabeledSlider("Size", "${config.button1SizeDp.roundToInt()}dp", config.button1SizeDp, 32f..64f, Modifier.weight(1f)) { v ->
                                    onUpdate { it.copy(button1SizeDp = v) }
                                }
                                LabeledSlider("Opacity", "${(config.button1Opacity * 100).roundToInt()}%", config.button1Opacity, 0.3f..1f, Modifier.weight(1f)) { v ->
                                    onUpdate { it.copy(button1Opacity = v) }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                LabeledSlider("Pos X", "${(config.button1OffsetX * 100).roundToInt()}%", config.button1OffsetX, -0.88f..0.88f, Modifier.weight(1f)) { v ->
                                    onUpdate { it.copy(button1OffsetX = v) }
                                }
                                LabeledSlider("Pos Y", "${(config.button1OffsetY * 100).roundToInt()}%", config.button1OffsetY, -0.88f..0.88f, Modifier.weight(1f)) { v ->
                                    onUpdate { it.copy(button1OffsetY = v) }
                                }
                            }
                        }
                    }

                    1 -> {
                        SettingToggleRow(
                            title = "Enable Second Button",
                            checked = config.button2Enabled,
                            onCheckedChange = { on -> onUpdate { it.copy(button2Enabled = on) } }
                        )
                        if (config.button2Enabled) {
                            ActionTypeRow(
                                selected = config.button2Action,
                                onSelect = { action ->
                                    onUpdate {
                                        val nextIcon = when (action) {
                                            GestureAction.CAMERA -> ShortcutIconType.CAMERA
                                            GestureAction.FLASHLIGHT -> ShortcutIconType.FLASHLIGHT
                                            GestureAction.ALARM -> ShortcutIconType.CALENDAR
                                            else -> it.button2Icon
                                        }
                                        val nextLabel = if (action == GestureAction.OPEN_APP) {
                                            it.button2Label
                                        } else {
                                            action.displayName
                                        }
                                        it.copy(button2Action = action, button2Label = nextLabel, button2Icon = nextIcon)
                                    }
                                }
                            )
                            Spacer(Modifier.height(8.dp))
                            if (config.button2Action == GestureAction.OPEN_APP) {
                                AppPickerRow("Secondary App", config.button2Label) { pickingForSlot = 2 }
                                Spacer(Modifier.height(8.dp))
                            }
                            IconTypeRow(config.button2Icon) { icon -> onUpdate { it.copy(button2Icon = icon) } }
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                LabeledSlider("Size", "${config.button2SizeDp.roundToInt()}dp", config.button2SizeDp, 32f..64f, Modifier.weight(1f)) { v ->
                                    onUpdate { it.copy(button2SizeDp = v) }
                                }
                                LabeledSlider("Opacity", "${(config.button2Opacity * 100).roundToInt()}%", config.button2Opacity, 0.3f..1f, Modifier.weight(1f)) { v ->
                                    onUpdate { it.copy(button2Opacity = v) }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                LabeledSlider("Pos X", "${(config.button2OffsetX * 100).roundToInt()}%", config.button2OffsetX, -0.88f..0.88f, Modifier.weight(1f)) { v ->
                                    onUpdate { it.copy(button2OffsetX = v) }
                                }
                                LabeledSlider("Pos Y", "${(config.button2OffsetY * 100).roundToInt()}%", config.button2OffsetY, -0.88f..0.88f, Modifier.weight(1f)) { v ->
                                    onUpdate { it.copy(button2OffsetY = v) }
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
                            ShortcutTriggerMode.entries.forEach { mode ->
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
                                                    shortcutHoldToOpen = mode == ShortcutTriggerMode.HOLD_TO_OPEN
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
                            ShortcutTriggerMode.HOLD_TO_OPEN -> {
                                LabeledSlider(
                                    label = "Hold Duration",
                                    valueText = "${config.shortcutHoldSeconds.roundToInt()}s",
                                    value = config.shortcutHoldSeconds.coerceIn(1f, 10f),
                                    valueRange = 1f..10f
                                ) { v ->
                                    onUpdate { it.copy(shortcutHoldSeconds = v.roundToInt().toFloat()) }
                                }
                                Text(
                                    "Shows a circular loading ring around the button while holding in Cover Preview.",
                                    color = TextSecondary,
                                    fontSize = 11.5.sp
                                )
                            }
                            ShortcutTriggerMode.DRAG_INWARD -> {
                                LabeledSlider(
                                    label = "Drag Threshold",
                                    valueText = "${config.dragThresholdDp.roundToInt()}dp",
                                    value = config.dragThresholdDp,
                                    valueRange = 28f..96f
                                ) { v ->
                                    onUpdate { it.copy(dragThresholdDp = v) }
                                }
                                Text(
                                    "Drag inward past threshold to launch. On Home Screen widgets, tap the button area.",
                                    color = TextSecondary,
                                    fontSize = 11.5.sp
                                )
                            }
                            ShortcutTriggerMode.DOUBLE_TAP -> {
                                Text(
                                    "Double-tap the floating button to launch its assigned app on the Home Screen Widget & Preview.",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            ShortcutTriggerMode.TRIPLE_TAP -> {
                                Text(
                                    "Triple-tap the floating button to launch its assigned app on the Home Screen Widget & Preview.",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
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
private fun ActionTypeRow(selected: GestureAction, onSelect: (GestureAction) -> Unit) {
    val actions = listOf(
        GestureAction.OPEN_APP,
        GestureAction.CAMERA,
        GestureAction.FLASHLIGHT,
        GestureAction.ALARM,
        GestureAction.LOCK_SCREEN,
        GestureAction.NONE
    )
    Column {
        Text("Button Action", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        actions.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rowItems.forEach { action ->
                    val active = action == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) AccentViolet else SurfaceElevated)
                            .border(1.dp, if (active) AccentViolet else BorderSubtle, RoundedCornerShape(10.dp))
                            .clickable { onSelect(action) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = action.displayName,
                            color = if (active) Color.White else TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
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
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.Apps, contentDescription = null, tint = AccentVioletLight, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(title, color = TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(selectedLabel.ifBlank { "Default Camera" }, color = AccentVioletLight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (active) AccentViolet else SurfaceElevated)
                    .border(1.dp, if (active) Color.White else BorderSubtle, CircleShape)
                    .clickable { onSelect(icon) },
                contentAlignment = Alignment.Center
            ) {
                Icon(shortcutIconVector(icon), contentDescription = icon.displayName, tint = Color.White, modifier = Modifier.size(18.dp))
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
