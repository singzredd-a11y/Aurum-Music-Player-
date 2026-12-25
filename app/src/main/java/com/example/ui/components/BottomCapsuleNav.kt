package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ui.glass.LiquidGlassNavigationBar

/**
 * Modern floating bottom navigation bar backed by [LiquidGlassNavigationBar]:
 * 1. General capsule navigation bar containing Home, Library, and Settings icons
 *    with a translucent Liquid Glass drop highlight and localized backdrop refraction.
 * 2. Detached floating search orb on the right end side of the navigation bar.
 */
@Composable
fun BottomCapsuleNav(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    activeIconColor: Color? = null,
    activePillColor: Color? = null,
    navBgColor: Color? = null,
    bounceTrigger: Any? = null
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 6.dp)
            .height(54.dp)
    ) {
        val innerWidthPx = constraints.maxWidth.toFloat()
        LiquidGlassNavigationBar(
            selectedTab = selectedTab,
            onTabSelected = onTabSelected,
            widthPx = innerWidthPx,
            navHeightDp = 54.dp,
            orbGapDp = 10.dp,
            rawProgress = 0f,
            activeIconColor = activeIconColor ?: activePillColor,
            navBgColor = navBgColor,
            bounceTrigger = bounceTrigger,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
internal fun NavTabIcon(
    tabIndex: Int,
    tint: Color,
    modifier: Modifier = Modifier
) {
    when (tabIndex) {
        0 -> {
            IosHomeIcon(
                tint = tint,
                modifier = modifier
            )
        }
        1 -> {
            IosLibraryIcon(
                tint = tint,
                modifier = modifier
            )
        }
        2 -> {
            IosGridSettingsIcon(
                tint = tint,
                modifier = modifier
            )
        }
        3 -> {
            SearchMagnifierIcon(
                tint = tint,
                modifier = modifier
            )
        }
    }
}

/**
 * Apple Music iOS-style solid Home silhouette with softly rounded pitched roof,
 * smooth eave shoulders, rounded base corners, and clean rectangular doorway cutout.
 */
@Composable
private fun IosHomeIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Spacer(
        modifier = modifier
            .size(22.dp)
            .semantics { contentDescription = "Home" }
            .drawWithCache {
                val w = size.width
                val h = size.height

                val housePath = Path().apply {
                    // Start on bottom-left floor edge moving clockwise around outer silhouette
                    moveTo(w * 0.23f, h * 0.89f)
                    // Bottom-left rounded corner
                    quadraticTo(w * 0.16f, h * 0.89f, w * 0.16f, h * 0.81f)
                    // Left vertical wall up to eave shoulder
                    lineTo(w * 0.16f, h * 0.455f)
                    // Softly rounded left eave shoulder
                    quadraticTo(w * 0.16f, h * 0.395f, w * 0.21f, h * 0.352f)
                    // Left roof slope up toward rounded apex
                    lineTo(w * 0.445f, h * 0.142f)
                    // Smooth softly rounded roof apex
                    quadraticTo(w * 0.50f, h * 0.095f, w * 0.555f, h * 0.142f)
                    // Right roof slope down to right eave shoulder
                    lineTo(w * 0.79f, h * 0.352f)
                    // Softly rounded right eave shoulder
                    quadraticTo(w * 0.84f, h * 0.395f, w * 0.84f, h * 0.455f)
                    // Right vertical wall down to base corner
                    lineTo(w * 0.84f, h * 0.81f)
                    // Bottom-right rounded corner
                    quadraticTo(w * 0.84f, h * 0.89f, w * 0.77f, h * 0.89f)
                    // Right floor segment to doorway jamb
                    lineTo(w * 0.605f, h * 0.89f)
                    // Right doorway jamb up to softly rounded lintel corner
                    lineTo(w * 0.605f, h * 0.60f)
                    quadraticTo(w * 0.605f, h * 0.565f, w * 0.570f, h * 0.565f)
                    // Doorway top lintel across
                    lineTo(w * 0.430f, h * 0.565f)
                    quadraticTo(w * 0.395f, h * 0.565f, w * 0.395f, h * 0.60f)
                    // Left doorway jamb down to left floor segment
                    lineTo(w * 0.395f, h * 0.89f)
                    close()
                }

                onDrawBehind {
                    drawPath(path = housePath, color = tint)
                }
            }
    )
}

/**
 * Apple Music iOS-style Library icon: two tapered stacked album deck edges at the top
 * above a rounded vertical album card containing a clean beamed double eighth-note cutout.
 */
@Composable
internal fun IosLibraryIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Spacer(
        modifier = modifier
            .size(24.dp)
            .semantics { contentDescription = "Library" }
            .drawWithCache {
                val w = size.width
                val h = size.height

                // 1. Topmost stacked deck edge (narrower beveled pill, balanced right reach)
                val topTabPath = Path().apply {
                    moveTo(w * 0.32f, h * 0.085f)
                    lineTo(w * 0.715f, h * 0.085f)
                    quadraticTo(w * 0.752f, h * 0.085f, w * 0.768f, h * 0.125f)
                    lineTo(w * 0.768f, h * 0.136f)
                    lineTo(w * 0.272f, h * 0.136f)
                    lineTo(w * 0.272f, h * 0.125f)
                    quadraticTo(w * 0.286f, h * 0.085f, w * 0.32f, h * 0.085f)
                    close()
                }

                // 2. Middle stacked deck edge (wider beveled pill, slightly extended on right)
                val midTabPath = Path().apply {
                    moveTo(w * 0.242f, h * 0.182f)
                    lineTo(w * 0.790f, h * 0.182f)
                    quadraticTo(w * 0.824f, h * 0.182f, w * 0.840f, h * 0.226f)
                    lineTo(w * 0.840f, h * 0.238f)
                    lineTo(w * 0.196f, h * 0.238f)
                    lineTo(w * 0.196f, h * 0.226f)
                    quadraticTo(w * 0.210f, h * 0.182f, w * 0.242f, h * 0.182f)
                    close()
                }

                // 3. Front rounded album card body (slightly larger overall + extra width on right-hand side)
                val cardPath = Path().apply {
                    addRoundRect(
                        RoundRect(
                            rect = Rect(
                                left = w * 0.168f,
                                top = h * 0.290f,
                                right = w * 0.872f,
                                bottom = h * 0.916f
                            ),
                            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                        )
                    )
                }

                // 4. Beamed double eighth-note cutout geometry centered proportionally inside card
                val noteCutoutPath = Path().apply {
                    // Left oval notehead
                    addOval(
                        Rect(
                            left = w * 0.300f,
                            top = h * 0.674f,
                            right = w * 0.456f,
                            bottom = h * 0.788f
                        )
                    )
                    // Right oval notehead (slightly higher matching upward beam slope)
                    addOval(
                        Rect(
                            left = w * 0.528f,
                            top = h * 0.642f,
                            right = w * 0.684f,
                            bottom = h * 0.756f
                        )
                    )
                    // Left upright stem
                    addRect(
                        Rect(
                            left = w * 0.406f,
                            top = h * 0.448f,
                            right = w * 0.456f,
                            bottom = h * 0.730f
                        )
                    )
                    // Right upright stem
                    addRect(
                        Rect(
                            left = w * 0.634f,
                            top = h * 0.412f,
                            right = w * 0.684f,
                            bottom = h * 0.700f
                        )
                    )
                    // Sloped top connecting beam
                    val beamPath = Path().apply {
                        moveTo(w * 0.406f, h * 0.450f)
                        lineTo(w * 0.684f, h * 0.408f)
                        lineTo(w * 0.684f, h * 0.480f)
                        lineTo(w * 0.406f, h * 0.522f)
                        close()
                    }
                    op(this, beamPath, PathOperation.Union)
                }

                val cutoutCardPath = Path().apply {
                    op(cardPath, noteCutoutPath, PathOperation.Difference)
                }

                onDrawBehind {
                    drawPath(path = topTabPath, color = tint)
                    drawPath(path = midTabPath, color = tint)
                    drawPath(path = cutoutCardPath, color = tint)
                }
            }
    )
}

/**
 * Apple Music iOS-style 2x2 rounded-square grid icon (matched to "New" in reference)
 * used for the Settings navigation tab.
 */
@Composable
private fun IosGridSettingsIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Spacer(
        modifier = modifier
            .size(22.dp)
            .semantics { contentDescription = "Settings" }
            .drawWithCache {
                val w = size.width
                val h = size.height
                val margin = w * 0.135f
                val gap = w * 0.095f
                val tileW = (w - 2f * margin - gap) * 0.5f
                val tileH = (h - 2f * margin - gap) * 0.5f
                val corner = CornerRadius(tileW * 0.21f, tileH * 0.21f)
                val tileSize = Size(tileW, tileH)

                val col1 = margin
                val col2 = margin + tileW + gap
                val row1 = margin
                val row2 = margin + tileH + gap

                onDrawBehind {
                    drawRoundRect(color = tint, topLeft = Offset(col1, row1), size = tileSize, cornerRadius = corner)
                    drawRoundRect(color = tint, topLeft = Offset(col2, row1), size = tileSize, cornerRadius = corner)
                    drawRoundRect(color = tint, topLeft = Offset(col1, row2), size = tileSize, cornerRadius = corner)
                    drawRoundRect(color = tint, topLeft = Offset(col2, row2), size = tileSize, cornerRadius = corner)
                }
            }
    )
}

@Composable
internal fun SearchMagnifierIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    val opaqueStrokeTint = tint.copy(alpha = 1f)
    Canvas(
        modifier = modifier
            .size(22.dp)
            .graphicsLayer {
                alpha = tint.alpha
                compositingStrategy = CompositingStrategy.Offscreen
            }
    ) {
        val w = size.width
        val h = size.height
        val strokeW = 2.1.dp.toPx()

        // Generous circular lens ring proportion
        val center = Offset(w * 0.42f, h * 0.42f)
        val radius = w * 0.33f

        // Draw outer circular lens ring at 100% stroke opacity
        drawCircle(
            color = opaqueStrokeTint,
            radius = radius,
            center = center,
            style = Stroke(width = strokeW)
        )

        // Small (very short) handle line in proportion at 100% stroke opacity
        // so the ring and stem blend seamlessly without double-alpha overriding at the junction.
        val cos45 = 0.7071f
        val sin45 = 0.7071f
        val handleStart = Offset(
            x = center.x + radius * cos45,
            y = center.y + radius * sin45
        )
        val handleLength = w * 0.16f
        val handleEnd = Offset(
            x = handleStart.x + handleLength * cos45,
            y = handleStart.y + handleLength * sin45
        )

        drawLine(
            color = opaqueStrokeTint,
            start = handleStart,
            end = handleEnd,
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
    }
}
