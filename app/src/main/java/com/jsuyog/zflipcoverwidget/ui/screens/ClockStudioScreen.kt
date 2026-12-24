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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
            subtitle = "Drag Time, Date, or Battery right on preview",
            onBack = onBack
        )

        // PINNED preview (outside verticalScroll so drags never get stolen by scrolling!)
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
                allowElementDrag = true,
                liveBackgroundEdit = true,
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
                modifier = Modifier.height(215.dp)
            )
        }

        Spacer(Modifier.height(10.dp))

        // Compact 5 Tabs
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
                    Text(
                        title,
                        color = if (active) Color.White else TextSecondary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Compact scrollable controls area
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            GlassCard(paddingDp = 12) {
                when (selectedTab) {
                    0 -> {
                        // Time Tab
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ClockFontOption.entries.forEach { font ->
                                val active = config.timeFont == font
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (active) AccentViolet else SurfaceElevated)
                                        .clickable {
                                            if (font == ClockFontOption.CUSTOM && config.customFontPath == null) {
                                                fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "*/*"))
                                            } else {
                                                onUpdate { it.copy(timeFont = font) }
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (font == ClockFontOption.CUSTOM && config.customFontName != null) {
                                            config.customFontName
                                        } else font.displayName,
                                        color = if (active) Color.White else TextPrimary,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Import custom TTF / OTF",
                            color = AccentVioletLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable { fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "*/*")) }
                                .padding(vertical = 2.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        LabeledSlider("Size", "${config.timeSizeSp.roundToInt()}px", config.timeSizeSp, 28f..92f) { v ->
                            onUpdate { it.copy(timeSizeSp = v) }
                        }
                        LabeledSlider("Opacity", "${(config.timeOpacity * 100).roundToInt()}%", config.timeOpacity, 0.2f..1f) { v ->
                            onUpdate { it.copy(timeOpacity = v) }
                        }
                        Spacer(Modifier.height(2.dp))
                        ColorPalettePicker(config.timeColor) { hex ->
                            onUpdate { it.copy(timeColor = hex) }
                        }
                    }

                    1 -> {
                        // Date Tab (with font selector!)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ClockFontOption.entries.forEach { font ->
                                val active = config.dateFont == font
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (active) AccentViolet else SurfaceElevated)
                                        .clickable {
                                            if (font == ClockFontOption.CUSTOM && config.customFontPath == null) {
                                                fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "*/*"))
                                            } else {
                                                onUpdate { it.copy(dateFont = font) }
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (font == ClockFontOption.CUSTOM && config.customFontName != null) {
                                            config.customFontName
                                        } else font.displayName,
                                        color = if (active) Color.White else TextPrimary,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        LabeledSlider("Size", "${config.dateSizeSp.roundToInt()}px", config.dateSizeSp, 10f..28f) { v ->
                            onUpdate { it.copy(dateSizeSp = v) }
                        }
                        LabeledSlider("Opacity", "${(config.dateOpacity * 100).roundToInt()}%", config.dateOpacity, 0.2f..1f) { v ->
                            onUpdate { it.copy(dateOpacity = v) }
                        }
                        Spacer(Modifier.height(2.dp))
                        ColorPalettePicker(config.dateColor) { hex ->
                            onUpdate { it.copy(dateColor = hex) }
                        }
                    }

                    2 -> {
                        // Battery Tab (with style + font selector!)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BatteryStyle.entries.forEach { style ->
                                val active = config.batteryStyle == style
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (active) AccentViolet else SurfaceElevated)
                                        .clickable { onUpdate { it.copy(batteryStyle = style) } }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(style.displayName, color = if (active) Color.White else TextPrimary, fontSize = 11.5.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ClockFontOption.entries.forEach { font ->
                                val active = config.batteryFont == font
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (active) AccentViolet else SurfaceElevated)
                                        .clickable {
                                            if (font == ClockFontOption.CUSTOM && config.customFontPath == null) {
                                                fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "*/*"))
                                            } else {
                                                onUpdate { it.copy(batteryFont = font) }
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (font == ClockFontOption.CUSTOM && config.customFontName != null) {
                                            config.customFontName
                                        } else font.displayName,
                                        color = if (active) Color.White else TextPrimary,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        LabeledSlider("Size", "${config.batterySizeSp.roundToInt()}px", config.batterySizeSp, 9f..22f) { v ->
                            onUpdate { it.copy(batterySizeSp = v) }
                        }
                        LabeledSlider("Opacity", "${(config.batteryOpacity * 100).roundToInt()}%", config.batteryOpacity, 0.2f..1f) { v ->
                            onUpdate { it.copy(batteryOpacity = v) }
                        }
                        ColorPalettePicker(config.batteryColor) { hex ->
                            onUpdate { it.copy(batteryColor = hex) }
                        }
                    }

                    3 -> {
                        // Position Tab: Time, Date, AND Battery X/Y side by side!
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LabeledSlider("Time X", "${(config.timeOffsetX * 100).roundToInt()}%", config.timeOffsetX, -0.8f..0.8f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(timeOffsetX = v) }
                            }
                            LabeledSlider("Time Y", "${(config.timeOffsetY * 100).roundToInt()}%", config.timeOffsetY, -0.8f..0.8f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(timeOffsetY = v) }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LabeledSlider("Date X", "${(config.dateOffsetX * 100).roundToInt()}%", config.dateOffsetX, -0.8f..0.8f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(dateOffsetX = v) }
                            }
                            LabeledSlider("Date Y", "${(config.dateOffsetY * 100).roundToInt()}%", config.dateOffsetY, -0.8f..0.8f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(dateOffsetY = v) }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LabeledSlider("Batt X", "${(config.batteryOffsetX * 100).roundToInt()}%", config.batteryOffsetX, -0.8f..0.8f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(batteryOffsetX = v) }
                            }
                            LabeledSlider("Batt Y", "${(config.batteryOffsetY * 100).roundToInt()}%", config.batteryOffsetY, -0.8f..0.8f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(batteryOffsetY = v) }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        SecondaryActionButton(
                            text = "Snap All to Center",
                            onClick = {
                                onUpdate { it.copy(timeOffsetX = 0f, dateOffsetX = 0f, batteryOffsetX = 0f) }
                            },
                            modifier = Modifier.fillMaxWidth().height(42.dp)
                        )
                    }

                    4 -> {
                        // Animation Tab
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OpeningAnimation.entries.forEach { anim ->
                                val active = config.openingAnimation == anim
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (active) AccentViolet else SurfaceElevated)
                                        .clickable {
                                            onUpdate { it.copy(openingAnimation = anim) }
                                            animReplay += 1
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(anim.displayName, color = if (active) Color.White else TextPrimary, fontSize = 11.5.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        LabeledSlider("Speed", "${String.format("%.1f", config.animationSpeed)}x", config.animationSpeed, 0.5f..2.0f) { v ->
                            onUpdate { it.copy(animationSpeed = v) }
                        }
                        Spacer(Modifier.height(6.dp))
                        SecondaryActionButton(
                            text = "Replay Animation",
                            onClick = { animReplay += 1 },
                            modifier = Modifier.fillMaxWidth().height(42.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        // Bottom actions: Reset / Save / Apply
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SecondaryActionButton("Reset", onReset, modifier = Modifier.weight(1f).height(46.dp))
            SecondaryActionButton("Save", onSave, modifier = Modifier.weight(1f).height(46.dp))
            PrimaryActionButton("Apply", onApply, modifier = Modifier.weight(1.2f).height(46.dp))
        }
    }
}
