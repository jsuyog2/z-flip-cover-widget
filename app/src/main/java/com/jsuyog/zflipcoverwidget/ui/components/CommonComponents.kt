package com.jsuyog.zflipcoverwidget.ui.components

import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jsuyog.zflipcoverwidget.data.ClockFontOption
import com.jsuyog.zflipcoverwidget.data.ShortcutIconType
import com.jsuyog.zflipcoverwidget.ui.theme.AccentViolet
import com.jsuyog.zflipcoverwidget.ui.theme.AccentVioletLight
import com.jsuyog.zflipcoverwidget.ui.theme.BorderSubtle
import com.jsuyog.zflipcoverwidget.ui.theme.SurfaceCard
import com.jsuyog.zflipcoverwidget.ui.theme.SurfaceElevated
import com.jsuyog.zflipcoverwidget.ui.theme.TextPrimary
import com.jsuyog.zflipcoverwidget.ui.theme.TextSecondary

fun resolveTypefaceNative(option: ClockFontOption, customFontPath: String?): Typeface {
    return when (option) {
        ClockFontOption.SYSTEM -> Typeface.DEFAULT
        ClockFontOption.SANS_LIGHT -> Typeface.create("sans-serif-light", Typeface.NORMAL)
        ClockFontOption.SANS_THIN -> Typeface.create("sans-serif-thin", Typeface.NORMAL)
        ClockFontOption.SANS_MEDIUM -> Typeface.create("sans-serif-medium", Typeface.NORMAL)
        ClockFontOption.SANS_CONDENSED -> Typeface.create("sans-serif-condensed", Typeface.NORMAL)
        ClockFontOption.SANS_CONDENSED_BOLD -> Typeface.create("sans-serif-condensed", Typeface.BOLD)
        ClockFontOption.SERIF -> Typeface.create(Typeface.SERIF, Typeface.BOLD)
        ClockFontOption.SERIF_LIGHT -> Typeface.create("serif", Typeface.NORMAL)
        ClockFontOption.MONOSPACE -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        ClockFontOption.CASUAL -> Typeface.create("casual", Typeface.NORMAL)
        ClockFontOption.CURSIVE -> Typeface.create("cursive", Typeface.NORMAL)
        ClockFontOption.ROUNDED_BOLD -> Typeface.create("sans-serif-black", Typeface.BOLD)
        ClockFontOption.CUSTOM -> {
            if (!customFontPath.isNullOrBlank()) {
                runCatching { Typeface.createFromFile(customFontPath) }.getOrDefault(Typeface.DEFAULT)
            } else Typeface.DEFAULT
        }
    }
}

fun resolveFontFamily(option: ClockFontOption, customFontPath: String?): FontFamily {
    return FontFamily(resolveTypefaceNative(option, customFontPath))
}

fun resolveFontWeight(option: ClockFontOption): FontWeight {
    return when (option) {
        ClockFontOption.SANS_THIN -> FontWeight.Thin
        ClockFontOption.SANS_LIGHT, ClockFontOption.SERIF_LIGHT -> FontWeight.Light
        ClockFontOption.SANS_MEDIUM -> FontWeight.Medium
        ClockFontOption.SANS_CONDENSED_BOLD, ClockFontOption.SERIF, ClockFontOption.MONOSPACE -> FontWeight.Bold
        ClockFontOption.ROUNDED_BOLD -> FontWeight.Black
        else -> FontWeight.Normal
    }
}

@Composable
fun FontDropdownPicker(
    selected: ClockFontOption,
    customFontName: String?,
    customFontPath: String?,
    onSelect: (ClockFontOption) -> Unit,
    onImportCustom: () -> Unit
) {
    val expandedState = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val label = if (selected == ClockFontOption.CUSTOM && !customFontName.isNullOrBlank()) {
        customFontName
    } else selected.displayName

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceElevated)
                .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                .clickable { expandedState.value = true }
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Font", color = TextSecondary, fontSize = 10.5.sp)
                Text(
                    text = label,
                    color = TextPrimary,
                    fontFamily = resolveFontFamily(selected, customFontPath),
                    fontSize = 14.sp
                )
            }
            Text("▾", color = AccentVioletLight, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        androidx.compose.material3.DropdownMenu(
            expanded = expandedState.value,
            onDismissRequest = { expandedState.value = false },
            modifier = Modifier.background(SurfaceCard)
        ) {
            ClockFontOption.entries.forEach { font ->
                androidx.compose.material3.DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (font == ClockFontOption.CUSTOM && !customFontName.isNullOrBlank()) {
                                    "Custom: $customFontName"
                                } else font.displayName,
                                color = if (font == selected) AccentVioletLight else TextPrimary,
                                fontFamily = resolveFontFamily(font, customFontPath),
                                fontSize = 14.sp
                            )
                            if (font == selected) {
                                Text("✓", color = AccentVioletLight, fontWeight = FontWeight.Bold)
                            }
                        }
                    },
                    onClick = {
                        expandedState.value = false
                        if (font == ClockFontOption.CUSTOM && customFontPath.isNullOrBlank()) {
                            onImportCustom()
                        } else {
                            onSelect(font)
                        }
                    }
                )
            }
        }
    }
}

fun shortcutIconVector(type: ShortcutIconType): ImageVector = when (type) {
    ShortcutIconType.CAMERA -> Icons.Rounded.CameraAlt
    ShortcutIconType.MUSIC -> Icons.Rounded.GraphicEq
    ShortcutIconType.FLASHLIGHT -> Icons.Rounded.FlashlightOn
    ShortcutIconType.PHONE -> Icons.Rounded.Phone
    ShortcutIconType.MESSAGES -> Icons.Rounded.ChatBubbleOutline
    ShortcutIconType.MAPS -> Icons.Rounded.Map
    ShortcutIconType.CALENDAR -> Icons.Rounded.CalendarMonth
    ShortcutIconType.STAR, ShortcutIconType.APP_ICON, ShortcutIconType.CUSTOM_IMAGE -> Icons.Rounded.Star
}

@Composable
fun StudioTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SurfaceCard)
                    .border(1.dp, BorderSubtle, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    paddingDp: Int = 16,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(paddingDp.dp), content = content)
    }
}

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = AccentViolet,
            contentColor = Color.White,
            disabledContainerColor = SurfaceElevated,
            disabledContentColor = TextSecondary
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp)
    }
}

@Composable
fun SecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, BorderSubtle),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SurfaceCard,
            contentColor = TextPrimary
        )
    ) {
        Text(text, fontWeight = FontWeight.Medium, fontSize = 14.sp)
    }
}

@Composable
fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    onValueChange: (Float) -> Unit
) {
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .height(42.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceElevated.copy(alpha = 0.50f))
            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
            .pointerInput(valueRange) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: continue
                        if (change.pressed) {
                            val x = change.position.x.coerceIn(0f, size.width.toFloat())
                            val f = if (size.width > 0) x / size.width.toFloat() else 0f
                            onValueChange(valueRange.start + f * span)
                            change.consume()
                        }
                    }
                }
            }
    ) {
        val trackW = maxWidth
        // Filled left segment
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction)
                .height(42.dp)
                .background(SurfaceElevated)
        )
        // Thin vertical bar indicator (exact Swiss design match!)
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = ((trackW - 4.dp) * fraction).coerceAtLeast(2.dp))
                .width(2.5.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(TextPrimary)
        )
        // Crisp inside labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .padding(horizontal = 13.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            Text(valueText, color = TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
fun SettingToggleRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, color = TextSecondary, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = com.jsuyog.zflipcoverwidget.ui.theme.SuccessGreen,
                checkedBorderColor = Color.Transparent,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = SurfaceElevated,
                uncheckedBorderColor = BorderSubtle
            )
        )
    }
}

val PresetColors = listOf(
    0xFFFFFFFFL,
    0xFFE5E7EBL,
    0xFFA78BFAL,
    0xFF7C3AEDL,
    0xFF38BDF8L,
    0xFF22D3EEL,
    0xFF34D399L,
    0xFFFDE68AL,
    0xFFFBBF24L,
    0xFFFB923CL,
    0xFFF472B6L,
    0xFFE879F9L,
    0xFFEF4444L,
    0xFF1F2937L
)

@Composable
fun ColorPalettePicker(
    selectedColor: Long,
    onColorSelected: (Long) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        androidx.compose.foundation.lazy.LazyRow(
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            items(PresetColors.size) { index ->
                val colorHex = PresetColors[index]
                val isSelected = selectedColor == colorHex
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(colorHex))
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) AccentVioletLight else Color(0x40FFFFFF),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onColorSelected(colorHex) }
                )
            }
        }
    }
}
