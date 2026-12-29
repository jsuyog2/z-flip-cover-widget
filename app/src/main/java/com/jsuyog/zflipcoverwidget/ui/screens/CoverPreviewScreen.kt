package com.jsuyog.zflipcoverwidget.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jsuyog.zflipcoverwidget.data.BatteryState
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import com.jsuyog.zflipcoverwidget.service.CoverActionExecutor
import com.jsuyog.zflipcoverwidget.ui.components.CoverScreenPreview
import com.jsuyog.zflipcoverwidget.ui.components.GlassCard
import com.jsuyog.zflipcoverwidget.ui.components.PrimaryActionButton
import com.jsuyog.zflipcoverwidget.ui.components.StudioTopBar
import com.jsuyog.zflipcoverwidget.ui.theme.AccentVioletLight
import com.jsuyog.zflipcoverwidget.ui.theme.BgDark
import com.jsuyog.zflipcoverwidget.ui.theme.TextPrimary
import com.jsuyog.zflipcoverwidget.ui.theme.TextSecondary

@Composable
fun CoverPreviewScreen(
    config: WidgetConfig,
    battery: BatteryState,
    onApply: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var lastEvent by remember { mutableStateOf("Try tapping time, double-tapping background, or dragging a corner button inward.") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        StudioTopBar(
            title = "Cover Preview",
            subtitle = "Interactive Flex Window simulator",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(10.dp))

            CoverScreenPreview(
                config = config,
                battery = battery,
                interactive = true,
                onTimeDateTap = {
                    lastEvent = "Single tap on Time/Date → ${config.singleTapAction.displayName}"
                    CoverActionExecutor.executeAction(
                        context = context,
                        action = config.singleTapAction,
                        targetPackage = config.singleTapAppPackage
                    )
                },
                onDoubleTap = {
                    lastEvent = "Double tap → ${config.doubleTapAction.displayName}"
                },
                onTripleTap = {
                    lastEvent = "Triple tap → ${config.tripleTapAction.displayName}"
                },
                onShortcutHint = { slot ->
                    val name = if (slot == 1) config.button1Label else config.button2Label
                    lastEvent = "Tapped $name → Drag inward past ${config.dragThresholdDp.toInt()}dp to launch!"
                },
                onShortcutLaunch = { slot ->
                    val name = if (slot == 1) config.button1Label else config.button2Label
                    val action = if (slot == 1) config.button1Action else config.button2Action
                    val pkg = if (slot == 1) config.button1Package else config.button2Package
                    lastEvent = "Triggered $name → ${action.displayName}"
                    if (action == com.jsuyog.zflipcoverwidget.data.GestureAction.OPEN_APP) {
                        if (pkg.isNotBlank()) {
                            CoverActionExecutor.launchApp(context, pkg)
                        } else if (slot == 1) {
                            CoverActionExecutor.openCamera(context)
                        }
                    } else {
                        CoverActionExecutor.executeAction(
                            context = context,
                            action = action,
                            targetPackage = pkg,
                            onLockScreen = {
                                com.jsuyog.zflipcoverwidget.service.FingerprintSafeLockActivity.requestLockScreen(context)
                            }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            GlassCard {
                Text("Last Interaction", color = AccentVioletLight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(lastEvent, color = TextPrimary, fontSize = 13.5.sp)
            }

            Spacer(Modifier.height(12.dp))

            GlassCard {
                ActionLegendRow(
                    "Single tap Time / Date",
                    if (config.showTime || config.showDate) config.singleTapAction.displayName else "Disabled"
                )
                Spacer(Modifier.height(8.dp))
                ActionLegendRow("Double tap Background", config.doubleTapAction.displayName)
                Spacer(Modifier.height(8.dp))
                ActionLegendRow("Triple tap Background", config.tripleTapAction.displayName)
                Spacer(Modifier.height(8.dp))
                ActionLegendRow("Drag Floating Button", "Launch App on Cover Display")
            }

            Spacer(Modifier.height(16.dp))
        }

        PrimaryActionButton(
            text = "Apply to Cover Screen",
            icon = Icons.Rounded.CheckCircle,
            onClick = onApply,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}

@Composable
private fun ActionLegendRow(gesture: String, result: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(gesture, color = TextSecondary, fontSize = 12.5.sp)
        Text(result, color = TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
    }
}
