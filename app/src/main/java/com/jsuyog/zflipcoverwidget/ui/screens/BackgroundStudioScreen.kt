package com.jsuyog.zflipcoverwidget.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jsuyog.zflipcoverwidget.data.BatteryState
import com.jsuyog.zflipcoverwidget.data.BgFitMode
import com.jsuyog.zflipcoverwidget.data.FrameEffect
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import com.jsuyog.zflipcoverwidget.ui.components.ColorPalettePicker
import com.jsuyog.zflipcoverwidget.ui.components.CoverScreenPreview
import com.jsuyog.zflipcoverwidget.ui.components.GlassCard
import com.jsuyog.zflipcoverwidget.ui.components.LabeledSlider
import com.jsuyog.zflipcoverwidget.ui.components.PrimaryActionButton
import com.jsuyog.zflipcoverwidget.ui.components.SecondaryActionButton
import com.jsuyog.zflipcoverwidget.ui.components.StudioTopBar
import com.jsuyog.zflipcoverwidget.ui.theme.AccentViolet
import com.jsuyog.zflipcoverwidget.ui.theme.BgDark
import com.jsuyog.zflipcoverwidget.ui.theme.BorderSubtle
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
    onBack: (() -> Unit)? = null
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickPhoto(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        StudioTopBar(
            title = "Background Studio",
            subtitle = "Photo stays strictly on-device & flattened for speed",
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
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(Modifier.height(14.dp))

            GlassCard {
                Text("Frame Effects", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FrameEffect.entries.forEach { effect ->
                        val active = config.bgFrameEffect == effect
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) AccentViolet else SurfaceElevated)
                                .border(1.dp, if (active) AccentViolet else BorderSubtle, RoundedCornerShape(10.dp))
                                .clickable { onUpdate { it.copy(bgFrameEffect = effect) } }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(effect.displayName, color = if (active) Color.White else TextPrimary, fontSize = 12.5.sp)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text("Fit / Fill Mode", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            Text(mode.displayName, color = if (active) Color.White else TextPrimary, fontSize = 13.sp)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                LabeledSlider("Image Dimming", "${(config.bgDimming * 100).roundToInt()}%", config.bgDimming, 0f..0.75f) { v ->
                    onUpdate { it.copy(bgDimming = v) }
                }
                LabeledSlider("Image Opacity", "${(config.bgOpacity * 100).roundToInt()}%", config.bgOpacity, 0.2f..1f) { v ->
                    onUpdate { it.copy(bgOpacity = v) }
                }
                LabeledSlider("Zoom", "${String.format("%.2f", config.bgZoom)}x", config.bgZoom, 0.6f..2.5f) { v ->
                    onUpdate { it.copy(bgZoom = v) }
                }
                LabeledSlider("Rotate", "${config.bgRotation.roundToInt()}°", config.bgRotation, -180f..180f) { v ->
                    onUpdate { it.copy(bgRotation = v) }
                }
                LabeledSlider("Pan X", "${(config.bgPanX * 100).roundToInt()}%", config.bgPanX, -1f..1f) { v ->
                    onUpdate { it.copy(bgPanX = v) }
                }
                LabeledSlider("Pan Y", "${(config.bgPanY * 100).roundToInt()}%", config.bgPanY, -1f..1f) { v ->
                    onUpdate { it.copy(bgPanY = v) }
                }
            }

            Spacer(Modifier.height(12.dp))

            GlassCard {
                Text("Borders & Corner Radius", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                LabeledSlider("Border Width", "${config.bgBorderWidthDp.roundToInt()}dp", config.bgBorderWidthDp, 0f..16f) { v ->
                    onUpdate { it.copy(bgBorderWidthDp = v) }
                }
                LabeledSlider("Corner Radius", "${config.bgCornerRadiusDp.roundToInt()}dp", config.bgCornerRadiusDp, 0f..48f) { v ->
                    onUpdate { it.copy(bgCornerRadiusDp = v) }
                }
                LabeledSlider("Border Opacity", "${(config.bgBorderOpacity * 100).roundToInt()}%", config.bgBorderOpacity, 0.1f..1f) { v ->
                    onUpdate { it.copy(bgBorderOpacity = v) }
                }
                LabeledSlider("Border Blur", "${config.bgBorderBlur.roundToInt()}dp", config.bgBorderBlur, 0f..18f) { v ->
                    onUpdate { it.copy(bgBorderBlur = v) }
                }
                Text("Border Color", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                ColorPalettePicker(config.bgBorderColor) { hex ->
                    onUpdate { it.copy(bgBorderColor = hex) }
                }
            }

            Spacer(Modifier.height(14.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SecondaryActionButton("Reset", onResetBackground)
            SecondaryActionButton(
                text = "Upload",
                onClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.weight(1f)
            )
            PrimaryActionButton(
                text = "Save BG",
                icon = Icons.Rounded.PhotoLibrary,
                onClick = onSaveBackground,
                modifier = Modifier.weight(1.2f)
            )
        }
    }
}
