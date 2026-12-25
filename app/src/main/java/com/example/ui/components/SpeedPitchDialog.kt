package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserSettings
import com.example.ui.glass.LiquidGlassSheetContainer
import com.example.ui.theme.AppFontFamily
import com.example.ui.theme.ExtractedPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeedPitchDialog(
    settings: UserSettings,
    palette: ExtractedPalette?,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isModified = settings.speedRate != 1.0f || settings.pitchRatio != 1.0f || settings.pitchCorrection

    val primaryColor = palette?.primary ?: Color(0xFF1E88E5)
    val lightAccent = palette?.lightAccent ?: Color(0xFF64B5F6)
    val surfaceColor = palette?.surface ?: Color(0xFF161922)
    val bgColor = palette?.background ?: Color(0xFF0F1118)
    val navColor = palette?.navigationBar ?: Color(0xFF0A0C12)

    val bgGradient = Brush.verticalGradient(
        colors = listOf(
            surfaceColor.copy(alpha = 0.98f),
            bgColor.copy(alpha = 0.99f),
            navColor
        )
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = Color.Black.copy(alpha = 0.70f),
        dragHandle = null
    ) {
        LiquidGlassSheetContainer(
            cornerRadius = 28.dp,
            tintColor = bgColor,
            accentColor = lightAccent,
            fallbackBrush = bgGradient,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
            // Drag handle pill
            Box(
                modifier = Modifier
                    .size(width = 38.dp, height = 4.5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f))
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(lightAccent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = "Speed and Tempo",
                            tint = lightAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Speed & Tempo Studio",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AppFontFamily,
                            color = Color.White
                        )
                        Text(
                            text = "Fine-grained speed & key pitch control",
                            fontSize = 12.sp,
                            fontFamily = AppFontFamily,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Quick Reset Button
                    Surface(
                        onClick = {
                            onUpdateSettings {
                                it.copy(
                                    speedRate = 1.0f,
                                    pitchRatio = 1.0f,
                                    pitchCorrection = false
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isModified) lightAccent.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(
                            1.dp,
                            if (isModified) lightAccent.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.14f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = "Reset Defaults",
                                tint = if (isModified) lightAccent else Color.White.copy(alpha = 0.60f),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Reset",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = AppFontFamily,
                                color = if (isModified) lightAccent else Color.White.copy(alpha = 0.60f)
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Main Control Card
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // 1. Playback Speed Section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Playback Speed",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AppFontFamily,
                            color = Color.White
                        )
                        Text(
                            text = "${String.format(java.util.Locale.US, "%.2f", settings.speedRate)}x",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AppFontFamily,
                            color = lightAccent
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    CapsuleSlider(
                        value = settings.speedRate,
                        onValueChange = { speed ->
                            onUpdateSettings { it.copy(speedRate = speed.coerceIn(0.5f, 2.0f)) }
                        },
                        valueRange = 0.5f..2.0f,
                        accentColor = lightAccent,
                        label = "${String.format(java.util.Locale.US, "%.2f", settings.speedRate)}x"
                    )

                    // Quick Speed Presets
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val speedPresets = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
                        speedPresets.forEach { preset ->
                            val isSelected = kotlin.math.abs(settings.speedRate - preset) < 0.02f
                            Surface(
                                onClick = { onUpdateSettings { it.copy(speedRate = preset) } },
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) lightAccent.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.06f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) lightAccent.copy(alpha = 0.60f) else Color.White.copy(alpha = 0.10f)
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${preset}x",
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontFamily = AppFontFamily,
                                        color = if (isSelected) lightAccent else Color.White.copy(alpha = 0.70f)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 2. Pitch Ratio Section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Key & Pitch Ratio",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AppFontFamily,
                            color = Color.White
                        )
                        Text(
                            text = "${String.format(java.util.Locale.US, "%.2f", settings.pitchRatio)}x",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AppFontFamily,
                            color = lightAccent
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    CapsuleSlider(
                        value = settings.pitchRatio,
                        onValueChange = { pitch ->
                            onUpdateSettings { it.copy(pitchRatio = pitch.coerceIn(0.5f, 2.0f)) }
                        },
                        valueRange = 0.5f..2.0f,
                        accentColor = lightAccent,
                        label = "${String.format(java.util.Locale.US, "%.2f", settings.pitchRatio)}x"
                    )

                    // Quick Pitch Presets
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val pitchPresets = listOf(0.8f to "Low", 1.0f to "Normal", 1.2f to "High", 1.5f to "Vocal")
                        pitchPresets.forEach { (preset, label) ->
                            val isSelected = kotlin.math.abs(settings.pitchRatio - preset) < 0.02f
                            Surface(
                                onClick = { onUpdateSettings { it.copy(pitchRatio = preset) } },
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) lightAccent.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.06f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) lightAccent.copy(alpha = 0.60f) else Color.White.copy(alpha = 0.10f)
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontFamily = AppFontFamily,
                                        color = if (isSelected) lightAccent else Color.White.copy(alpha = 0.70f)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 3. Pitch Correction (Time-Stretch vs Turntable Pitch)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = "Pitch Correction (Time-Stretch)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = AppFontFamily,
                                color = Color.White
                            )
                            Text(
                                text = if (settings.pitchCorrection) "Pitch locked: speed changes without shifting vocal key"
                                else "Turntable vinyl mode: pitch shifts with speed",
                                fontSize = 11.5.sp,
                                fontFamily = AppFontFamily,
                                color = Color.White.copy(alpha = 0.55f)
                            )
                        }
                        PremiumCompactSwitch(
                            checked = settings.pitchCorrection,
                            onCheckedChange = { corr -> onUpdateSettings { it.copy(pitchCorrection = corr) } },
                            activeTrackColor = primaryColor,
                            thumbColor = lightAccent
                        )
                    }

                    if (isModified) {
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = {
                                onUpdateSettings {
                                    it.copy(
                                        speedRate = 1.0f,
                                        pitchRatio = 1.0f,
                                        pitchCorrection = false
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = lightAccent.copy(alpha = 0.18f)),
                            border = BorderStroke(1.dp, lightAccent.copy(alpha = 0.45f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = null,
                                tint = lightAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Reset to Default 1.00x",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = AppFontFamily,
                                color = lightAccent
                            )
                        }
                    }
                }
            }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
