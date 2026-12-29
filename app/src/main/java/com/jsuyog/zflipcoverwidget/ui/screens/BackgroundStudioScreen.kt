package com.jsuyog.zflipcoverwidget.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Image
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
import com.jsuyog.zflipcoverwidget.data.BgFitMode
import com.jsuyog.zflipcoverwidget.data.ImageCropShape
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import com.jsuyog.zflipcoverwidget.ui.components.ColorPalettePicker
import com.jsuyog.zflipcoverwidget.ui.components.CoverScreenPreview
import com.jsuyog.zflipcoverwidget.ui.components.GlassCard
import com.jsuyog.zflipcoverwidget.ui.components.LabeledSlider
import com.jsuyog.zflipcoverwidget.ui.components.PrimaryActionButton
import com.jsuyog.zflipcoverwidget.ui.components.SecondaryActionButton
import com.jsuyog.zflipcoverwidget.ui.components.SettingToggleRow
import com.jsuyog.zflipcoverwidget.ui.components.StudioTopBar
import com.jsuyog.zflipcoverwidget.ui.theme.AccentViolet
import com.jsuyog.zflipcoverwidget.ui.theme.BgDark
import com.jsuyog.zflipcoverwidget.ui.theme.BorderSubtle
import com.jsuyog.zflipcoverwidget.ui.theme.SurfaceCard
import com.jsuyog.zflipcoverwidget.ui.theme.SurfaceElevated
import com.jsuyog.zflipcoverwidget.ui.theme.TextPrimary
import com.jsuyog.zflipcoverwidget.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun BackgroundStudioScreen(
    config: WidgetConfig,
    battery: BatteryState,
    onUpdate: ((WidgetConfig) -> WidgetConfig) -> Unit,
    onPickPhoto: (Uri) -> Unit,
    onSaveBackground: () -> Unit,
    onResetBackground: () -> Unit,
    canUndo: Boolean = false,
    canRedo: Boolean = false,
    onUndo: () -> Unit = {},
    onRedo: () -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickPhoto(uri)
    }

    // Clean 3 tabs: Adjust (Image) | Edge (Image) | BG (Widget Card + Border)
    // Frame tab removed; Border controls moved inside BG tab!
    val tabs = listOf("Adjust", "Edge", "BG")
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        StudioTopBar(
            title = "Background Studio",
            subtitle = "Image settings & widget background",
            onBack = onBack,
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "↶",
                        color = if (canUndo) TextPrimary else TextSecondary.copy(alpha = 0.35f),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(SurfaceCard)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(50))
                            .clickable(enabled = canUndo) { onUndo() }
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                    Text(
                        "↷",
                        color = if (canRedo) TextPrimary else TextSecondary.copy(alpha = 0.35f),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(SurfaceCard)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(50))
                            .clickable(enabled = canRedo) { onRedo() }
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        )

        // Full-width aspect-aware preview (4x4 square or 4x2 wide)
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
        )

        Spacer(Modifier.height(10.dp))

        // Clean 3 Tabs: Adjust | Edge | BG
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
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

        Spacer(Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            GlassCard(paddingDp = 16) {
                when (selectedTab) {
                    0 -> {
                        // ADJUST tab — controls applied directly to the uploaded image
                        Text("Image Fit", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BgFitMode.entries.forEach { mode ->
                                val active = config.bgFitMode == mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) AccentViolet else SurfaceElevated)
                                        .clickable { onUpdate { it.copy(bgFitMode = mode) } }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(mode.displayName, color = if (active) Color.White else TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LabeledSlider("Dimming", "${(config.bgDimming * 100).roundToInt()}%", config.bgDimming, 0f..0.75f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(bgDimming = v) }
                            }
                            LabeledSlider("Opacity", "${(config.bgOpacity * 100).roundToInt()}%", config.bgOpacity, 0f..1f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(bgOpacity = v) }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LabeledSlider("Zoom", "${String.format("%.2f", config.bgZoom)}x", config.bgZoom, 0.6f..2.5f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(bgZoom = v) }
                            }
                            LabeledSlider("Rotate", "${config.bgRotation.roundToInt()}°", config.bgRotation, -180f..180f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(bgRotation = v) }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LabeledSlider("Pan X", "${(config.bgPanX * 100).roundToInt()}%", config.bgPanX, -1f..1f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(bgPanX = v) }
                            }
                            LabeledSlider("Pan Y", "${(config.bgPanY * 100).roundToInt()}%", config.bgPanY, -1f..1f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(bgPanY = v) }
                            }
                        }
                    }

                    1 -> {
                        // EDGE tab — Crop Shape, Edge Blur, Feather Sides, Vignette, B&W (all applied to the image!)
                        Text("Crop Shape", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        val shapeRows = ImageCropShape.entries.chunked(4)
                        shapeRows.forEach { rowShapes ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowShapes.forEach { shape ->
                                    EdgeSideChip(
                                        label = shape.displayName,
                                        active = config.bgCropShape == shape,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        onUpdate { it.copy(bgCropShape = shape) }
                                    }
                                }
                                repeat(4 - rowShapes.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        LabeledSlider(
                            label = "Soft Edge Blur",
                            valueText = "${config.bgShapeBlurDp.roundToInt()}dp",
                            value = config.bgShapeBlurDp,
                            valueRange = 0f..48f
                        ) { v ->
                            onUpdate { it.copy(bgShapeBlurDp = v) }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Blur Sides", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            EdgeSideChip("Left", config.bgBlurLeft, Modifier.weight(1f)) { onUpdate { it.copy(bgBlurLeft = !it.bgBlurLeft) } }
                            EdgeSideChip("Right", config.bgBlurRight, Modifier.weight(1f)) { onUpdate { it.copy(bgBlurRight = !it.bgBlurRight) } }
                            EdgeSideChip("Top", config.bgBlurTop, Modifier.weight(1f)) { onUpdate { it.copy(bgBlurTop = !it.bgBlurTop) } }
                            EdgeSideChip("Bottom", config.bgBlurBottom, Modifier.weight(1f)) { onUpdate { it.copy(bgBlurBottom = !it.bgBlurBottom) } }
                        }
                        Spacer(Modifier.height(8.dp))
                        LabeledSlider(
                            label = "Edge Merge / Feather",
                            valueText = "${(config.bgEdgeFadeStrength * 100).roundToInt()}%",
                            value = config.bgEdgeFadeStrength,
                            valueRange = 0f..1f
                        ) { v ->
                            onUpdate { it.copy(bgEdgeFadeStrength = v) }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Merge Sides", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            EdgeSideChip("Left", config.bgFadeLeft, Modifier.weight(1f)) { onUpdate { it.copy(bgFadeLeft = !it.bgFadeLeft) } }
                            EdgeSideChip("Right", config.bgFadeRight, Modifier.weight(1f)) { onUpdate { it.copy(bgFadeRight = !it.bgFadeRight) } }
                            EdgeSideChip("Top", config.bgFadeTop, Modifier.weight(1f)) { onUpdate { it.copy(bgFadeTop = !it.bgFadeTop) } }
                            EdgeSideChip("Bottom", config.bgFadeBottom, Modifier.weight(1f)) { onUpdate { it.copy(bgFadeBottom = !it.bgFadeBottom) } }
                        }
                        Spacer(Modifier.height(6.dp))
                        LabeledSlider(
                            label = "Vignette",
                            valueText = "${(config.bgVignetteStrength * 100).roundToInt()}%",
                            value = config.bgVignetteStrength,
                            valueRange = 0f..0.85f
                        ) { v ->
                            onUpdate { it.copy(bgVignetteStrength = v) }
                        }
                        SettingToggleRow(
                            title = "Black & White Filter",
                            subtitle = "Clean monochrome image effect",
                            checked = config.bgGrayscale,
                            onCheckedChange = { on -> onUpdate { it.copy(bgGrayscale = on) } }
                        )
                    }

                    2 -> {
                        // BG tab — Solid/tinted Widget Background + all Border controls moved here!
                        SettingToggleRow(
                            title = "Background",
                            subtitle = "Solid or tinted card behind widget",
                            checked = config.widgetBgEnabled,
                            onCheckedChange = { on -> onUpdate { it.copy(widgetBgEnabled = on) } }
                        )
                        if (config.widgetBgEnabled) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                LabeledSlider(
                                    label = "Opacity",
                                    valueText = "${(config.widgetBgOpacity * 100).roundToInt()}%",
                                    value = config.widgetBgOpacity,
                                    valueRange = 0f..1f,
                                    modifier = Modifier.weight(1f)
                                ) { v ->
                                    onUpdate { it.copy(widgetBgOpacity = v) }
                                }
                                LabeledSlider(
                                    label = "Radius",
                                    valueText = "${config.widgetBgCornerRadiusDp.roundToInt()}dp",
                                    value = config.widgetBgCornerRadiusDp,
                                    valueRange = 0f..48f,
                                    modifier = Modifier.weight(1f)
                                ) { v ->
                                    onUpdate { it.copy(widgetBgCornerRadiusDp = v) }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text("Background Color", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(4.dp))
                            ColorPalettePicker(config.widgetBgColor) { hex ->
                                onUpdate { it.copy(widgetBgColor = hex) }
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                        // Border controls (moved inside BG tab!)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(BorderSubtle)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text("Border", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        val blurActiveOnImage = !config.widgetBgEnabled &&
                            ((config.bgShapeBlurDp > 0.5f && (config.bgBlurLeft || config.bgBlurRight || config.bgBlurTop || config.bgBlurBottom)) ||
                                (config.bgEdgeFadeStrength > 0.01f && (config.bgFadeLeft || config.bgFadeRight || config.bgFadeTop || config.bgFadeBottom)))
                        if (blurActiveOnImage) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Image border is automatically hidden while Soft Edge Blur or Edge Merge is active.",
                                color = TextSecondary.copy(alpha = 0.8f),
                                fontSize = 11.sp
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LabeledSlider("Width", "${config.bgBorderWidthDp.roundToInt()}dp", config.bgBorderWidthDp, 0f..16f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(bgBorderWidthDp = v) }
                            }
                            LabeledSlider("Radius", "${config.bgCornerRadiusDp.roundToInt()}dp", config.bgCornerRadiusDp, 0f..48f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(bgCornerRadiusDp = v) }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LabeledSlider("Opacity", "${(config.bgBorderOpacity * 100).roundToInt()}%", config.bgBorderOpacity, 0.1f..1f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(bgBorderOpacity = v) }
                            }
                            LabeledSlider("Blur", "${config.bgBorderBlur.roundToInt()}dp", config.bgBorderBlur, 0f..18f, Modifier.weight(1f)) { v ->
                                onUpdate { it.copy(bgBorderBlur = v) }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        ColorPalettePicker(config.bgBorderColor) { hex ->
                            onUpdate { it.copy(bgBorderColor = hex) }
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
            SecondaryActionButton("Reset", onResetBackground, modifier = Modifier.height(48.dp))
            SecondaryActionButton(
                text = "Upload",
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.height(48.dp)
            )
            PrimaryActionButton(
                text = "Save BG",
                icon = Icons.Rounded.Image,
                onClick = onSaveBackground,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            )
        }
    }
}

@Composable
private fun EdgeSideChip(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) AccentViolet else SurfaceElevated)
            .border(1.dp, if (active) AccentViolet else BorderSubtle, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (active) Color.White else TextSecondary,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
