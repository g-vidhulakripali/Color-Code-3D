package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.BottleColor
import com.example.model.GameTheme
import com.example.model.ObjectShape
import com.example.model.PuzzleType
import com.example.model.SlotClueStatus

@Composable
fun BottleShelf3DStage(
    currentOrder: List<BottleColor>,
    spareOrder: List<BottleColor>,
    puzzleType: PuzzleType,
    currentDigits: List<Int>,
    pinnedIndices: Set<Int>,
    slotClues: Map<Int, SlotClueStatus>,
    radarArmed: Boolean,
    objectShape: ObjectShape,
    levelNumber: Int,
    theme: GameTheme,
    selectedIndex: Int?,
    lastSwapIndices: Pair<Int, Int>?,
    isInteractionLocked: Boolean,
    onBottleTap: (Int) -> Unit,
    onDirectSwap: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val isNumbers = puzzleType == PuzzleType.NUMBERS
    val density = LocalDensity.current
    val infiniteTransition = rememberInfiniteTransition(label = "stage_ambient")
    val fizzPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fizz_phase"
    )
    val swayAngle by infiniteTransition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "selected_sway"
    )

    var draggingUnifiedSlot by remember(levelNumber, currentOrder, spareOrder) { mutableStateOf<Int?>(null) }
    var dragOffsetX by remember(levelNumber, currentOrder, spareOrder) { mutableFloatStateOf(0f) }
    var dragOffsetY by remember(levelNumber, currentOrder, spareOrder) { mutableFloatStateOf(0f) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth()
        ) {
            val stageWidth = maxWidth
            val horizontalPadding = 8.dp
            val usableWidth = (stageWidth - horizontalPadding * 2).coerceAtLeast(220.dp)
            val slotCount = currentOrder.size.coerceAtLeast(3)
            val slotWidth = usableWidth / slotCount
            val bottleWidth = (slotWidth * 0.76f).coerceIn(40.dp, 80.dp)
            val bottleHeight = (bottleWidth * 1.66f).coerceIn(78.dp, 138.dp)
            val stageHeight = bottleHeight + 68.dp

            val slotWidthPx = with(density) { slotWidth.toPx() }
            val downThresholdPx = with(density) { 56.dp.toPx() }
            val latestSlotWidthPx by rememberUpdatedState(slotWidthPx)
            val latestDownThresholdPx by rememberUpdatedState(downThresholdPx)
            val latestSpareCount by rememberUpdatedState(spareOrder.size)
            val latestOnDirectSwap by rememberUpdatedState(onDirectSwap)

            val hoveredTargetUnifiedSlot: Int? = draggingUnifiedSlot?.let { origin ->
                computeDropTargetSlot(
                    originSlot = origin,
                    slotCount = slotCount,
                    spareCount = spareOrder.size,
                    slotWidthPx = slotWidthPx,
                    downThresholdPx = downThresholdPx,
                    dragOffsetX = dragOffsetX,
                    dragOffsetY = dragOffsetY
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stageHeight)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(78.dp)
                        .align(Alignment.BottomCenter)
                ) {
                    draw3DShelf(
                        slotCount = slotCount,
                        selectedIndex = selectedIndex,
                        hoveredTargetSlot = hoveredTargetUnifiedSlot,
                        draggingSlot = draggingUnifiedSlot,
                        pinnedIndices = pinnedIndices,
                        lastSwapIndices = lastSwapIndices,
                        theme = theme
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding)
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (slot in 0 until slotCount) {
                        val isSlotHighlighted = selectedIndex == slot || hoveredTargetUnifiedSlot == slot
                        val isPinned = slot in pinnedIndices
                        Box(
                            modifier = Modifier.width(slotWidth),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${slot + 1}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = when {
                                    isPinned -> theme.primaryAccent
                                    isSlotHighlighted -> theme.secondaryAccent
                                    else -> theme.textSecondary.copy(alpha = 0.85f)
                                },
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                currentOrder.forEachIndexed { slotIndex, bottleColor ->
                    key(bottleColor) {
                        val isDragging = draggingUnifiedSlot == slotIndex
                        val isPinned = slotIndex in pinnedIndices
                        val clueStatus = slotClues[slotIndex]
                        val isHoveredTarget = hoveredTargetUnifiedSlot == slotIndex &&
                            draggingUnifiedSlot != null && draggingUnifiedSlot != slotIndex
                        val isSelected = selectedIndex == slotIndex || isDragging
                        val wasRecentlySwapped = lastSwapIndices?.let {
                            it.first == slotIndex || it.second == slotIndex
                        } == true
                        val displayDigit = if (puzzleType == PuzzleType.NUMBERS) {
                            currentDigits.getOrNull(slotIndex)
                        } else {
                            null
                        }

                        val targetX = horizontalPadding + slotWidth * slotIndex + (slotWidth - bottleWidth) / 2f
                        val animatedX by animateDpAsState(
                            targetValue = targetX,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "object_x_${bottleColor.name}"
                        )

                        val liftY by animateDpAsState(
                            targetValue = when {
                                isDragging -> (-24).dp
                                isSelected -> (-16).dp
                                isHoveredTarget -> (-6).dp
                                else -> 0.dp
                            },
                            animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium),
                            label = "object_lift_${bottleColor.name}"
                        )

                        val scale by animateFloatAsState(
                            targetValue = when {
                                isDragging -> 1.15f
                                isSelected -> 1.09f
                                isHoveredTarget -> 1.05f
                                else -> 1f
                            },
                            animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
                            label = "object_scale_${bottleColor.name}"
                        )

                        val centerOffset = (slotCount - 1) / 2f
                        val perspectiveYaw by animateFloatAsState(
                            targetValue = when {
                                isDragging -> (dragOffsetX / 18f).coerceIn(-18f, 18f)
                                isSelected -> swayAngle
                                else -> (slotIndex - centerOffset) * -4.8f
                            },
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "object_yaw_${bottleColor.name}"
                        )

                        val tiltX by animateFloatAsState(
                            targetValue = if (isSelected) -8f else 0f,
                            animationSpec = spring(stiffness = Spring.StiffnessMedium),
                            label = "object_tilt_${bottleColor.name}"
                        )

                        val slotLabel = if (displayDigit != null) {
                            "Digit $displayDigit at slot ${slotIndex + 1}"
                        } else {
                            stringResource(R.string.cd_bottle_format, bottleColor.displayName, slotIndex + 1)
                        } + if (isSelected) stringResource(R.string.cd_selected_suffix) else ""

                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .offset(x = animatedX, y = (-32).dp + liftY)
                                .size(width = bottleWidth, height = bottleHeight + 20.dp)
                                .zIndex(
                                    when {
                                        isDragging -> 25f
                                        isSelected -> 14f
                                        wasRecentlySwapped -> 5f
                                        else -> 1f
                                    }
                                )
                        ) {
                            if (isPinned || clueStatus != null || radarArmed) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .zIndex(30f)
                                ) {
                                    when {
                                        isPinned -> PinBadge(theme = theme)
                                        clueStatus != null -> RadarClueBadge(status = clueStatus, theme = theme)
                                        radarArmed -> RadarTargetPulseChip(theme = theme)
                                    }
                                }
                            }

                            CollectibleObject3D(
                                objectShape = objectShape,
                                bottleColor = bottleColor,
                                displayDigit = displayDigit,
                                levelVariant = levelNumber,
                                isSelected = isSelected || isHoveredTarget,
                                isHighlightedSwap = wasRecentlySwapped,
                                highlightRingColor = when {
                                    isPinned -> theme.primaryAccent
                                    isHoveredTarget -> theme.primaryAccent
                                    else -> theme.secondaryAccent
                                },
                                fizzPhase = fizzPhase,
                                liftFraction = if (isSelected) 1f else 0f,
                                rotationYDeg = perspectiveYaw,
                                rotationXDeg = tiltX,
                                scale = scale,
                                dragTranslationX = if (isDragging) dragOffsetX else 0f,
                                dragTranslationY = if (isDragging) dragOffsetY.coerceIn(-64f, 92f) else 0f,
                                enabled = !isInteractionLocked,
                                contentDescription = slotLabel,
                                onClick = { onBottleTap(slotIndex) },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .size(width = bottleWidth, height = bottleHeight)
                                    .pointerInput(slotIndex, isInteractionLocked, slotCount, isPinned, radarArmed, isNumbers) {
                                        // Number Locks have no swapping: slots are only tapped to pick where a digit goes.
                                        if (isNumbers || isInteractionLocked || isPinned || radarArmed) return@pointerInput
                                        detectDragGestures(
                                            onDragStart = {
                                                draggingUnifiedSlot = slotIndex
                                                dragOffsetX = 0f
                                                dragOffsetY = 0f
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragOffsetX += dragAmount.x
                                                dragOffsetY += dragAmount.y
                                            },
                                            onDragEnd = {
                                                val target = computeDropTargetSlot(
                                                    originSlot = slotIndex,
                                                    slotCount = slotCount,
                                                    spareCount = latestSpareCount,
                                                    slotWidthPx = latestSlotWidthPx,
                                                    downThresholdPx = latestDownThresholdPx,
                                                    dragOffsetX = dragOffsetX,
                                                    dragOffsetY = dragOffsetY
                                                )
                                                draggingUnifiedSlot = null
                                                dragOffsetX = 0f
                                                dragOffsetY = 0f
                                                if (target != null && target != slotIndex) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    latestOnDirectSwap(slotIndex, target)
                                                }
                                            },
                                            onDragCancel = {
                                                draggingUnifiedSlot = null
                                                dragOffsetX = 0f
                                                dragOffsetY = 0f
                                            }
                                        )
                                    }
                                    .testTag("bottle_slot_$slotIndex")
                            )
                        }
                    }
                }
            }
        }

        if (spareOrder.isNotEmpty() && puzzleType == PuzzleType.COLORS) {
            Spacer(modifier = Modifier.height(6.dp))
            SpareDecoyTray(
                spareOrder = spareOrder,
                shelfCount = currentOrder.size,
                objectShape = objectShape,
                levelNumber = levelNumber,
                theme = theme,
                selectedIndex = selectedIndex,
                fizzPhase = fizzPhase,
                enabled = !isInteractionLocked,
                onTapSpare = onBottleTap
            )
        }
    }
}

@Composable
private fun SpareDecoyTray(
    spareOrder: List<BottleColor>,
    shelfCount: Int,
    objectShape: ObjectShape,
    levelNumber: Int,
    theme: GameTheme,
    selectedIndex: Int?,
    fizzPhase: Float,
    enabled: Boolean,
    onTapSpare: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = theme.surface.copy(alpha = 0.85f),
        border = BorderStroke(1.2.dp, theme.border),
        modifier = Modifier.padding(horizontal = 12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "SPARE DECOY",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                color = theme.textSecondary,
                maxLines = 1,
                softWrap = false
            )
            spareOrder.forEachIndexed { idx, bottleColor ->
                val unifiedIdx = shelfCount + idx
                val isSelected = selectedIndex == unifiedIdx
                CollectibleObject3D(
                    objectShape = objectShape,
                    bottleColor = bottleColor,
                    displayDigit = null,
                    levelVariant = levelNumber,
                    isSelected = isSelected,
                    isHighlightedSwap = false,
                    highlightRingColor = theme.primaryAccent,
                    fizzPhase = fizzPhase,
                    liftFraction = if (isSelected) 1f else 0f,
                    rotationYDeg = 0f,
                    rotationXDeg = if (isSelected) -8f else 0f,
                    scale = if (isSelected) 1.14f else 1f,
                    dragTranslationX = 0f,
                    dragTranslationY = 0f,
                    enabled = enabled,
                    contentDescription = "${bottleColor.displayName} spare decoy",
                    onClick = { onTapSpare(unifiedIdx) },
                    modifier = Modifier
                        .size(width = 36.dp, height = 50.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("spare_slot_$idx")
                )
            }
        }
    }
}

@Composable
private fun PinBadge(theme: GameTheme) {
    Surface(
        shape = CircleShape,
        color = theme.primaryAccent,
        shadowElevation = 4.dp
    ) {
        Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = "Pinned",
            tint = theme.onPrimaryAccent,
            modifier = Modifier
                .padding(3.dp)
                .size(11.dp)
        )
    }
}

@Composable
private fun RadarClueBadge(status: SlotClueStatus, theme: GameTheme) {
    val (label, bg) = when (status) {
        SlotClueStatus.EXACT -> "EXACT" to theme.successAccent
        SlotClueStatus.WRONG_SPOT -> "SWAP" to theme.primaryAccent
        SlotClueStatus.NOT_IN_CODE -> "NOT IN" to Color(0xFFFF6B6B)
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.ExtraBold),
            color = Color(0xFF101018),
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun RadarTargetPulseChip(theme: GameTheme) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = theme.secondaryAccent
    ) {
        Text(
            text = "SCAN",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.ExtraBold),
            color = Color.White,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun CollectibleObject3D(
    objectShape: ObjectShape,
    bottleColor: BottleColor,
    displayDigit: Int?,
    levelVariant: Int,
    isSelected: Boolean,
    isHighlightedSwap: Boolean,
    highlightRingColor: Color,
    fizzPhase: Float,
    liftFraction: Float,
    rotationYDeg: Float,
    rotationXDeg: Float,
    scale: Float,
    dragTranslationX: Float,
    dragTranslationY: Float,
    enabled: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current.density
    val interactionSource = remember { MutableInteractionSource() }
    val latestOnClick by rememberUpdatedState(onClick)

    Box(
        modifier = modifier
            .graphicsLayer {
                translationX = dragTranslationX
                translationY = dragTranslationY
                scaleX = scale
                scaleY = scale
                rotationY = rotationYDeg
                rotationX = rotationXDeg
                cameraDistance = 14f * density
            }
            .clip(RoundedCornerShape(16.dp))
            .semantics {
                this.contentDescription = contentDescription
            }
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = highlightRingColor),
                onClick = { latestOnClick() }
            )
            .padding(horizontal = 1.dp, vertical = 1.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            draw3DCollectibleObject(
                shape = objectShape,
                bottleColor = bottleColor,
                levelVariant = levelVariant,
                isSelected = isSelected,
                isHighlightedSwap = isHighlightedSwap,
                highlightRingColor = highlightRingColor,
                fizzPhase = fizzPhase,
                liftFraction = liftFraction
            )
        }

        if (displayDigit != null) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF121428).copy(alpha = 0.90f),
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f)),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .padding(top = 12.dp)
                    .size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "$displayDigit",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun SecretVault3DRow(
    secretOrder: List<BottleColor>,
    puzzleType: PuzzleType,
    secretDigits: List<Int>,
    objectShape: ObjectShape,
    levelNumber: Int,
    isRevealed: Boolean,
    theme: GameTheme,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = theme.surface.copy(alpha = 0.86f),
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            secretOrder.forEachIndexed { idx, bottleColor ->
                SecretVaultPod(
                    bottleColor = bottleColor,
                    revealedDigit = if (puzzleType == PuzzleType.NUMBERS) secretDigits.getOrNull(idx) else null,
                    objectShape = objectShape,
                    levelNumber = levelNumber,
                    isRevealed = isRevealed,
                    staggerIndex = idx,
                    podCount = secretOrder.size,
                    theme = theme
                )
            }
        }
    }
}

@Composable
private fun SecretVaultPod(
    bottleColor: BottleColor,
    revealedDigit: Int?,
    objectShape: ObjectShape,
    levelNumber: Int,
    isRevealed: Boolean,
    staggerIndex: Int,
    podCount: Int,
    theme: GameTheme
) {
    val density = LocalDensity.current.density
    val flipRotation by animateFloatAsState(
        targetValue = if (isRevealed) 180f else 0f,
        animationSpec = tween(
            durationMillis = 520,
            delayMillis = staggerIndex * 75,
            easing = FastOutSlowInEasing
        ),
        label = "vault_flip_$staggerIndex"
    )
    val showFrontRevealed = flipRotation > 90f
    val podWidth = if (podCount >= 7) 32.dp else if (podCount == 6) 36.dp else 40.dp
    val podHeight = if (podCount >= 7) 40.dp else 46.dp

    Box(
        modifier = Modifier
            .size(width = podWidth, height = podHeight)
            .graphicsLayer {
                rotationY = flipRotation
                cameraDistance = 12f * density
            },
        contentAlignment = Alignment.Center
    ) {
        if (!showFrontRevealed) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(theme.surfaceElevated, theme.bgBottom)
                    ),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                    size = size
                )
                drawRoundRect(
                    color = theme.secondaryAccent.copy(alpha = 0.45f),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                    style = Stroke(width = 1.4.dp.toPx())
                )
                val silW = w * 0.40f
                val silX = (w - silW) / 2f
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.08f),
                    topLeft = Offset(silX, h * 0.22f),
                    size = Size(silW, h * 0.62f),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }
            Text(
                text = if (revealedDigit != null) "#" else "?",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = theme.secondaryAccent.copy(alpha = 0.92f)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                    draw3DCollectibleObject(
                        shape = objectShape,
                        bottleColor = bottleColor,
                        levelVariant = levelNumber,
                        isSelected = false,
                        isHighlightedSwap = false,
                        highlightRingColor = theme.primaryAccent,
                        fizzPhase = 0.3f,
                        liftFraction = 0f,
                        isCompact = true
                    )
                }
                if (revealedDigit != null) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF101225).copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, Color.White),
                        modifier = Modifier.size(20.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "$revealedDigit",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.draw3DShelf(
    slotCount: Int,
    selectedIndex: Int?,
    hoveredTargetSlot: Int?,
    draggingSlot: Int?,
    pinnedIndices: Set<Int>,
    lastSwapIndices: Pair<Int, Int>?,
    theme: GameTheme
) {
    val w = size.width
    val h = size.height
    val topY = h * 0.14f
    val frontEdgeY = h * 0.62f
    val bottomY = h * 0.94f
    val inset = w * 0.045f

    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.Black.copy(alpha = 0.60f), Color.Transparent),
            center = Offset(w / 2f, h * 0.90f),
            radius = w * 0.52f
        ),
        topLeft = Offset(0f, h * 0.72f),
        size = Size(w, h * 0.28f)
    )

    val topPlane = Path().apply {
        moveTo(inset, topY)
        lineTo(w - inset, topY)
        lineTo(w, frontEdgeY)
        lineTo(0f, frontEdgeY)
        close()
    }
    drawPath(
        path = topPlane,
        brush = Brush.verticalGradient(
            colors = listOf(theme.shelfTop.copy(alpha = 0.92f), theme.shelfTop),
            startY = topY,
            endY = frontEdgeY
        )
    )

    drawLine(
        color = Color.White.copy(alpha = 0.30f),
        start = Offset(0f, frontEdgeY),
        end = Offset(w, frontEdgeY),
        strokeWidth = 2.dp.toPx()
    )

    val frontBevel = Path().apply {
        addRoundRect(
            RoundRect(
                rect = Rect(0f, frontEdgeY, w, bottomY),
                bottomLeft = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                bottomRight = CornerRadius(12.dp.toPx(), 12.dp.toPx())
            )
        )
    }
    drawPath(
        path = frontBevel,
        brush = Brush.verticalGradient(
            colors = listOf(theme.shelfFront, theme.shelfBottom),
            startY = frontEdgeY,
            endY = bottomY
        )
    )

    drawPath(
        path = frontBevel,
        color = theme.border.copy(alpha = 0.6f),
        style = Stroke(width = 1.dp.toPx())
    )

    val padHorizontalMargin = w * 0.025f
    val padSlotWidth = (w - padHorizontalMargin * 2) / slotCount
    val coasterCenterY = (topY + frontEdgeY) * 0.54f
    for (i in 0 until slotCount) {
        val cx = padHorizontalMargin + padSlotWidth * i + padSlotWidth / 2f
        val rx = (padSlotWidth * 0.34f).coerceAtMost(34.dp.toPx())
        val ry = 8.dp.toPx()
        val isHover = hoveredTargetSlot == i && draggingSlot != null && draggingSlot != i
        val isSel = selectedIndex == i || draggingSlot == i
        val isPin = i in pinnedIndices
        val isSwap = lastSwapIndices?.let { it.first == i || it.second == i } == true

        if (isHover || isSel || isPin || isSwap) {
            val glowColor = when {
                isPin -> theme.primaryAccent
                isHover -> theme.primaryAccent
                isSel -> theme.secondaryAccent
                else -> Color.White
            }
            drawOval(
                color = glowColor.copy(alpha = if (isHover || isPin) 0.45f else if (isSel) 0.34f else 0.14f),
                topLeft = Offset(cx - rx * 1.2f, coasterCenterY - ry * 1.35f),
                size = Size(rx * 2.4f, ry * 2.7f)
            )
        }

        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(theme.bgBottom.copy(alpha = 0.88f), theme.surfaceElevated),
                startY = coasterCenterY - ry,
                endY = coasterCenterY + ry
            ),
            topLeft = Offset(cx - rx, coasterCenterY - ry),
            size = Size(rx * 2f, ry * 2f)
        )
        drawOval(
            color = when {
                isPin || isHover -> theme.primaryAccent
                isSel -> theme.secondaryAccent
                else -> Color.White.copy(alpha = 0.20f)
            },
            topLeft = Offset(cx - rx, coasterCenterY - ry),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = if (isHover || isSel || isPin) 2.dp.toPx() else 1.dp.toPx())
        )
    }
}

internal fun computeDropTargetSlot(
    originSlot: Int,
    slotCount: Int,
    spareCount: Int,
    slotWidthPx: Float,
    downThresholdPx: Float,
    dragOffsetX: Float,
    dragOffsetY: Float
): Int? {
    if (originSlot !in 0 until slotCount || slotWidthPx <= 0f) return null
    if (spareCount > 0 && dragOffsetY > downThresholdPx) {
        return slotCount
    }
    val centerPx = originSlot * slotWidthPx + slotWidthPx / 2f + dragOffsetX
    return (centerPx / slotWidthPx).toInt().coerceIn(0, slotCount - 1)
}
