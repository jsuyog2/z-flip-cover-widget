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
import com.jsuyog.zflipcoverwidget.data.OpeningAnimation
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import com.jsuyog.zflipcoverwidget.ui.components.ColorPalettePicker
import com.jsuyog.zflipcoverwidget.ui.components.CoverScreenPreview
import com.jsuyog.zflipcoverwidget.ui.components.FontDropdownPicker
import com.jsuyog.zflipcoverwidget.ui.components.GlassCard
import com.jsuyog.zflipcoverwidget.ui.components.LabeledSlider
import com.jsuyog.zflipcoverwidget.ui.components.PrimaryActionButton
import com.jsuyog.zflipcoverwidget.ui.components.SecondaryActionButton
import com.jsuyog.zflipcoverwidget.ui.components.SettingToggleRow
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
    // Consolidated 4 tabs: Position & Space controls live directly inside Time / Date / Batt tabs!
    val tabs = listOf("Time", "Date", "Batt", "Anim")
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

        // 1:1 (4x4 grid) pinned preview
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
                aspectRatio = 1.0f,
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
                modifier = Modifier.height(250.dp)
            )
        }

        Spacer(Modifier.height(10.dp))

        // Clean 4 Tabs: Time | Date | Batt | Anim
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

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            GlassCard(paddingDp = 12) {
                when (selectedTab) {
                    0 -> {
                        // TIME tab: 12h/24h Format, Font, Size, Opacity, Pos X/Y, Line Height, Letter Gap, Padding, Color
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(true to "24-Hour", false to "12-Hour").forEach { (is24, label) ->
                                val active = config.use24HourFormat == is24
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (active) AccentViolet else SurfaceElevated)
                                        .border(1.dp, if (active) AccentViolet else BorderSubtle, RoundedCornerShape(12.dp))
                                        .clickable { onUpdate { it.copy(use24HourFormat = is24) } }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        label,
                                        color = if (active) Color.White else TextSecondary,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                        if (!config.use24HourFormat) {
                            SettingToggleRow(
                                title = "Show AM / PM",
                                checked = config.showAmPm,
                                onCheckedChange = { on -> onUpdate { it.copy(showAmPm = on) } }
                            )
                        } else {
                            Spacer(Modifier.height(6.dp))
                        }
                        FontDropdownPicker(
                            selected = config.timeFont,
                            customFontName = config.customFontName,
                            customFontPath = config.customFontPath,
                            onSelect = { font -> onUpdate { it.copy(timeFont = font) } },
                            onImportCustom = { fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "*/*")) }
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Import custom TTF / OTF",
                            color = AccentVioletLight,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable { fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "*/*")) }
                                .padding(vertical = 2.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LabeledSlider("Size", "${config.timeSizeSp.roundToInt()}px", config.timeSizeSp, 28f..92f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(timeSizeSp = v) }
                            }
                            LabeledSlider("Opacity", "${(config.timeOpacity * 100).roundToInt()}%", config.timeOpacity, 0.2f..1f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(timeOpacity = v) }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LabeledSlider("Pos X", "${(config.timeOffsetX * 100).roundToInt()}%", config.timeOffsetX, -0.8f..0.8f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(timeOffsetX = v) }
                            }
                            LabeledSlider("Pos Y", "${(config.timeOffsetY * 100).roundToInt()}%", config.timeOffsetY, -0.8f..0.8f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(timeOffsetY = v) }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LabeledSlider("Line Height", "${String.format("%.2f", config.timeLineHeight)}x", config.timeLineHeight, 0.70f..1.40f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(timeLineHeight = v) }
                            }
                            LabeledSlider("Letter Gap", "${String.format("%.2f", config.timeLetterSpacing)}", config.timeLetterSpacing, -0.06f..0.24f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(timeLetterSpacing = v) }
                            }
                        }
                        LabeledSlider("Padding", "${config.elementPaddingDp.roundToInt()}dp", config.elementPaddingDp, 0f..20f) { v ->
                            onUpdate { it.copy(elementPaddingDp = v) }
                        }
                        Spacer(Modifier.height(4.dp))
                        ColorPalettePicker(config.timeColor) { hex ->
                            onUpdate { it.copy(timeColor = hex) }
                        }
                    }

                    1 -> {
                        // DATE tab: Font, Size, Opacity, Pos X/Y, Letter Gap, Padding, Color
                        FontDropdownPicker(
                            selected = config.dateFont,
                            customFontName = config.customFontName,
                            customFontPath = config.customFontPath,
                            onSelect = { font -> onUpdate { it.copy(dateFont = font) } },
                            onImportCustom = { fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "*/*")) }
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LabeledSlider("Size", "${config.dateSizeSp.roundToInt()}px", config.dateSizeSp, 10f..28f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(dateSizeSp = v) }
                            }
                            LabeledSlider("Opacity", "${(config.dateOpacity * 100).roundToInt()}%", config.dateOpacity, 0.2f..1f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(dateOpacity = v) }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LabeledSlider("Pos X", "${(config.dateOffsetX * 100).roundToInt()}%", config.dateOffsetX, -0.8f..0.8f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(dateOffsetX = v) }
                            }
                            LabeledSlider("Pos Y", "${(config.dateOffsetY * 100).roundToInt()}%", config.dateOffsetY, -0.8f..0.8f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(dateOffsetY = v) }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LabeledSlider("Letter Gap", "${String.format("%.2f", config.dateLetterSpacing)}", config.dateLetterSpacing, -0.04f..0.20f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(dateLetterSpacing = v) }
                            }
                            LabeledSlider("Padding", "${config.elementPaddingDp.roundToInt()}dp", config.elementPaddingDp, 0f..20f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(elementPaddingDp = v) }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        ColorPalettePicker(config.dateColor) { hex ->
                            onUpdate { it.copy(dateColor = hex) }
                        }
                    }

                    2 -> {
                        // BATT tab: Style, Font, Size, Opacity, Pos X/Y, Batt Gap, Margin, Color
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
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(style.displayName, color = if (active) Color.White else TextPrimary, fontSize = 11.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        FontDropdownPicker(
                            selected = config.batteryFont,
                            customFontName = config.customFontName,
                            customFontPath = config.customFontPath,
                            onSelect = { font -> onUpdate { it.copy(batteryFont = font) } },
                            onImportCustom = { fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "*/*")) }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LabeledSlider("Size", "${config.batterySizeSp.roundToInt()}px", config.batterySizeSp, 9f..22f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(batterySizeSp = v) }
                            }
                            LabeledSlider("Opacity", "${(config.batteryOpacity * 100).roundToInt()}%", config.batteryOpacity, 0.2f..1f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(batteryOpacity = v) }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LabeledSlider("Pos X", "${(config.batteryOffsetX * 100).roundToInt()}%", config.batteryOffsetX, -0.8f..0.8f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(batteryOffsetX = v) }
                            }
                            LabeledSlider("Pos Y", "${(config.batteryOffsetY * 100).roundToInt()}%", config.batteryOffsetY, -0.8f..0.8f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(batteryOffsetY = v) }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LabeledSlider("Batt Gap", "${config.batteryGapDp.roundToInt()}dp", config.batteryGapDp, 1f..16f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(batteryGapDp = v) }
                            }
                            LabeledSlider("Margin", "${config.contentMarginDp.roundToInt()}dp", config.contentMarginDp, 4f..28f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(contentMarginDp = v) }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        ColorPalettePicker(config.batteryColor) { hex ->
                            onUpdate { it.copy(batteryColor = hex) }
                        }
                    }

                    3 -> {
                        // ANIM tab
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
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SecondaryActionButton(
                                text = "Replay",
                                onClick = { animReplay += 1 },
                                modifier = Modifier.weight(1f).height(40.dp)
                            )
                            SecondaryActionButton(
                                text = "Center All",
                                onClick = { onUpdate { it.copy(timeOffsetX = 0f, dateOffsetX = 0f, batteryOffsetX = 0f) } },
                                modifier = Modifier.weight(1f).height(40.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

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
