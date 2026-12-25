package com.example.ui.glass

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.liquidglass.LiquidGlassStyle as EngineGlassStyle
import com.liquidglass.LiquidGlassSurface as EngineLiquidGlassSurface
import com.liquidglass.LocalLiquidGlassScene

/**
 * Shared container for floating modal dialogs.
 * Renders the live com.liquidglass optical glass surface when Liquid Glass is enabled,
 * and falls back cleanly to the provided Material You Surface styling when disabled.
 */
@Composable
fun LiquidGlassDialogCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    tintColor: Color? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    fallbackContainerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    fallbackBorderColor: Color = Color.White.copy(alpha = 0.12f),
    fallbackBrush: Brush? = null,
    tonalElevation: Dp = 6.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val isGlass = LocalLiquidGlassEnabled.current
    val shape: Shape = RoundedCornerShape(cornerRadius)

    if (isGlass) {
        val activeScene = LocalLiquidGlassScene.current
        val menuSpec = remember(accentColor, tintColor) {
            val base = EngineGlassStyle.Menu.spec
            base.copy(
                blurDp = base.blurDp.coerceAtLeast(18f),
                darkTintAlpha = 0.56f,
                darkFallbackColor = (tintColor ?: Color(0xFF141824)).copy(alpha = 0.72f),
                outerStrokeDp = 0.75f,
                innerRimStrokeDp = 0.45f,
                elevationDp = 24f
            )
        }
        EngineLiquidGlassSurface(
            cornerRadius = cornerRadius,
            spec = menuSpec,
            sceneLayer = activeScene,
            isDark = true,
            accentColor = accentColor,
            modifier = modifier
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    } else {
        Surface(
            shape = shape,
            color = if (fallbackBrush != null) Color.Transparent else fallbackContainerColor,
            tonalElevation = tonalElevation,
            border = BorderStroke(1.dp, fallbackBorderColor),
            modifier = modifier
        ) {
            Box(
                modifier = if (fallbackBrush != null) {
                    Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(fallbackBrush)
                } else {
                    Modifier.fillMaxWidth()
                }
            ) {
                content()
            }
        }
    }
}

/**
 * Shared container for ModalBottomSheet contents.
 * Uses EngineLiquidGlassSurface with top-rounded optical geometry when Liquid Glass is enabled,
 * and falls back cleanly to the existing Material You vertical gradient brush when disabled.
 */
@Composable
fun LiquidGlassSheetContainer(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 30.dp,
    tintColor: Color? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    fallbackBrush: Brush? = null,
    fallbackContainerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    content: @Composable BoxScope.() -> Unit
) {
    val isGlass = LocalLiquidGlassEnabled.current
    val topShape = RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius)

    if (isGlass) {
        val activeScene = LocalLiquidGlassScene.current
        val sheetSpec = remember(accentColor, tintColor) {
            val base = EngineGlassStyle.Menu.spec
            base.copy(
                blurDp = base.blurDp.coerceAtLeast(18f),
                darkTintAlpha = 0.54f,
                darkFallbackColor = (tintColor ?: Color(0xFF121622)).copy(alpha = 0.70f),
                outerStrokeDp = 0.75f,
                innerRimStrokeDp = 0.45f,
                elevationDp = 24f
            )
        }
        EngineLiquidGlassSurface(
            cornerRadius = cornerRadius,
            spec = sheetSpec,
            sceneLayer = activeScene,
            isDark = true,
            accentColor = accentColor,
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    } else {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(topShape)
                .then(
                    if (fallbackBrush != null) Modifier.background(fallbackBrush)
                    else Modifier.background(fallbackContainerColor)
                )
        ) {
            content()
        }
    }
}

/**
 * Drop-in AlertDialog replacement that adopts com.liquidglass optical glass when enabled
 * and falls back cleanly to the native Material 3 AlertDialog when disabled.
 */
@Composable
fun LiquidGlassAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    shape: Shape = RoundedCornerShape(28.dp),
    tintColor: Color? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    fallbackContainerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    titleContentColor: Color = Color.White,
    textContentColor: Color = Color.White.copy(alpha = 0.84f),
    properties: DialogProperties = DialogProperties()
) {
    val isGlass = LocalLiquidGlassEnabled.current

    if (isGlass) {
        Dialog(
            onDismissRequest = onDismissRequest,
            properties = properties
        ) {
            LiquidGlassDialogCard(
                cornerRadius = 28.dp,
                tintColor = tintColor,
                accentColor = accentColor,
                fallbackContainerColor = fallbackContainerColor,
                modifier = modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 22.dp)
                ) {
                    if (icon != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CompositionLocalProvider(LocalContentColor provides accentColor) {
                                icon()
                            }
                        }
                    }

                    if (title != null) {
                        CompositionLocalProvider(LocalContentColor provides titleContentColor) {
                            ProvideTextStyle(
                                value = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            ) {
                                title()
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    if (text != null) {
                        CompositionLocalProvider(LocalContentColor provides textContentColor) {
                            ProvideTextStyle(value = MaterialTheme.typography.bodyMedium) {
                                text()
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (dismissButton != null) {
                            dismissButton()
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        confirmButton()
                    }
                }
            }
        }
    } else {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            confirmButton = confirmButton,
            modifier = modifier,
            dismissButton = dismissButton,
            icon = icon,
            title = title,
            text = text,
            shape = shape,
            containerColor = fallbackContainerColor,
            titleContentColor = titleContentColor,
            textContentColor = textContentColor,
            properties = properties
        )
    }
}
