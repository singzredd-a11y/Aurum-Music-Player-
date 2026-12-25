package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.graphics.ColorUtils
import com.example.data.model.TrackEntity
import com.example.ui.components.MetaballCategoryRowGeometry.Companion.lerp
import com.example.ui.components.MetaballCategoryRowGeometry.Companion.smoothstep
import com.example.ui.glass.LiquidGlassBackdropState
import com.example.ui.glass.LiquidGlassDefaults
import com.example.ui.glass.LiquidGlassPathSurface
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.LocalLiquidGlassBackdrop
import com.example.ui.glass.LocalLiquidGlassEnabled
import com.example.ui.glass.materialYouDarkAccentSurface
import com.example.ui.theme.AppFontFamily
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

private data class LibraryCategoryItem(
    val key: String,
    val label: String
)

private val LIBRARY_CATEGORIES = listOf(
    LibraryCategoryItem("songs", "Songs"),
    LibraryCategoryItem("artists", "Artists"),
    LibraryCategoryItem("albums", "Albums"),
    LibraryCategoryItem("playlists", "Playlists"),
    LibraryCategoryItem("folders", "Folders")
)

/**
 * Apple iPhone / iOS-style More Options / Filter icon featuring three centered horizontal
 * rounded strokes of descending length (long top, medium middle, short bottom).
 */
@Composable
internal fun IosMoreOptionsLinesIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(20.dp)
            .semantics { contentDescription = "Library Options" }
    ) {
        val w = size.width
        val h = size.height
        val strokeW = 2.05.dp.toPx()

        // Top stroke (longest)
        drawLine(
            color = tint,
            start = Offset(w * 0.14f, h * 0.27f),
            end = Offset(w * 0.86f, h * 0.27f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
        // Middle stroke (medium)
        drawLine(
            color = tint,
            start = Offset(w * 0.27f, h * 0.50f),
            end = Offset(w * 0.73f, h * 0.50f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
        // Bottom stroke (shortest)
        drawLine(
            color = tint,
            start = Offset(w * 0.40f, h * 0.73f),
            end = Offset(w * 0.60f, h * 0.73f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Floating Liquid Glass top controls for the Library screen:
 * - Top-left floating circular Library icon button that organically morphs ("gives birth")
 *   into a staggered single-row set of all 5 category capsules (`Songs`, `Artists`, `Albums`,
 *   `Playlists`, `Folders`) and relaxes cleanly back into a single circular button on tap.
 * - Top-right floating circular iOS 3-stroke More Options button that morphs seamlessly into
 *   a floating Liquid Glass popup menu containing Locate Song, Selection Mode, Create New
 *   Playlist, and Sort By controls.
 */
@Composable
internal fun LibraryFloatingHeaderOverlay(
    libraryTab: String,
    isCategoriesExpanded: Boolean,
    isMenuExpanded: Boolean,
    sortKey: String,
    sortAsc: Boolean,
    selectMode: Boolean,
    currentTrack: TrackEntity?,
    navTintBase: Color,
    accentColor: Color,
    onToggleCategories: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onToggleMenu: () -> Unit,
    onDismissMenu: () -> Unit,
    onLocateCurrentSong: () -> Unit,
    onToggleSelectMode: () -> Unit,
    onCreateNewPlaylist: () -> Unit,
    onSelectSortKey: (String) -> Unit,
    onToggleSortDirection: () -> Unit,
    modifier: Modifier = Modifier,
    backdropState: LiquidGlassBackdropState? = LocalLiquidGlassBackdrop.current
) {
    BackHandler(enabled = isMenuExpanded || isCategoriesExpanded) {
        if (isMenuExpanded) {
            onDismissMenu()
        } else if (isCategoriesExpanded) {
            onToggleCategories()
        }
    }

    val isLiquidGlassEnabled = LocalLiquidGlassEnabled.current
    val m3Primary = MaterialTheme.colorScheme.primary
    val m3PrimaryContainer = MaterialTheme.colorScheme.primaryContainer

    val dynamicGlassTint = remember(navTintBase, accentColor, isLiquidGlassEnabled, m3Primary, m3PrimaryContainer) {
        if (!isLiquidGlassEnabled) {
            materialYouDarkAccentSurface(
                accentColor = androidx.compose.ui.graphics.lerp(accentColor, m3Primary, 0.30f),
                baseSurfaceColor = androidx.compose.ui.graphics.lerp(navTintBase, m3PrimaryContainer, 0.25f)
            )
        } else {
            val hsl = FloatArray(3)
            ColorUtils.colorToHSL(navTintBase.toArgb(), hsl)
            Color(
                ColorUtils.HSLToColor(
                    floatArrayOf(
                        hsl[0],
                        (hsl[1] * 0.70f).coerceIn(0.18f, 0.58f),
                        (hsl[2] * 0.42f).coerceIn(0.08f, 0.16f)
                    )
                )
            )
        }
    }

    val richAccent = remember(accentColor) {
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(accentColor.toArgb(), hsl)
        val isAchromatic = hsl[1] < 0.12f
        Color(
            ColorUtils.HSLToColor(
                floatArrayOf(
                    hsl[0],
                    if (isAchromatic) hsl[1] else hsl[1].coerceIn(0.54f, 0.95f),
                    if (isAchromatic) 0.92f else hsl[2].coerceIn(0.68f, 0.86f)
                )
            )
        )
    }

    val categoryYieldProgress by animateFloatAsState(
        targetValue = if (isCategoriesExpanded) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.84f,
            stiffness = 340f
        ),
        label = "libraryCategoryYield"
    )

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Top-left floating Library icon button <-> single-row 5 category capsules
        MorphingLibraryCategoryBar(
            activeTab = libraryTab,
            expanded = isCategoriesExpanded,
            glassTintColor = dynamicGlassTint,
            accentColor = richAccent,
            backdropState = backdropState,
            onToggleExpanded = onToggleCategories,
            onSelectCategory = onSelectCategory,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .zIndex(1f)
        )

        // 2. Full-screen outside-touch scrim above category bar and list, strictly below popup menu
        if (isMenuExpanded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(1.5f)
                    .testTag("library_menu_scrim")
                    .semantics {
                        onClick(label = "Close menu") {
                            onDismissMenu()
                            true
                        }
                    }
                    .pointerInput(onDismissMenu) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            down.consume()
                            waitForUpOrCancellation()
                            onDismissMenu()
                        }
                    }
            )
        }

        // 3. Top-right floating 3-stroke More Options button <-> Liquid Glass popup menu
        MorphingMoreOptionsMenu(
            expanded = isMenuExpanded,
            yieldProgress = categoryYieldProgress,
            sortKey = sortKey,
            sortAsc = sortAsc,
            selectMode = selectMode,
            currentTrack = currentTrack,
            glassTintColor = dynamicGlassTint,
            accentColor = richAccent,
            backdropState = backdropState,
            onToggleExpanded = onToggleMenu,
            onDismiss = onDismissMenu,
            onLocateCurrentSong = onLocateCurrentSong,
            onToggleSelectMode = onToggleSelectMode,
            onCreateNewPlaylist = onCreateNewPlaylist,
            onSelectSortKey = onSelectSortKey,
            onToggleSortDirection = onToggleSortDirection,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .zIndex(2.5f)
        )
    }
}

@Composable
private fun MorphingLibraryCategoryBar(
    activeTab: String,
    expanded: Boolean,
    glassTintColor: Color,
    accentColor: Color,
    backdropState: LiquidGlassBackdropState?,
    onToggleExpanded: () -> Unit,
    onSelectCategory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val densityPx = density.density
    val rowHeightDp = 50.dp
    val verticalGapDp = 8.dp
    val rowHeightPx = with(density) { rowHeightDp.toPx() }
    val verticalGapPx = with(density) { verticalGapDp.toPx() }

    val pillAnims = remember { List(MetaballCategoryRowGeometry.TAB_COUNT) { Animatable(0f) } }
    val anchorDescentAnim = remember { Animatable(if (expanded) 1f else 0f) }

    LaunchedEffect(expanded) {
        if (expanded) {
            launch {
                anchorDescentAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.84f,
                        stiffness = 310f
                    )
                )
            }
            for (i in 0 until MetaballCategoryRowGeometry.TAB_COUNT) {
                launch {
                    if (i > 0) kotlinx.coroutines.delay(i * 28L)
                    pillAnims[i].animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = 0.80f,
                            stiffness = 340f
                        )
                    )
                }
            }
        } else {
            launch {
                anchorDescentAnim.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = 0.88f,
                        stiffness = 360f
                    )
                )
            }
            for (i in (MetaballCategoryRowGeometry.TAB_COUNT - 1) downTo 0) {
                val reverseIdx = (MetaballCategoryRowGeometry.TAB_COUNT - 1) - i
                launch {
                    if (reverseIdx > 0) kotlinx.coroutines.delay(reverseIdx * 20L)
                    pillAnims[i].animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = 0.88f,
                            stiffness = 410f
                        )
                    )
                }
            }
        }
    }

    val activeIndex = remember(activeTab) {
        LIBRARY_CATEGORIES.indexOfFirst { it.key == activeTab }.coerceAtLeast(0)
    }
    val animatedActiveSlot by animateFloatAsState(
        targetValue = activeIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 320f),
        label = "libraryActiveSlotHighlight"
    )

    val barStyle = remember(glassTintColor, accentColor, expanded) {
        LiquidGlassDefaults.navigationStyle(
            tintColor = glassTintColor,
            accentColor = accentColor
        ).copy(
            tintOpacity = 0.22f,
            blurRadius = 3.8.dp,
            accentRimStrength = if (expanded) 0.34f else 0.24f,
            shadowElevation = 12.dp
        )
    }

    val anchorOrbStyle = remember(glassTintColor, accentColor, expanded) {
        LiquidGlassDefaults.buttonStyle(
            tintColor = glassTintColor,
            accentColor = accentColor,
            isEmphasized = false
        ).copy(
            tintOpacity = 0.22f,
            blurRadius = 3.8.dp,
            shadowElevation = 12.dp,
            accentRimStrength = if (expanded) 0.38f else 0.24f
        )
    }

    val metaballGeo = remember { MetaballCategoryRowGeometry() }
    val isLiquidGlassEnabled = LocalLiquidGlassEnabled.current
    val currentDescent = anchorDescentAnim.value.coerceIn(0f, 1f)
    val totalHeightDp = rowHeightDp + (rowHeightDp + verticalGapDp) * currentDescent

    BoxWithConstraints(modifier = modifier.height(totalHeightDp)) {
        val widthPx = constraints.maxWidth.toFloat()
        val responsiveFontSize = if (maxWidth < 360.dp) 12.sp else 13.sp

        val progressSnapshot = remember { FloatArray(MetaballCategoryRowGeometry.TAB_COUNT) }
        fun readLatestProgress(): FloatArray {
            for (i in 0 until MetaballCategoryRowGeometry.TAB_COUNT) {
                progressSnapshot[i] = pillAnims[i].value
            }
            return progressSnapshot
        }

        metaballGeo.update(
            widthPx = widthPx,
            heightPx = rowHeightPx,
            density = densityPx,
            pillProgress = readLatestProgress(),
            anchorDescentProgress = currentDescent
        )

        val currentSdfRightPx = lerp(
            rowHeightPx,
            widthPx,
            smoothstep(
                0.02f,
                0.92f,
                pillAnims[MetaballCategoryRowGeometry.TAB_COUNT - 1].value
                    .coerceAtLeast(pillAnims[0].value * 0.35f)
            )
        ).coerceAtLeast(rowHeightPx)

        // Row 1: Full-width morphing 5 category capsules ("Songs", "Artists", "Albums", "Playlists", "Folders")
        if (metaballGeo.hasVisiblePills) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(rowHeightDp)
                    .align(Alignment.TopStart)
            ) {
                LiquidGlassPathSurface(
                    pathProvider = {
                        metaballGeo.update(
                            widthPx = widthPx,
                            heightPx = rowHeightPx,
                            density = densityPx,
                            pillProgress = readLatestProgress(),
                            anchorDescentProgress = currentDescent
                        )
                        metaballGeo.combinedPath
                    },
                    style = barStyle,
                    backdropState = backdropState,
                    sdfRectProvider = { size ->
                        Rect(0f, 0f, currentSdfRightPx.coerceAtMost(size.width), size.height)
                    },
                    modifier = Modifier.fillMaxSize(),
                    innerOverlay = {
                        val lowIdx = floor(animatedActiveSlot).toInt().coerceIn(0, MetaballCategoryRowGeometry.TAB_COUNT - 1)
                        val highIdx = ceil(animatedActiveSlot).toInt().coerceIn(0, MetaballCategoryRowGeometry.TAB_COUNT - 1)
                        val frac = (animatedActiveSlot - lowIdx).coerceIn(0f, 1f)

                        val pDrop = lerp(pillAnims[lowIdx].value, pillAnims[highIdx].value, frac)
                        val dropAlpha = smoothstep(0.32f, 0.85f, pDrop)
                        if (dropAlpha > 0.01f) {
                            val dropCx = lerp(metaballGeo.currentCenterXPx[lowIdx], metaballGeo.currentCenterXPx[highIdx], frac)
                            val dropHw = lerp(metaballGeo.currentHalfWidthPx[lowIdx], metaballGeo.currentHalfWidthPx[highIdx], frac)
                            val dropHh = lerp(metaballGeo.currentHalfHeightPx[lowIdx], metaballGeo.currentHalfHeightPx[highIdx], frac)

                            val inset = 2.dp.toPx()
                            val left = dropCx - dropHw + inset
                            val right = dropCx + dropHw - inset
                            val top = (size.height * 0.5f) - dropHh + inset
                            val h = ((dropHh - inset) * 2f).coerceAtLeast(10f)
                            val w = (right - left).coerceAtLeast(10f)
                            val corner = CornerRadius(h * 0.5f, h * 0.5f)

                            if (isLiquidGlassEnabled) {
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            accentColor.copy(alpha = 0.26f * dropAlpha),
                                            Color.White.copy(alpha = 0.09f * dropAlpha)
                                        ),
                                        startY = top,
                                        endY = top + h
                                    ),
                                    topLeft = Offset(left, top),
                                    size = Size(w, h),
                                    cornerRadius = corner
                                )
                            } else {
                                drawRoundRect(
                                    color = accentColor.copy(alpha = 0.24f * dropAlpha),
                                    topLeft = Offset(left, top),
                                    size = Size(w, h),
                                    cornerRadius = corner
                                )
                            }
                        }
                    }
                )
            }
        }

        // Gliding Floating Circular Library Orb: rests top-left (x=0, y=0) and glides smoothly beneath "Songs" when expanded
        val isLightBarSurface = !isLiquidGlassEnabled && ColorUtils.calculateLuminance(glassTintColor.toArgb()) > 0.48
        val barContentPrimary = if (isLightBarSurface) Color(0xFF1C1B1F) else Color.White
        val anchorIconColor by animateColorAsState(
            targetValue = if (expanded) accentColor else barContentPrimary,
            animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
            label = "libraryAnchorIconColor"
        )
        val anchorScaleAnim = remember { Animatable(1f) }
        LaunchedEffect(expanded) {
            anchorScaleAnim.animateTo(0.90f, tween(90, easing = FastOutSlowInEasing))
            anchorScaleAnim.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 340f))
        }

        val anchorOffsetXPx = (metaballGeo.anchorCenterXPx - rowHeightPx * 0.5f).coerceAtLeast(0f)
        val anchorOffsetYPx = (metaballGeo.anchorCenterYPx - rowHeightPx * 0.5f).coerceAtLeast(0f)

        LiquidGlassSurface(
            shape = CircleShape,
            style = anchorOrbStyle,
            backdropState = backdropState,
            modifier = Modifier
                .offset { IntOffset(anchorOffsetXPx.roundToInt(), anchorOffsetYPx.roundToInt()) }
                .size(rowHeightDp)
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .testTag("library_categories_toggle_button")
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true, color = accentColor.copy(alpha = 0.28f)),
                    role = Role.Button,
                    onClick = onToggleExpanded
                )
                .zIndex(2f),
            contentAlignment = Alignment.Center
        ) {
            IosLibraryIcon(
                tint = anchorIconColor,
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer {
                        val s = anchorScaleAnim.value
                        scaleX = s
                        scaleY = s
                    }
                    .semantics {
                        contentDescription = if (expanded) {
                            "Collapse library categories"
                        } else {
                            "Expand library categories"
                        }
                    }
            )
        }

        // 5 Generously Sized Staggered Category Capsule Pills across the full top row
        LIBRARY_CATEGORIES.forEachIndexed { index, category ->
            val isSelected = activeTab == category.key
            val textColor by animateColorAsState(
                targetValue = if (isSelected) barContentPrimary else barContentPrimary.copy(alpha = 0.80f),
                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                label = "categoryText$index"
            )

            val slotLeft = metaballGeo.slotLeftPx[index]
            val slotW = metaballGeo.slotWidthPx[index]

            Box(
                modifier = Modifier
                    .offset { IntOffset(slotLeft.roundToInt(), 0) }
                    .width(with(density) { slotW.toDp() })
                    .height(rowHeightDp)
                    .graphicsLayer {
                        val p = pillAnims[index].value
                        translationX = metaballGeo.currentCenterXPx[index] - metaballGeo.slotCenterXPx[index]
                        val sx = lerp(0.55f, 1.0f, smoothstep(0.08f, 0.82f, p))
                        val sy = lerp(0.65f, 1.0f, smoothstep(0.04f, 0.68f, p))
                        scaleX = sx
                        scaleY = sy
                        alpha = smoothstep(0.22f, 0.68f, p)
                    }
                    .clip(CircleShape)
                    .testTag("library_category_${category.key}")
                    .then(
                        if (expanded) {
                            Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true, color = accentColor.copy(alpha = 0.24f)),
                                role = Role.Tab,
                                onClick = { onSelectCategory(category.key) }
                            )
                        } else {
                            Modifier
                        }
                    )
                    .zIndex(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = category.label,
                    fontFamily = AppFontFamily,
                    fontSize = responsiveFontSize,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = textColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun MorphingMoreOptionsMenu(
    expanded: Boolean,
    yieldProgress: Float,
    sortKey: String,
    sortAsc: Boolean,
    selectMode: Boolean,
    currentTrack: TrackEntity?,
    glassTintColor: Color,
    accentColor: Color,
    backdropState: LiquidGlassBackdropState?,
    onToggleExpanded: () -> Unit,
    onDismiss: () -> Unit,
    onLocateCurrentSong: () -> Unit,
    onToggleSelectMode: () -> Unit,
    onCreateNewPlaylist: () -> Unit,
    onSelectSortKey: (String) -> Unit,
    onToggleSortDirection: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val closedSizeDp = 50.dp
    val expandedWidthDp = 248.dp
    val closedPx = with(density) { closedSizeDp.roundToPx() }
    val expandedWidthPx = with(density) { expandedWidthDp.roundToPx() }

    val menuMorph = remember { Animatable(0f) }
    LaunchedEffect(expanded) {
        if (expanded) {
            menuMorph.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = 350f
                )
            )
        } else {
            menuMorph.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.90f,
                    stiffness = 420f
                )
            )
        }
    }

    val p = menuMorph.value.coerceIn(0f, 1f)
    val currentCornerDp = lerp(25f, 22f, p).dp
    val currentShape = RoundedCornerShape(currentCornerDp)

    val morphingStyle = LiquidGlassDefaults.popupStyle(
        tintColor = glassTintColor,
        accentColor = accentColor
    ).copy(
        tintOpacity = lerp(0.14f, 0.43f, p),
        blurRadius = lerp(3.0f, 16.0f, p).dp,
        refractionStrength = lerp(16f, 12f, p).dp,
        rimWidth = lerp(16f, 18f, p).dp,
        lensZoom = lerp(0.068f, 0.020f, p),
        adaptiveDarkening = lerp(0.20f, 0.34f, p),
        specularIntensity = lerp(1.02f, 1.12f, p),
        shadowElevation = lerp(13f, 20f, p).dp,
        accentRimStrength = lerp(0.24f, 0.32f, p),
        enginePreset = if (p > 0.35f) com.liquidglass.LiquidGlassStyle.Menu else com.liquidglass.LiquidGlassStyle.Orb
    )

    // Smoothly step aside when the top-left Library categories strip claims the full top row
    val buttonAlpha = (1f - yieldProgress * 1.45f).coerceIn(0f, 1f)
    val buttonScale = lerp(1f, 0.72f, yieldProgress)

    LiquidGlassSurface(
        shape = currentShape,
        style = morphingStyle,
        backdropState = backdropState,
        cornerRadiusHint = currentCornerDp,
        contentAlignment = Alignment.TopEnd,
        modifier = modifier
            .graphicsLayer {
                alpha = buttonAlpha
                scaleX = buttonScale
                scaleY = buttonScale
                transformOrigin = TransformOrigin(1f, 0.5f)
            }
            .then(
                if (!expanded && yieldProgress < 0.15f) {
                    Modifier
                        .testTag("library_more_options_button")
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true, color = accentColor.copy(alpha = 0.25f)),
                            role = Role.Button,
                            onClick = onToggleExpanded
                        )
                } else if (expanded) {
                    // Consume background taps inside the popup card so they do not fall through to the dismiss scrim
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                } else {
                    Modifier
                }
            )
    ) {
        val isLiquidGlassEnabled = LocalLiquidGlassEnabled.current
        val isLightMenuSurface = !isLiquidGlassEnabled && ColorUtils.calculateLuminance(glassTintColor.toArgb()) > 0.48
        val menuIconTint = if (isLightMenuSurface) Color(0xFF1C1B1F) else Color.White
        Layout(
            content = {
                // Child 0: Resting 3-stroke iOS More Options icon
                Box(
                    modifier = Modifier.size(closedSizeDp),
                    contentAlignment = Alignment.Center
                ) {
                    IosMoreOptionsLinesIcon(tint = menuIconTint)
                }

                // Child 1: Fixed-width popup menu column (prevents mid-morph text wrapping/reflow)
                Column(
                    modifier = Modifier
                        .width(expandedWidthDp)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    // Header row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp, end = 2.dp, top = 2.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Library Options",
                            fontFamily = AppFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = menuIconTint.copy(alpha = 0.72f)
                        )
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(menuIconTint.copy(alpha = 0.10f))
                                .clickable(
                                    enabled = expanded,
                                    onClick = onDismiss
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close options",
                                tint = menuIconTint.copy(alpha = 0.85f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Action 1: Song Locate
                    MorphingMenuActionRow(
                        icon = Icons.Rounded.GpsFixed,
                        title = "Locate Current Song",
                        subtitle = currentTrack?.title ?: "Nothing playing",
                        enabled = expanded && currentTrack != null,
                        accentColor = accentColor,
                        rowIndex = 0,
                        morphProgress = p,
                        testTag = "library_menu_locate",
                        onClick = {
                            onDismiss()
                            onLocateCurrentSong()
                        }
                    )

                    // Action 2: Selection Mode
                    MorphingMenuActionRow(
                        icon = Icons.Rounded.CheckCircle,
                        title = if (selectMode) "Exit Selection Mode" else "Selection Mode",
                        subtitle = null,
                        enabled = expanded,
                        accentColor = accentColor,
                        isHighlighted = selectMode,
                        rowIndex = 1,
                        morphProgress = p,
                        testTag = "library_menu_select_mode",
                        onClick = {
                            onDismiss()
                            onToggleSelectMode()
                        }
                    )

                    // Action 3: Create New Playlist
                    MorphingMenuActionRow(
                        icon = Icons.Rounded.PlaylistAdd,
                        title = "Create New Playlist",
                        subtitle = null,
                        enabled = expanded,
                        accentColor = accentColor,
                        rowIndex = 2,
                        morphProgress = p,
                        testTag = "library_menu_create_playlist",
                        onClick = {
                            onDismiss()
                            onCreateNewPlaylist()
                        }
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(
                        thickness = 0.7.dp,
                        color = menuIconTint.copy(alpha = 0.14f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Sort By Header + Direction Toggle Pill
                    val sortHeaderT = smoothstep(0.32f, 0.82f, p)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .graphicsLayer {
                                alpha = sortHeaderT
                                translationY = (1f - sortHeaderT) * -6.dp.toPx()
                            },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SORT BY",
                            fontFamily = AppFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.9.sp,
                            color = menuIconTint.copy(alpha = 0.56f)
                        )
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.16f))
                                .clickable(enabled = expanded, onClick = onToggleSortDirection)
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (sortAsc) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                                contentDescription = if (sortAsc) "Ascending" else "Descending",
                                tint = accentColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (sortAsc) "Asc" else "Desc",
                                fontFamily = AppFontFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = accentColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Sort Options
                    val sortOptions = remember {
                        listOf(
                            Triple("added", "Date Added", Icons.Rounded.Schedule),
                            Triple("name", "Title", Icons.Rounded.SortByAlpha),
                            Triple("duration", "Duration", Icons.Rounded.Timer)
                        )
                    }
                    sortOptions.forEachIndexed { idx, (key, label, icon) ->
                        val isActive = sortKey == key
                        MorphingSortOptionRow(
                            icon = icon,
                            label = label,
                            isActive = isActive,
                            sortAsc = sortAsc,
                            enabled = expanded,
                            accentColor = accentColor,
                            rowIndex = 4 + idx,
                            morphProgress = p,
                            testTag = "library_menu_sort_$key",
                            onClick = { onSelectSortKey(key) }
                        )
                    }
                }
            }
        ) { measurables, _ ->
            val iconPlaceable = measurables[0].measure(Constraints.fixed(closedPx, closedPx))
            val menuPlaceable = measurables[1].measure(Constraints.fixedWidth(expandedWidthPx))

            val curW = lerp(closedPx.toFloat(), expandedWidthPx.toFloat(), p)
                .roundToInt()
                .coerceAtLeast(closedPx)
            val curH = lerp(closedPx.toFloat(), menuPlaceable.height.toFloat(), p)
                .roundToInt()
                .coerceAtLeast(closedPx)

            layout(curW, curH) {
                if (p < 0.45f) {
                    val iconFade = 1f - smoothstep(0.0f, 0.34f, p)
                    iconPlaceable.placeRelativeWithLayer(
                        x = curW - closedPx,
                        y = 0
                    ) {
                        alpha = iconFade
                        val s = lerp(1f, 0.72f, 1f - iconFade)
                        scaleX = s
                        scaleY = s
                    }
                }
                if (p > 0.01f) {
                    menuPlaceable.placeRelativeWithLayer(x = 0, y = 0) {
                        alpha = smoothstep(0.14f, 0.68f, p)
                        val s = lerp(0.88f, 1f, p)
                        scaleX = s
                        scaleY = s
                        transformOrigin = TransformOrigin(0.92f, 0.06f)
                    }
                }
            }
        }
    }
}

@Composable
private fun MorphingMenuActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    enabled: Boolean,
    accentColor: Color,
    rowIndex: Int,
    morphProgress: Float,
    testTag: String,
    onClick: () -> Unit,
    isHighlighted: Boolean = false
) {
    val start = 0.14f + rowIndex * 0.055f
    val rowT = smoothstep(start, (start + 0.42f).coerceAtMost(1f), morphProgress)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = rowT * (if (enabled || rowT < 0.99f) 1f else 0.46f)
                translationY = (1f - rowT) * -8.dp.toPx()
            }
            .clip(RoundedCornerShape(13.dp))
            .background(
                if (isHighlighted) accentColor.copy(alpha = 0.18f) else Color.Transparent
            )
            .testTag(testTag)
            .clickable(
                enabled = enabled,
                indication = ripple(bounded = true, color = accentColor.copy(alpha = 0.22f)),
                interactionSource = remember { MutableInteractionSource() },
                onClick = onClick
            )
            .padding(horizontal = 8.dp, vertical = 9.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isHighlighted) accentColor else Color.White.copy(alpha = 0.90f),
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(11.dp))
            Text(
                text = title,
                fontFamily = AppFontFamily,
                fontSize = 14.sp,
                fontWeight = if (isHighlighted) FontWeight.SemiBold else FontWeight.Medium,
                color = if (isHighlighted) accentColor else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
        if (subtitle != null) {
            Text(
                text = subtitle,
                fontFamily = AppFontFamily,
                fontSize = 11.5.sp,
                color = Color.White.copy(alpha = 0.56f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 30.dp, top = 1.dp)
            )
        }
    }
}

@Composable
private fun MorphingSortOptionRow(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    sortAsc: Boolean,
    enabled: Boolean,
    accentColor: Color,
    rowIndex: Int,
    morphProgress: Float,
    testTag: String,
    onClick: () -> Unit
) {
    val start = 0.16f + rowIndex * 0.055f
    val rowT = smoothstep(start, (start + 0.42f).coerceAtMost(1f), morphProgress)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = rowT
                translationY = (1f - rowT) * -8.dp.toPx()
            }
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isActive) accentColor.copy(alpha = 0.18f) else Color.Transparent
            )
            .testTag(testTag)
            .clickable(
                enabled = enabled,
                indication = ripple(bounded = true, color = accentColor.copy(alpha = 0.22f)),
                interactionSource = remember { MutableInteractionSource() },
                onClick = onClick
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isActive) accentColor else Color.White.copy(alpha = 0.72f),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(11.dp))
        Text(
            text = label,
            fontFamily = AppFontFamily,
            fontSize = 13.5.sp,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isActive) accentColor else Color.White.copy(alpha = 0.88f),
            modifier = Modifier.weight(1f)
        )
        if (isActive) {
            Icon(
                imageVector = if (sortAsc) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                contentDescription = null,
                tint = accentColor.copy(alpha = 0.85f),
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Selected",
                tint = accentColor,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
