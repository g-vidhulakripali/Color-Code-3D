package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.model.BottleColor
import com.example.model.ObjectShape
import kotlin.math.PI
import kotlin.math.sin

fun DrawScope.draw3DCollectibleObject(
    shape: ObjectShape,
    bottleColor: BottleColor,
    levelVariant: Int,
    isSelected: Boolean,
    isHighlightedSwap: Boolean,
    highlightRingColor: Color,
    fizzPhase: Float,
    liftFraction: Float,
    isCompact: Boolean = false
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f

    if (!isCompact) {
        val shadowScale = 1f - 0.34f * liftFraction
        val shadowAlpha = 0.48f - 0.28f * liftFraction
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color.Black.copy(alpha = shadowAlpha), Color.Transparent),
                center = Offset(cx, h * 0.94f),
                radius = w * 0.44f * shadowScale
            ),
            topLeft = Offset(cx - w * 0.38f * shadowScale, h * 0.89f),
            size = Size(w * 0.76f * shadowScale, h * 0.10f)
        )
    }

    if (isSelected && !isCompact) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(highlightRingColor.copy(alpha = 0.44f), Color.Transparent),
                center = Offset(cx, h * 0.56f),
                radius = w * 0.60f
            ),
            topLeft = Offset(0f, h * 0.12f),
            size = Size(w, h * 0.84f)
        )
    }

    val outlineColor = when {
        isSelected -> Color.White
        isHighlightedSwap -> highlightRingColor.copy(alpha = 0.9f)
        else -> Color.White.copy(alpha = 0.46f)
    }
    val outlineStroke = if (isSelected) 2.2.dp.toPx() else 1.2.dp.toPx()

    when (shape) {
        ObjectShape.SODA_BOTTLE -> drawSodaBottle(bottleColor, levelVariant, fizzPhase, outlineColor, outlineStroke, isCompact)
        ObjectShape.BOBA_CUP -> drawBobaCup(bottleColor, levelVariant, fizzPhase, outlineColor, outlineStroke, isCompact)
        ObjectShape.POTION_FLASK -> drawPotionFlask(bottleColor, levelVariant, fizzPhase, outlineColor, outlineStroke, isCompact)
        ObjectShape.SPRAY_CAN -> drawSprayCan(bottleColor, levelVariant, outlineColor, outlineStroke, isCompact)
        ObjectShape.CRYSTAL_VIAL -> drawCrystalVial(bottleColor, levelVariant, outlineColor, outlineStroke, isCompact)
        ObjectShape.ENERGY_CELL -> drawEnergyCell(bottleColor, levelVariant, fizzPhase, outlineColor, outlineStroke, isCompact)
        ObjectShape.CANDY_JAR -> drawCandyJar(bottleColor, levelVariant, fizzPhase, outlineColor, outlineStroke, isCompact)
        ObjectShape.ROCKET_FLASK -> drawRocketFlask(bottleColor, levelVariant, fizzPhase, outlineColor, outlineStroke, isCompact)
    }
}

private fun DrawScope.drawCylinderBrush(bottleColor: BottleColor, left: Float, right: Float): Brush {
    return Brush.horizontalGradient(
        0.0f to bottleColor.shadowColor,
        0.18f to bottleColor.primaryColor,
        0.36f to bottleColor.highlightColor,
        0.60f to bottleColor.primaryColor,
        0.86f to bottleColor.shadowColor,
        1.0f to bottleColor.primaryColor.copy(alpha = 0.85f),
        startX = left,
        endX = right
    )
}

private fun DrawScope.drawLabelBadge(
    cx: Float,
    cy: Float,
    radius: Float,
    bottleColor: BottleColor,
    levelVariant: Int
) {
    when (levelVariant % 3) {
        0 -> {
            drawCircle(color = bottleColor.primaryColor, radius = radius, center = Offset(cx, cy))
            drawCircle(
                color = bottleColor.highlightColor,
                radius = radius * 0.55f,
                center = Offset(cx - radius * 0.2f, cy - radius * 0.2f)
            )
        }
        1 -> {
            val diamond = Path().apply {
                moveTo(cx, cy - radius * 1.15f)
                lineTo(cx + radius * 1.15f, cy)
                lineTo(cx, cy + radius * 1.15f)
                lineTo(cx - radius * 1.15f, cy)
                close()
            }
            drawPath(diamond, color = bottleColor.primaryColor)
            drawPath(diamond, color = bottleColor.labelAccentColor, style = Stroke(width = 1.4.dp.toPx()))
        }
        else -> {
            drawCircle(color = bottleColor.labelAccentColor, radius = radius * 1.08f, center = Offset(cx, cy))
            drawCircle(color = bottleColor.primaryColor, radius = radius * 0.72f, center = Offset(cx, cy))
        }
    }
}

private fun DrawScope.drawFizz(
    left: Float,
    right: Float,
    topY: Float,
    bottomY: Float,
    fizzPhase: Float,
    isCompact: Boolean
) {
    if (isCompact) return
    val width = right - left
    val seeds = listOf(0.28f, 0.48f, 0.68f, 0.38f, 0.58f)
    seeds.forEachIndexed { idx, xNorm ->
        val progress = (fizzPhase + idx * 0.21f) % 1f
        val by = bottomY - progress * (bottomY - topY)
        val bx = left + width * xNorm + sin((progress * 2f * PI).toFloat()) * width * 0.05f
        val r = (1.5f + (idx % 2) * 0.9f).dp.toPx()
        drawCircle(
            color = Color.White.copy(alpha = 0.48f * (1f - progress * 0.35f)),
            radius = r,
            center = Offset(bx, by)
        )
    }
}

private fun DrawScope.drawSodaBottle(
    bottleColor: BottleColor,
    levelVariant: Int,
    fizzPhase: Float,
    outlineColor: Color,
    outlineStroke: Float,
    isCompact: Boolean
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val bodyLeft = w * 0.16f
    val bodyRight = w * 0.84f
    val neckLeft = w * 0.33f
    val neckRight = w * 0.67f
    val capBottomY = h * 0.13f
    val shoulderTopY = h * 0.25f
    val bodyTopY = h * 0.36f
    val bodyBottomY = h * 0.90f
    val baseHeight = h * 0.065f
    val waistLeft = bodyLeft + (bodyRight - bodyLeft) * 0.05f
    val waistRight = bodyRight - (bodyRight - bodyLeft) * 0.05f
    val waistY = h * 0.64f

    val bottlePath = Path().apply {
        moveTo(neckLeft, capBottomY)
        lineTo(neckRight, capBottomY)
        lineTo(neckRight, shoulderTopY)
        cubicTo(neckRight, bodyTopY * 0.90f, bodyRight, shoulderTopY * 1.12f, bodyRight, bodyTopY)
        cubicTo(bodyRight, bodyTopY + (waistY - bodyTopY) * 0.65f, waistRight, waistY - h * 0.04f, waistRight, waistY)
        cubicTo(waistRight, waistY + h * 0.05f, bodyRight, bodyBottomY - h * 0.09f, bodyRight, bodyBottomY - baseHeight * 0.3f)
        cubicTo(bodyRight, bodyBottomY + baseHeight * 0.65f, bodyLeft, bodyBottomY + baseHeight * 0.65f, bodyLeft, bodyBottomY - baseHeight * 0.3f)
        cubicTo(bodyLeft, bodyBottomY - h * 0.09f, waistLeft, waistY + h * 0.05f, waistLeft, waistY)
        cubicTo(waistLeft, waistY - h * 0.04f, bodyLeft, bodyTopY + (waistY - bodyTopY) * 0.65f, bodyLeft, bodyTopY)
        cubicTo(bodyLeft, shoulderTopY * 1.12f, neckLeft, bodyTopY * 0.90f, neckLeft, shoulderTopY)
        close()
    }

    drawPath(bottlePath, brush = drawCylinderBrush(bottleColor, bodyLeft, bodyRight))
    drawFizz(bodyLeft, bodyRight, bodyTopY, bodyBottomY - h * 0.05f, fizzPhase, isCompact)

    // Label band
    val labelTopY = h * 0.48f
    val labelBottomY = h * 0.72f
    drawRoundRect(
        brush = Brush.horizontalGradient(
            listOf(Color(0xFF191B30), Color(0xFF393E6A), Color(0xFF191B30)),
            startX = bodyLeft,
            endX = bodyRight
        ),
        topLeft = Offset(bodyLeft + w * 0.02f, labelTopY),
        size = Size((bodyRight - bodyLeft) - w * 0.04f, labelBottomY - labelTopY),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
    )
    drawLabelBadge(cx, (labelTopY + labelBottomY) / 2f, w * 0.11f, bottleColor, levelVariant)

    // Specular streak
    drawLine(
        brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.05f), Color.White.copy(alpha = 0.60f), Color.White.copy(alpha = 0.1f))),
        start = Offset(bodyLeft + (bodyRight - bodyLeft) * 0.23f, bodyTopY),
        end = Offset(bodyLeft + (bodyRight - bodyLeft) * 0.23f, bodyBottomY * 0.93f),
        strokeWidth = if (isCompact) 1.6.dp.toPx() else 3.4.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawPath(bottlePath, color = outlineColor, style = Stroke(width = outlineStroke))

    // Fluted 3D cap
    val capLeft = neckLeft - w * 0.035f
    val capRight = neckRight + w * 0.035f
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(bottleColor.shadowColor, bottleColor.capColor, bottleColor.shadowColor), startX = capLeft, endX = capRight),
        topLeft = Offset(capLeft, h * 0.035f),
        size = Size(capRight - capLeft, h * 0.10f),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
    )
    drawOval(
        color = Color.White.copy(alpha = 0.75f),
        topLeft = Offset(capLeft, h * 0.025f),
        size = Size(capRight - capLeft, h * 0.03f)
    )
}

private fun DrawScope.drawBobaCup(
    bottleColor: BottleColor,
    levelVariant: Int,
    fizzPhase: Float,
    outlineColor: Color,
    outlineStroke: Float,
    isCompact: Boolean
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val topLeft = w * 0.15f
    val topRight = w * 0.85f
    val botLeft = w * 0.24f
    val botRight = w * 0.76f
    val lidY = h * 0.27f
    val botY = h * 0.90f

    // 3D Wide Boba Straw tilted slightly
    drawLine(
        brush = Brush.horizontalGradient(listOf(bottleColor.shadowColor, Color.White, bottleColor.capColor)),
        start = Offset(cx + w * 0.14f, h * 0.04f),
        end = Offset(cx + w * 0.03f, lidY + h * 0.04f),
        strokeWidth = if (isCompact) 3.dp.toPx() else 6.5.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Tapered 3D Cup Body
    val cupPath = Path().apply {
        moveTo(topLeft, lidY)
        lineTo(topRight, lidY)
        lineTo(botRight, botY)
        cubicTo(botRight, h * 0.95f, botLeft, h * 0.95f, botLeft, botY)
        close()
    }
    drawPath(cupPath, brush = drawCylinderBrush(bottleColor, topLeft, topRight))

    // Chewy Tapioca Boba Pearls at bottom
    if (!isCompact) {
        val pearlOffsets = listOf(0.35f, 0.48f, 0.62f, 0.42f, 0.56f)
        pearlOffsets.forEachIndexed { idx, xNorm ->
            val py = botY - h * (0.04f + (idx % 2) * 0.045f)
            val px = w * xNorm
            drawCircle(color = Color(0xFF1A1423), radius = w * 0.055f, center = Offset(px, py))
            drawCircle(color = Color.White.copy(alpha = 0.35f), radius = w * 0.018f, center = Offset(px - w * 0.015f, py - w * 0.015f))
        }
    }

    drawFizz(botLeft, botRight, lidY + h * 0.1f, botY - h * 0.12f, fizzPhase, isCompact)

    // Cup sleeve band
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF1B1E36), Color(0xFF343A64), Color(0xFF1B1E36)), startX = topLeft, endX = topRight),
        topLeft = Offset(w * 0.19f, h * 0.46f),
        size = Size(w * 0.62f, h * 0.20f),
        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
    )
    drawLabelBadge(cx, h * 0.56f, w * 0.10f, bottleColor, levelVariant)

    // Specular streak & outline
    drawLine(
        color = Color.White.copy(alpha = 0.50f),
        start = Offset(w * 0.27f, lidY + h * 0.04f),
        end = Offset(w * 0.32f, botY - h * 0.04f),
        strokeWidth = if (isCompact) 1.5.dp.toPx() else 3.2.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawPath(cupPath, color = outlineColor, style = Stroke(width = outlineStroke))

    // Domed 3D Clear/Tinted Lid
    val domePath = Path().apply {
        moveTo(topLeft - w * 0.03f, lidY)
        cubicTo(topLeft, h * 0.12f, topRight, h * 0.12f, topRight + w * 0.03f, lidY)
        close()
    }
    drawPath(
        domePath,
        brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.72f), bottleColor.capColor.copy(alpha = 0.65f)))
    )
    drawPath(domePath, color = Color.White.copy(alpha = 0.75f), style = Stroke(width = 1.2.dp.toPx()))
    // Lid rim
    drawRoundRect(
        color = Color.White.copy(alpha = 0.85f),
        topLeft = Offset(topLeft - w * 0.04f, lidY - h * 0.02f),
        size = Size((topRight - topLeft) + w * 0.08f, h * 0.045f),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
    )
}

private fun DrawScope.drawPotionFlask(
    bottleColor: BottleColor,
    levelVariant: Int,
    fizzPhase: Float,
    outlineColor: Color,
    outlineStroke: Float,
    isCompact: Boolean
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val bulbCenterY = h * 0.64f
    val bulbRx = w * 0.39f
    val bulbRy = h * 0.29f
    val neckLeft = w * 0.36f
    val neckRight = w * 0.64f
    val neckTop = h * 0.20f

    // 3D Spherical Alchemist Bulb
    val bulbLeft = cx - bulbRx
    val bulbTop = bulbCenterY - bulbRy
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                bottleColor.highlightColor,
                bottleColor.primaryColor,
                bottleColor.shadowColor
            ),
            center = Offset(cx - bulbRx * 0.30f, bulbCenterY - bulbRy * 0.28f),
            radius = bulbRx * 1.45f
        ),
        topLeft = Offset(bulbLeft, bulbTop),
        size = Size(bulbRx * 2f, bulbRy * 2f)
    )

    // Neck cylinder
    drawRoundRect(
        brush = drawCylinderBrush(bottleColor, neckLeft, neckRight),
        topLeft = Offset(neckLeft, neckTop),
        size = Size(neckRight - neckLeft, h * 0.22f),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
    )

    // Gold/metallic neck lip ring
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFFB37B12), Color(0xFFFFE57F), Color(0xFF9C6606))),
        topLeft = Offset(neckLeft - w * 0.05f, neckTop - h * 0.01f),
        size = Size((neckRight - neckLeft) + w * 0.10f, h * 0.055f),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
    )

    // Cork stopper
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF8C5A32), Color(0xFFD99B66), Color(0xFF6E4322))),
        topLeft = Offset(neckLeft + w * 0.02f, h * 0.07f),
        size = Size((neckRight - neckLeft) - w * 0.04f, h * 0.13f),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
    )

    drawFizz(bulbLeft + w * 0.08f, bulbLeft + bulbRx * 1.8f, bulbTop + h * 0.05f, bulbTop + bulbRy * 1.8f, fizzPhase, isCompact)

    // Glowing arcane crest on front of bulb
    drawLabelBadge(cx, bulbCenterY + h * 0.02f, w * 0.11f, bottleColor, levelVariant)

    // Curved glass specular crescent on sphere
    drawOval(
        color = Color.White.copy(alpha = 0.55f),
        topLeft = Offset(cx - bulbRx * 0.62f, bulbCenterY - bulbRy * 0.62f),
        size = Size(bulbRx * 0.42f, bulbRy * 0.58f)
    )
    drawOval(
        color = outlineColor,
        topLeft = Offset(bulbLeft, bulbTop),
        size = Size(bulbRx * 2f, bulbRy * 2f),
        style = Stroke(width = outlineStroke)
    )
}

private fun DrawScope.drawSprayCan(
    bottleColor: BottleColor,
    levelVariant: Int,
    outlineColor: Color,
    outlineStroke: Float,
    isCompact: Boolean
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val left = w * 0.19f
    val right = w * 0.81f
    val bodyTop = h * 0.28f
    val bodyBot = h * 0.91f

    // Metal 3D Shoulder Dome
    val dome = Path().apply {
        moveTo(left, bodyTop)
        cubicTo(left, h * 0.15f, right, h * 0.15f, right, bodyTop)
        close()
    }
    drawPath(
        dome,
        brush = Brush.horizontalGradient(listOf(Color(0xFF6B728E), Color(0xFFE2E8F0), Color(0xFF4B5563)), startX = left, endX = right)
    )

    // Spray Nozzle & Cap
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(bottleColor.shadowColor, Color.White, bottleColor.primaryColor)),
        topLeft = Offset(cx - w * 0.11f, h * 0.06f),
        size = Size(w * 0.22f, h * 0.13f),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
    )
    // Nozzle dot
    drawCircle(color = Color(0xFF181825), radius = w * 0.032f, center = Offset(cx + w * 0.04f, h * 0.115f))

    // Cylindrical 3D Can Body
    drawRoundRect(
        brush = drawCylinderBrush(bottleColor, left, right),
        topLeft = Offset(left, bodyTop),
        size = Size(right - left, bodyBot - bodyTop),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
    )

    // Street-art stripe wrapper
    drawRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF161829), Color(0xFF2F3457), Color(0xFF161829)), startX = left, endX = right),
        topLeft = Offset(left, h * 0.44f),
        size = Size(right - left, h * 0.28f)
    )
    drawLabelBadge(cx, h * 0.58f, w * 0.12f, bottleColor, levelVariant)

    // Metallic base rim
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF475569), Color(0xFFE2E8F0), Color(0xFF334155)), startX = left, endX = right),
        topLeft = Offset(left - w * 0.01f, bodyBot - h * 0.04f),
        size = Size((right - left) + w * 0.02f, h * 0.05f),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
    )

    // Specular metallic highlight
    drawLine(
        color = Color.White.copy(alpha = 0.55f),
        start = Offset(left + (right - left) * 0.22f, bodyTop + h * 0.03f),
        end = Offset(left + (right - left) * 0.22f, bodyBot - h * 0.06f),
        strokeWidth = if (isCompact) 1.5.dp.toPx() else 3.2.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawRoundRect(
        color = outlineColor,
        topLeft = Offset(left, bodyTop),
        size = Size(right - left, bodyBot - bodyTop),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        style = Stroke(width = outlineStroke)
    )
}

private fun DrawScope.drawCrystalVial(
    bottleColor: BottleColor,
    levelVariant: Int,
    outlineColor: Color,
    outlineStroke: Float,
    isCompact: Boolean
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f

    // Faceted 3D Hexagonal Prism Gem Body
    val left = w * 0.16f
    val midLeft = w * 0.34f
    val midRight = w * 0.66f
    val right = w * 0.84f
    val shoulderY = h * 0.34f
    val waistBotY = h * 0.80f
    val tipBotY = h * 0.93f

    val fullGem = Path().apply {
        moveTo(midLeft, h * 0.19f)
        lineTo(midRight, h * 0.19f)
        lineTo(right, shoulderY)
        lineTo(right, waistBotY)
        lineTo(cx, tipBotY)
        lineTo(left, waistBotY)
        lineTo(left, shoulderY)
        close()
    }
    drawPath(fullGem, color = bottleColor.primaryColor)

    // Left lit facet
    val leftFacet = Path().apply {
        moveTo(midLeft, h * 0.19f)
        lineTo(cx, h * 0.19f)
        lineTo(midLeft, shoulderY)
        lineTo(midLeft, waistBotY)
        lineTo(left, waistBotY)
        lineTo(left, shoulderY)
        close()
    }
    drawPath(leftFacet, color = bottleColor.highlightColor.copy(alpha = 0.72f))

    // Right shaded facet
    val rightFacet = Path().apply {
        moveTo(midRight, h * 0.19f)
        lineTo(right, shoulderY)
        lineTo(right, waistBotY)
        lineTo(cx, tipBotY)
        lineTo(midRight, waistBotY)
        lineTo(midRight, shoulderY)
        close()
    }
    drawPath(rightFacet, color = bottleColor.shadowColor.copy(alpha = 0.78f))

    // Facet crease lines
    drawLine(Color.White.copy(alpha = 0.45f), Offset(midLeft, shoulderY), Offset(midLeft, waistBotY), strokeWidth = 1.dp.toPx())
    drawLine(Color.White.copy(alpha = 0.25f), Offset(midRight, shoulderY), Offset(midRight, waistBotY), strokeWidth = 1.dp.toPx())

    drawLabelBadge(cx, h * 0.56f, w * 0.11f, bottleColor, levelVariant)
    drawPath(fullGem, color = outlineColor, style = Stroke(width = outlineStroke))

    // Diamond Cap
    val cap = Path().apply {
        moveTo(cx, h * 0.03f)
        lineTo(midRight + w * 0.02f, h * 0.12f)
        lineTo(midRight, h * 0.19f)
        lineTo(midLeft, h * 0.19f)
        lineTo(midLeft - w * 0.02f, h * 0.12f)
        close()
    }
    drawPath(cap, brush = Brush.verticalGradient(listOf(Color.White, bottleColor.capColor)))
    drawPath(cap, color = Color.White.copy(alpha = 0.8f), style = Stroke(width = 1.dp.toPx()))
}

private fun DrawScope.drawEnergyCell(
    bottleColor: BottleColor,
    levelVariant: Int,
    fizzPhase: Float,
    outlineColor: Color,
    outlineStroke: Float,
    isCompact: Boolean
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val left = w * 0.20f
    val right = w * 0.80f
    val topCapBot = h * 0.19f
    val botCapTop = h * 0.80f

    // Glowing plasma tube core
    drawRoundRect(
        brush = drawCylinderBrush(bottleColor, left, right),
        topLeft = Offset(left + w * 0.04f, topCapBot),
        size = Size((right - left) - w * 0.08f, botCapTop - topCapBot),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
    )

    // Animated pulsing energy rings
    if (!isCompact) {
        val ringY = topCapBot + (botCapTop - topCapBot) * fizzPhase
        drawLine(
            color = Color.White.copy(alpha = 0.72f),
            start = Offset(left + w * 0.05f, ringY),
            end = Offset(right - w * 0.05f, ringY),
            strokeWidth = 2.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // Metallic armored rib bands
    listOf(h * 0.36f, h * 0.62f).forEach { y ->
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFF282E4A), Color(0xFF818CF8), Color(0xFF1E2238)), startX = left, endX = right),
            topLeft = Offset(left, y),
            size = Size(right - left, h * 0.05f),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        )
    }

    drawLabelBadge(cx, h * 0.51f, w * 0.10f, bottleColor, levelVariant)

    // Top & Bottom Metallic End Caps
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF334155), Color(0xFFCBD5E1), Color(0xFF1E293B)), startX = left, endX = right),
        topLeft = Offset(left - w * 0.02f, h * 0.07f),
        size = Size((right - left) + w * 0.04f, h * 0.13f),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
    )
    drawRoundRect(
        color = bottleColor.capColor,
        topLeft = Offset(cx - w * 0.12f, h * 0.03f),
        size = Size(w * 0.24f, h * 0.05f),
        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
    )
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF334155), Color(0xFFCBD5E1), Color(0xFF1E293B)), startX = left, endX = right),
        topLeft = Offset(left - w * 0.02f, botCapTop),
        size = Size((right - left) + w * 0.04f, h * 0.12f),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
    )
    drawRoundRect(
        color = outlineColor,
        topLeft = Offset(left + w * 0.04f, topCapBot),
        size = Size((right - left) - w * 0.08f, botCapTop - topCapBot),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        style = Stroke(width = outlineStroke)
    )
}

private fun DrawScope.drawCandyJar(
    bottleColor: BottleColor,
    levelVariant: Int,
    fizzPhase: Float,
    outlineColor: Color,
    outlineStroke: Float,
    isCompact: Boolean
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val left = w * 0.14f
    val right = w * 0.86f
    val jarTop = h * 0.23f
    val jarBot = h * 0.91f

    // Chubby 3D Mason Jar
    drawRoundRect(
        brush = drawCylinderBrush(bottleColor, left, right),
        topLeft = Offset(left, jarTop),
        size = Size(right - left, jarBot - jarTop),
        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
    )

    drawFizz(left, right, jarTop + h * 0.06f, jarBot - h * 0.06f, fizzPhase, isCompact)

    // Ribbon Label
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF222544), Color(0xFF474E87), Color(0xFF222544)), startX = left, endX = right),
        topLeft = Offset(left + w * 0.02f, h * 0.45f),
        size = Size((right - left) - w * 0.04f, h * 0.24f),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
    )
    drawLabelBadge(cx, h * 0.57f, w * 0.12f, bottleColor, levelVariant)

    // Specular glare
    drawLine(
        color = Color.White.copy(alpha = 0.55f),
        start = Offset(left + (right - left) * 0.20f, jarTop + h * 0.06f),
        end = Offset(left + (right - left) * 0.20f, jarBot - h * 0.08f),
        strokeWidth = if (isCompact) 1.6.dp.toPx() else 3.6.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawRoundRect(
        color = outlineColor,
        topLeft = Offset(left, jarTop),
        size = Size(right - left, jarBot - jarTop),
        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
        style = Stroke(width = outlineStroke)
    )

    // Ribbed Screw Lid
    val lidLeft = w * 0.21f
    val lidRight = w * 0.79f
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(bottleColor.shadowColor, Color.White, bottleColor.capColor, bottleColor.shadowColor), startX = lidLeft, endX = lidRight),
        topLeft = Offset(lidLeft, h * 0.09f),
        size = Size(lidRight - lidLeft, h * 0.14f),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
    )
}

private fun DrawScope.drawRocketFlask(
    bottleColor: BottleColor,
    levelVariant: Int,
    fizzPhase: Float,
    outlineColor: Color,
    outlineStroke: Float,
    isCompact: Boolean
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f

    // Side Rocket Fins
    val leftFin = Path().apply {
        moveTo(w * 0.25f, h * 0.62f)
        lineTo(w * 0.07f, h * 0.88f)
        lineTo(w * 0.27f, h * 0.84f)
        close()
    }
    val rightFin = Path().apply {
        moveTo(w * 0.75f, h * 0.62f)
        lineTo(w * 0.93f, h * 0.88f)
        lineTo(w * 0.73f, h * 0.84f)
        close()
    }
    drawPath(leftFin, color = bottleColor.capColor)
    drawPath(rightFin, color = bottleColor.shadowColor)

    // Aerodynamic Rocket Body
    val bodyLeft = w * 0.23f
    val bodyRight = w * 0.77f
    val rocketBody = Path().apply {
        moveTo(cx, h * 0.05f)
        cubicTo(bodyRight, h * 0.24f, bodyRight, h * 0.56f, w * 0.73f, h * 0.86f)
        lineTo(w * 0.27f, h * 0.86f)
        cubicTo(bodyLeft, h * 0.56f, bodyLeft, h * 0.24f, cx, h * 0.05f)
        close()
    }
    drawPath(rocketBody, brush = drawCylinderBrush(bottleColor, bodyLeft, bodyRight))
    drawFizz(bodyLeft + w * 0.05f, bodyRight - w * 0.05f, h * 0.26f, h * 0.82f, fizzPhase, isCompact)

    // Porthole window emblem
    drawCircle(color = Color(0xFF191C36), radius = w * 0.16f, center = Offset(cx, h * 0.50f))
    drawLabelBadge(cx, h * 0.50f, w * 0.10f, bottleColor, levelVariant)

    // Thruster nozzle base
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF475569), Color(0xFFE2E8F0), Color(0xFF334155))),
        topLeft = Offset(w * 0.32f, h * 0.85f),
        size = Size(w * 0.36f, h * 0.08f),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
    )
    drawPath(rocketBody, color = outlineColor, style = Stroke(width = outlineStroke))
}
