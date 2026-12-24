package com.jsuyog.zflipcoverwidget.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jsuyog.zflipcoverwidget.data.BatteryState
import com.jsuyog.zflipcoverwidget.data.CoverTheme
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import com.jsuyog.zflipcoverwidget.ui.components.CoverScreenPreview
import com.jsuyog.zflipcoverwidget.ui.components.StudioTopBar
import com.jsuyog.zflipcoverwidget.ui.theme.AccentVioletLight
import com.jsuyog.zflipcoverwidget.ui.theme.BgDark
import com.jsuyog.zflipcoverwidget.ui.theme.BorderSubtle
import com.jsuyog.zflipcoverwidget.ui.theme.SurfaceCard
import com.jsuyog.zflipcoverwidget.ui.theme.TextPrimary
import com.jsuyog.zflipcoverwidget.ui.theme.TextSecondary

@Composable
fun ThemesStudioScreen(
    config: WidgetConfig,
    battery: BatteryState,
    onSelectTheme: (CoverTheme) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        StudioTopBar(
            title = "Themes",
            subtitle = "Styles time, date & battery together • fully editable afterward"
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            CoverTheme.entries.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { theme ->
                        val selected = config.theme == theme
                        val previewConfig = config.withThemePreset(theme)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (selected) Color(0xFF231642) else SurfaceCard)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) AccentVioletLight else BorderSubtle,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable { onSelectTheme(theme) }
                                .padding(10.dp)
                        ) {
                            CoverScreenPreview(
                                config = previewConfig,
                                battery = battery,
                                interactive = false,
                                showDeviceFrame = false,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(theme.displayName, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(theme.subtitle, color = AccentVioletLight, fontSize = 11.5.sp)
                            Text(theme.batteryDescription, color = TextSecondary, fontSize = 10.5.sp)
                        }
                    }
                }
            }
        }
    }
}
