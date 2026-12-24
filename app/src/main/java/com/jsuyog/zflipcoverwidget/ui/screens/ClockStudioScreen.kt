package com.jsuyog.zflipcoverwidget.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.jsuyog.zflipcoverwidget.data.BatteryStyle
import com.jsuyog.zflipcoverwidget.data.ClockFontOption
import com.jsuyog.zflipcoverwidget.data.OpeningAnimation
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import com.jsuyog.zflipcoverwidget.ui.components.ColorPalettePicker
import com.jsuyog.zflipcoverwidget.ui.components.CoverScreenPreview
import com.jsuyog.zflipcoverwidget.ui.components.GlassCard
import com.jsuyog.zflipcoverwidget.ui.components.LabeledSlider
import com.jsuyog.zflipcoverwidget.ui.components.PrimaryActionButton
import com.jsuyog.zflipcoverwidget.ui.components.SecondaryActionButton
import com.jsuyog.zflipcoverwidget.ui.components.StudioTopBar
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
fun ClockStudioScreen(
    config: WidgetConfig,
    battery: BatteryState,
    onUpdate: ((WidgetConfig) -> WidgetConfig) -> Unit,
    onImportFont: (android.net.Uri) -> Unit,
    onReset: () -> Unit,
    onSave: () -> Unit,
    onApply: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    val tabs = listOf("Time", "Date", "Batt", "Pos", "Anim")
    var selectedTab by remember { mutableIntStateOf(0) }
    var animReplay by remember { mutableIntStateOf(0) }

    val fontPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportFont(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        StudioTopBar(
            title = "Clock Studio",
            subtitle = "Drag elements directly on preview or fine-tune below",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            CoverScreenPreview(
                config = config,
                battery = battery,
                interactive = false,
                allowElementDrag = true,
                animationTrigger = animReplay,
                onElementDrag = { target, x, y ->
                    onUpdate { c ->
                        when (target) {
                            "time" -> c.copy(timeOffsetX = x, timeOffsetY = y)
                            "date" -> c.copy(dateOffsetX = x, dateOffsetY = y)
                            else -> c.copy(batteryOffsetX = x, batteryOffsetY = y)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(Modifier.height(14.dp))

            // 5 Tabs: Time, Date, Batt, Pos, Anim
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceCard)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEachIndexed { idx, title ->
                    val active = idx == selectedTab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) AccentViolet else Color.Transparent)
                            .clickable { selectedTab = idx }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            title,
                            color = if (active) Color.White else TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            GlassCard {
                when (selectedTab) {
                    0 -> {
                        // Time Tab
                        Text("Font", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ClockFontOption.entries.forEach { font ->
                                val active = config.timeFont == font
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) AccentViolet else SurfaceElevated)
                                        .clickable {
                                            if (font == ClockFontOption.CUSTOM && config.customFontPath == null) {
                                                fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "*/*"))
                                            } else {
                                                onUpdate { it.copy(timeFont = font) }
                                            }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = if (font == ClockFontOption.CUSTOM && config.customFontName != null) {
                                            config.customFontName
                                        } else font.displayName,
                                        color = if (active) Color.White else TextPrimary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        SecondaryActionButton(
                            text = "Import TTF / OTF Font",
                            onClick = { fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "*/*")) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(12.dp))
                        LabeledSlider(
                            label = "Size",
                            valueText = "${config.timeSizeSp.roundToInt()}px",
                            value = config.timeSizeSp,
                            valueRange = 28f..92f,
                            onValueChange = { v -> onUpdate { it.copy(timeSizeSp = v) } }
                        )
                        LabeledSlider(
                            label = "Opacity",
                            valueText = "${(config.timeOpacity * 100).roundToInt()}%",
                            value = config.timeOpacity,
                            valueRange = 0.2f..1f,
                            onValueChange = { v -> onUpdate { it.copy(timeOpacity = v) } }
                        )
                        Text("Color", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(8.dp))
                        ColorPalettePicker(config.timeColor) { hex ->
                            onUpdate { it.copy(timeColor = hex) }
                        }
                    }

                    1 -> {
                        // Date Tab
                        LabeledSlider(
                            label = "Size",
                            valueText = "${config.dateSizeSp.roundToInt()}px",
                            value = config.dateSizeSp,
                            valueRange = 10f..28f,
                            onValueChange = { v -> onUpdate { it.copy(dateSizeSp = v) } }
                        )
                        LabeledSlider(
                            label = "Opacity",
                            valueText = "${(config.dateOpacity * 100).roundToInt()}%",
                            value = config.dateOpacity,
                            valueRange = 0.2f..1f,
                            onValueChange = { v -> onUpdate { it.copy(dateOpacity = v) } }
                        )
                        Text("Color", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(8.dp))
                        ColorPalettePicker(config.dateColor) { hex ->
                            onUpdate { it.copy(dateColor = hex) }
                        }
                    }

                    2 -> {
                        // Battery Tab
                        Text("Battery Style", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BatteryStyle.entries.forEach { style ->
                                val active = config.batteryStyle == style
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) AccentViolet else SurfaceElevated)
                                        .clickable { onUpdate { it.copy(batteryStyle = style) } }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Text(style.displayName, color = if (active) Color.White else TextPrimary, fontSize = 12.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        LabeledSlider(
                            label = "Size",
                            valueText = "${config.batterySizeSp.roundToInt()}px",
                            value = config.batterySizeSp,
                            valueRange = 9f..22f,
                            onValueChange = { v -> onUpdate { it.copy(batterySizeSp = v) } }
                        )
                        LabeledSlider(
                            label = "Opacity",
                            valueText = "${(config.batteryOpacity * 100).roundToInt()}%",
                            value = config.batteryOpacity,
                            valueRange = 0.2f..1f,
                            onValueChange = { v -> onUpdate { it.copy(batteryOpacity = v) } }
                        )
                        Text("Color", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(8.dp))
                        ColorPalettePicker(config.batteryColor) { hex ->
                            onUpdate { it.copy(batteryColor = hex) }
                        }
                    }

                    3 -> {
                        // Position Tab
                        Text("Time Position", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        LabeledSlider("X", "${(config.timeOffsetX * 100).roundToInt()}%", config.timeOffsetX, -0.8f..0.8f) { v ->
                            onUpdate { it.copy(timeOffsetX = v) }
                        }
                        LabeledSlider("Y", "${(config.timeOffsetY * 100).roundToInt()}%", config.timeOffsetY, -0.8f..0.8f) { v ->
                            onUpdate { it.copy(timeOffsetY = v) }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Date Position", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        LabeledSlider("X", "${(config.dateOffsetX * 100).roundToInt()}%", config.dateOffsetX, -0.8f..0.8f) { v ->
                            onUpdate { it.copy(dateOffsetX = v) }
                        }
                        LabeledSlider("Y", "${(config.dateOffsetY * 100).roundToInt()}%", config.dateOffsetY, -0.8f..0.8f) { v ->
                            onUpdate { it.copy(dateOffsetY = v) }
                        }
                        Spacer(Modifier.height(6.dp))
                        SecondaryActionButton(
                            text = "Snap All to Center",
                            onClick = {
                                onUpdate {
                                    it.copy(timeOffsetX = 0f, dateOffsetX = 0f, batteryOffsetX = 0f)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    4 -> {
                        // Animation Tab
                        Text("Opening Animation", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OpeningAnimation.entries.forEach { anim ->
                                val active = config.openingAnimation == anim
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) AccentViolet else SurfaceElevated)
                                        .clickable {
                                            onUpdate { it.copy(openingAnimation = anim) }
                                            animReplay += 1
                                        }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Text(anim.displayName, color = if (active) Color.White else TextPrimary, fontSize = 12.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        LabeledSlider(
                            label = "Speed",
                            valueText = "${String.format("%.1f", config.animationSpeed)}x",
                            value = config.animationSpeed,
                            valueRange = 0.5f..2.0f,
                            onValueChange = { v -> onUpdate { it.copy(animationSpeed = v) } }
                        )
                        Spacer(Modifier.height(6.dp))
                        SecondaryActionButton(
                            text = "Replay Animation",
                            onClick = { animReplay += 1 },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
        }

        // Bottom actions: Reset / Save / Apply
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SecondaryActionButton("Reset", onReset, modifier = Modifier.weight(1f))
            SecondaryActionButton("Save", onSave, modifier = Modifier.weight(1f))
            PrimaryActionButton("Apply", onApply, modifier = Modifier.weight(1.2f))
        }
    }
}
