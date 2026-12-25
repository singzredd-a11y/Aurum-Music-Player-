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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.glass.LiquidGlassDialogCard
import com.example.ui.theme.AppFontFamily

/**
 * Shared Sleep Timer dialog powered by AudioPlaybackService.
 * Uses Liquid Glass when enabled and falls back to Material You dark surface when disabled.
 */
@Composable
fun SleepTimerDialog(
    remainingSeconds: Int?,
    endOfTrackEnabled: Boolean,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onSelectMinutes: (Int) -> Unit,
    onToggleEndOfTrack: (Boolean) -> Unit,
    onCancel: () -> Unit,
    onDismiss: () -> Unit
) {
    val isActive = (remainingSeconds != null && remainingSeconds > 0) || endOfTrackEnabled
    val formattedRemaining = remainingSeconds?.takeIf { it > 0 }?.let { sec ->
        val m = sec / 60
        val s = sec % 60
        String.format(java.util.Locale.US, "%d:%02d", m, s)
    }

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassDialogCard(
            cornerRadius = 28.dp,
            accentColor = accentColor,
            fallbackContainerColor = Color(0xFF161922),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sleep_timer_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.20f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isActive) Icons.Rounded.Bedtime else Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Sleep Timer",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = AppFontFamily,
                                color = Color.White
                            )
                            Text(
                                text = when {
                                    endOfTrackEnabled -> "Pauses when current song ends"
                                    formattedRemaining != null -> "Fading out in $formattedRemaining"
                                    else -> "Smooth 5-second fade-out"
                                },
                                fontSize = 12.sp,
                                fontFamily = AppFontFamily,
                                color = if (isActive) accentColor else Color.White.copy(alpha = 0.62f)
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = Color.White.copy(alpha = 0.72f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // End of current track option
                Surface(
                    onClick = {
                        onToggleEndOfTrack(!endOfTrackEnabled)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = if (endOfTrackEnabled) accentColor.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.06f),
                    border = BorderStroke(
                        1.dp,
                        if (endOfTrackEnabled) accentColor.copy(alpha = 0.60f) else Color.White.copy(alpha = 0.10f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sleep_timer_end_of_track")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = if (endOfTrackEnabled) accentColor else Color.White.copy(alpha = 0.75f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "End of current track",
                                fontSize = 14.sp,
                                fontWeight = if (endOfTrackEnabled) FontWeight.Bold else FontWeight.Medium,
                                fontFamily = AppFontFamily,
                                color = Color.White
                            )
                        }
                        if (endOfTrackEnabled) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Preset minute options
                val presets = listOf(15, 30, 45, 60)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { minutes ->
                                val isSelected = !endOfTrackEnabled &&
                                    remainingSeconds != null &&
                                    remainingSeconds in ((minutes - 1) * 60 + 1)..(minutes * 60)
                                Surface(
                                    onClick = {
                                        onSelectMinutes(minutes)
                                        onDismiss()
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) accentColor.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) accentColor.copy(alpha = 0.62f) else Color.White.copy(alpha = 0.10f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("sleep_timer_${minutes}m")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "$minutes min",
                                            fontSize = 14.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontFamily = AppFontFamily,
                                            color = if (isSelected) accentColor else Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (isActive) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = {
                                onCancel()
                                onDismiss()
                            },
                            modifier = Modifier.testTag("sleep_timer_cancel_button")
                        ) {
                            Text(
                                text = "Turn Off Timer",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFEF5350)
                            )
                        }
                    }
                }
            }
        }
    }
}
