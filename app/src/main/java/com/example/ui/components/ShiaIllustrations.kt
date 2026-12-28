package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import com.example.data.model.PrayerAnimType
import com.example.data.model.WuduAnimType
import com.example.ui.theme.GoldBright
import com.example.ui.theme.WuduSkyBlue
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated step-by-step Shia Ja'fari Wudu demonstration canvas.
 * Shows clear water flow directions (top-to-bottom washing, wiping without fresh water).
 */
@Composable
fun WuduStepAnimation(
    type: WuduAnimType,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "wudu_anim")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "wudu_t"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "wudu_pulse"
    )

    val bgTop = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
    val bgBottom = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)
    val water = WuduSkyBlue
    val emerald = MaterialTheme.colorScheme.primary
    val skin = Color(0xFFEBC3A2)
    val robe = emerald

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(310.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            scale(scale = 1.40f, pivot = Offset(cx, cy)) {
            // Ambient sparkling water rings in bottom background
            drawCircle(
                color = water.copy(alpha = 0.14f),
                radius = 70f * pulse,
                center = Offset(cx, cy + 28f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.25f),
                radius = 48f * pulse,
                center = Offset(cx, cy + 28f),
                style = Stroke(width = 3f)
            )

            when (type) {
                WuduAnimType.INTENTION -> {
                    // Glowing heart inside calm chest + sparkles rising
                    drawCircle(color = GoldBright.copy(alpha = 0.22f * pulse), radius = 64f, center = Offset(cx, cy))
                    val heart = Path().apply {
                        moveTo(cx, cy + 32f)
                        cubicTo(cx - 58f, cy - 8f, cx - 42f, cy - 52f, cx, cy - 22f)
                        cubicTo(cx + 42f, cy - 52f, cx + 58f, cy - 8f, cx, cy + 32f)
                        close()
                    }
                    drawPath(heart, color = Color(0xFFE05D56).copy(alpha = 0.9f))
                    drawPath(heart, color = GoldBright, style = Stroke(width = 3.5f))
                    // Rising light motes
                    for (i in 0..5) {
                        val angle = i * (PI / 3.0) + t * 2 * PI
                        val rx = cx + (cos(angle) * 62f).toFloat()
                        val ry = cy + (sin(angle) * 44f).toFloat() - 8f
                        drawCircle(color = GoldBright.copy(alpha = 0.8f), radius = 5f, center = Offset(rx, ry))
                    }
                }

                WuduAnimType.WASH_FACE -> {
                    // Cute friendly head + top-to-bottom flowing water streaks & downward arrow
                    drawCircle(color = skin, radius = 48f, center = Offset(cx, cy - 10f))
                    // Gentle cap/hair top
                    drawArc(
                        color = Color(0xFF4B372B),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(cx - 48f, cy - 58f),
                        size = Size(96f, 52f)
                    )
                    // Smile & eyes
                    drawCircle(Color(0xFF2D241E), 4.5f, Offset(cx - 16f, cy - 10f))
                    drawCircle(Color(0xFF2D241E), 4.5f, Offset(cx + 16f, cy - 10f))
                    drawArc(
                        color = Color(0xFF9C4C42),
                        startAngle = 15f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(cx - 14f, cy - 4f),
                        size = Size(28f, 18f),
                        style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                    )
                    // Animated water drops flowing strictly TOP -> BOTTOM
                    for (i in -2..2) {
                        val dropY = cy - 68f + ((t + (i + 2) * 0.18f) % 1f) * 128f
                        val dropX = cx + i * 19f
                        drawWaterDrop(Offset(dropX, dropY), 7.5f, water)
                    }
                    // Clear directional downward arrows on both sides
                    drawArrow(Offset(cx - 76f, cy - 44f), Offset(cx - 76f, cy + 32f), water)
                    drawArrow(Offset(cx + 76f, cy - 44f), Offset(cx + 76f, cy + 32f), water)
                }

                WuduAnimType.WASH_RIGHT_ARM, WuduAnimType.WASH_LEFT_ARM -> {
                    val isRight = type == WuduAnimType.WASH_RIGHT_ARM
                    val dir = if (isRight) 1f else -1f
                    // Sleeve / shoulder -> elbow -> forearm -> hand
                    val elbow = Offset(cx - dir * 70f, cy - 34f)
                    val wrist = Offset(cx + dir * 72f, cy + 28f)
                    drawLine(
                        color = robe,
                        start = Offset(elbow.x - dir * 28f, elbow.y - 12f),
                        end = elbow,
                        strokeWidth = 34f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = skin,
                        start = elbow,
                        end = wrist,
                        strokeWidth = 28f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(color = skin, radius = 19f, center = wrist)
                    // Elbow highlight marker
                    drawCircle(
                        color = GoldBright.copy(alpha = 0.85f),
                        radius = 16f * pulse,
                        center = elbow,
                        style = Stroke(width = 3.5f)
                    )
                    // Water stream pouring onto elbow and gliding DOWN to fingertips
                    for (i in 0..4) {
                        val p = (t + i * 0.2f) % 1f
                        val wx = elbow.x + (wrist.x - elbow.x) * p
                        val wy = elbow.y + (wrist.y - elbow.y) * p - 18f
                        drawWaterDrop(Offset(wx, wy), 7.5f, water)
                    }
                    // Pouring stream from above
                    drawLine(
                        color = water.copy(alpha = 0.7f),
                        start = Offset(elbow.x, elbow.y - 62f),
                        end = Offset(elbow.x, elbow.y - 12f),
                        strokeWidth = 7f,
                        cap = StrokeCap.Round
                    )
                    drawArrow(
                        Offset(elbow.x, elbow.y + 30f),
                        Offset(wrist.x, wrist.y + 30f),
                        water
                    )
                }

                WuduAnimType.WIPE_HEAD -> {
                    // Dry head profile + glowing hand arc wiping FRONT of head downward
                    drawCircle(color = skin, radius = 44f, center = Offset(cx, cy + 8f))
                    drawArc(
                        color = Color(0xFF4B372B),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(cx - 44f, cy - 36f),
                        size = Size(88f, 48f)
                    )
                    // Moist wiping hand moving smoothly forward/down
                    val handX = cx - 8f + sin(t * 2f * PI).toFloat() * 14f
                    val handY = cy - 42f + t * 24f
                    drawRoundRect(
                        color = skin,
                        topLeft = Offset(handX - 24f, handY - 12f),
                        size = Size(48f, 20f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawRoundRect(
                        color = water,
                        topLeft = Offset(handX - 24f, handY - 12f),
                        size = Size(48f, 20f),
                        cornerRadius = CornerRadius(10f, 10f),
                        style = Stroke(width = 3f)
                    )
                    // Gentle moisture shimmer arc (no pouring water!)
                    drawArc(
                        color = water.copy(alpha = 0.85f),
                        startAngle = 210f,
                        sweepAngle = 120f,
                        useCenter = false,
                        topLeft = Offset(cx - 50f, cy - 52f),
                        size = Size(100f, 52f),
                        style = Stroke(width = 5f, cap = StrokeCap.Round)
                    )
                    drawArrow(Offset(cx, cy - 68f), Offset(cx + 38f, cy - 34f), water)
                }

                WuduAnimType.WIPE_RIGHT_FOOT, WuduAnimType.WIPE_LEFT_FOOT -> {
                    val isRight = type == WuduAnimType.WIPE_RIGHT_FOOT
                    val dir = if (isRight) 1f else -1f
                    // Foot silhouette from toes to ankle
                    val ankle = Offset(cx - dir * 56f, cy - 22f)
                    val toes = Offset(cx + dir * 70f, cy + 36f)
                    drawLine(
                        color = skin,
                        start = Offset(ankle.x, ankle.y - 38f),
                        end = ankle,
                        strokeWidth = 30f,
                        cap = StrokeCap.Round
                    )
                    val footPath = Path().apply {
                        moveTo(ankle.x - dir * 16f, ankle.y + 4f)
                        quadraticTo(cx, cy - 6f, toes.x, toes.y)
                        lineTo(toes.x - dir * 14f, toes.y + 18f)
                        lineTo(ankle.x - dir * 20f, ankle.y + 38f)
                        close()
                    }
                    drawPath(footPath, color = skin)
                    drawPath(footPath, color = Color(0xFFB58C6F), style = Stroke(width = 2.5f))

                    // Moist hand gliding from TOES -> ANKLE
                    val hx = toes.x + (ankle.x - toes.x) * t
                    val hy = toes.y + (ankle.y - toes.y) * t - 18f
                    drawCircle(color = water.copy(alpha = 0.35f), radius = 22f, center = Offset(hx, hy))
                    drawCircle(color = water, radius = 12f, center = Offset(hx, hy))
                    drawArrow(
                        Offset(toes.x, toes.y - 30f),
                        Offset(ankle.x + dir * 12f, ankle.y - 30f),
                        water
                    )
                }
            }
            }
        }
    }
}

/**
 * Animated step-by-step Shia Ja'fari Prayer demonstration canvas.
 * Highlights Sadl (hands relaxed at sides), clay Turbah, 7 Sujood points, Qunoot, and 3 Takbirs.
 */
@Composable
fun PrayerStepAnimation(
    type: PrayerAnimType,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "prayer_anim")
    val sway by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "prayer_sway"
    )
    val glow by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "prayer_glow"
    )

    val emerald = MaterialTheme.colorScheme.primary
    val gold = GoldBright
    val rugColor = Color(0xFF0E6852)
    val turbahColor = Color(0xFFB99A72)
    val figureColor = emerald
    val skin = Color(0xFFEBC3A2)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(310.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val floorY = h * 0.80f

            scale(scale = 1.32f, pivot = Offset(cx, h * 0.55f)) {
            // Glowing subtle mihrab arch behind the praying figure
            val archPath = Path().apply {
                moveTo(cx - 88f, floorY)
                lineTo(cx - 88f, h * 0.34f)
                quadraticTo(cx - 88f, h * 0.12f, cx, h * 0.08f)
                quadraticTo(cx + 88f, h * 0.12f, cx + 88f, h * 0.34f)
                lineTo(cx + 88f, floorY)
                close()
            }
            drawPath(archPath, color = gold.copy(alpha = 0.10f * glow))
            drawPath(archPath, color = gold.copy(alpha = 0.48f), style = Stroke(width = 2.6f))

            // Prayer Rug (Sajjadah)
            drawRoundRect(
                color = rugColor,
                topLeft = Offset(cx - 108f, floorY - 5f),
                size = Size(216f, 16f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = gold.copy(alpha = 0.7f),
                topLeft = Offset(cx - 100f, floorY - 2f),
                size = Size(200f, 10f),
                cornerRadius = CornerRadius(4f, 4f),
                style = Stroke(width = 1.6f)
            )

            // Clay Turbah (Karbala prayer stone) placed clearly on front side of rug
            val turbahCenter = Offset(cx + 58f, floorY - 10f)
            drawRoundRect(
                color = turbahColor,
                topLeft = Offset(turbahCenter.x - 16f, turbahCenter.y - 5f),
                size = Size(32f, 11f),
                cornerRadius = CornerRadius(5f, 5f)
            )

            when (type) {
                PrayerAnimType.QIBLA_TURBAH -> {
                    // Prominent glowing Turbah & animated Qibla compass arrow
                    drawCircle(color = gold.copy(alpha = 0.25f * glow), radius = 38f, center = Offset(cx, h * 0.44f))
                    drawCircle(color = gold, radius = 28f, center = Offset(cx, h * 0.44f), style = Stroke(width = 3f))
                    // Kaaba icon centered
                    drawRect(
                        color = Color(0xFF1F2121),
                        topLeft = Offset(cx - 14f, h * 0.44f - 14f),
                        size = Size(28f, 28f)
                    )
                    drawLine(
                        color = gold,
                        start = Offset(cx - 14f, h * 0.44f - 6f),
                        end = Offset(cx + 14f, h * 0.44f - 6f),
                        strokeWidth = 3.5f
                    )
                    // Highlight ring around Turbah
                    drawCircle(
                        color = gold.copy(alpha = 0.9f),
                        radius = 22f * glow,
                        center = turbahCenter,
                        style = Stroke(width = 2.8f)
                    )
                }

                PrayerAnimType.TAKBIR_IHRAM -> {
                    drawStandingFigure(
                        cx = cx,
                        floorY = floorY,
                        bodyColor = figureColor,
                        skin = skin,
                        handsMode = "ears",
                        anim = sway
                    )
                    // Radiating sound wave rings around hands/ears
                    drawCircle(color = gold.copy(alpha = 0.45f * (1f - sway * 0.4f)), radius = 22f + sway * 16f, center = Offset(cx - 28f, floorY - 102f), style = Stroke(2.5f))
                    drawCircle(color = gold.copy(alpha = 0.45f * (1f - sway * 0.4f)), radius = 22f + sway * 16f, center = Offset(cx + 28f, floorY - 102f), style = Stroke(2.5f))
                }

                PrayerAnimType.QIYAM_SADL, PrayerAnimType.QIYAM_AFTER_RUKU -> {
                    // Authentic Shia posture: standing upright with arms RELAXED at sides (Sadl!)
                    drawStandingFigure(
                        cx = cx,
                        floorY = floorY,
                        bodyColor = figureColor,
                        skin = skin,
                        handsMode = "sadl",
                        anim = sway
                    )
                    // Highlight subtle golden line indicating gaze towards Turbah
                    if (type == PrayerAnimType.QIYAM_SADL) {
                        drawLine(
                            color = gold.copy(alpha = 0.55f),
                            start = Offset(cx + 10f, floorY - 106f),
                            end = turbahCenter,
                            strokeWidth = 2f
                        )
                    } else {
                        drawCircle(color = gold.copy(alpha = 0.25f * glow), radius = 32f, center = Offset(cx, floorY - 106f))
                    }
                }

                PrayerAnimType.RUKU -> {
                    // Smooth bowing posture: back horizontal, hands resting firmly on knees
                    val hip = Offset(cx - 32f, floorY - 56f)
                    val shoulder = Offset(cx + 28f, floorY - 56f - sway * 3f)
                    val head = Offset(shoulder.x + 20f, shoulder.y + 4f)
                    val knee = Offset(cx - 24f, floorY - 28f)
                    val foot = Offset(cx - 28f, floorY - 4f)

                    // Legs
                    drawLine(figureColor, foot, knee, strokeWidth = 18f, cap = StrokeCap.Round)
                    drawLine(figureColor, knee, hip, strokeWidth = 20f, cap = StrokeCap.Round)
                    // Straight back
                    drawLine(figureColor, hip, shoulder, strokeWidth = 24f, cap = StrokeCap.Round)
                    // Arms reaching down to knees
                    drawLine(figureColor, shoulder, knee, strokeWidth = 11f, cap = StrokeCap.Round)
                    drawCircle(skin, radius = 15f, center = head)
                    // Golden halo around straight back
                    drawLine(gold.copy(alpha = 0.7f), Offset(hip.x, hip.y - 18f), Offset(shoulder.x, shoulder.y - 18f), strokeWidth = 3f, cap = StrokeCap.Round)
                }

                PrayerAnimType.SUJOOD_TURBAH -> {
                    // Prostrating figure with forehead touching the clay Turbah + 7 glowing markers
                    val forehead = Offset(turbahCenter.x - 2f, turbahCenter.y - 8f)
                    val palm = Offset(cx + 34f, floorY - 8f)
                    val knee = Offset(cx - 18f, floorY - 10f)
                    val hip = Offset(cx - 28f, floorY - 46f)
                    val shoulder = Offset(cx + 28f, floorY - 22f)
                    val toes = Offset(cx - 58f, floorY - 8f)

                    drawLine(figureColor, toes, knee, strokeWidth = 15f, cap = StrokeCap.Round)
                    drawLine(figureColor, knee, hip, strokeWidth = 18f, cap = StrokeCap.Round)
                    drawLine(figureColor, hip, shoulder, strokeWidth = 22f, cap = StrokeCap.Round)
                    drawLine(figureColor, shoulder, palm, strokeWidth = 11f, cap = StrokeCap.Round)
                    drawCircle(skin, radius = 14f, center = Offset(forehead.x - 4f, forehead.y - 6f))

                    // Glowing 7 contact points (represented visually along floor: forehead/Turbah, palms, knees, big toes)
                    listOf(forehead, palm, knee, toes).forEach { pt ->
                        drawCircle(color = gold.copy(alpha = 0.85f), radius = 7.5f * glow, center = pt, style = Stroke(2.5f))
                    }
                }

                PrayerAnimType.SITTING_BETWEEN, PrayerAnimType.TASHAHHUD -> {
                    drawSittingFigure(cx = cx, floorY = floorY, bodyColor = figureColor, skin = skin, anim = sway)
                    drawCircle(color = gold.copy(alpha = 0.25f * glow), radius = 34f, center = Offset(cx, floorY - 72f))
                }

                PrayerAnimType.QUNOOT -> {
                    drawStandingFigure(
                        cx = cx,
                        floorY = floorY,
                        bodyColor = figureColor,
                        skin = skin,
                        handsMode = "qunoot",
                        anim = sway
                    )
                    // Ascending glowing light sparkles from raised palms
                    for (i in 0..4) {
                        val yOff = ((sway + i * 0.22f) % 1f) * 44f
                        drawCircle(
                            color = gold.copy(alpha = (1f - yOff / 48f).coerceIn(0f, 1f)),
                            radius = 4.5f,
                            center = Offset(cx + (i - 2) * 14f, floorY - 96f - yOff)
                        )
                    }
                }

                PrayerAnimType.TASLEEM_TAKBIRS -> {
                    drawSittingFigure(cx = cx, floorY = floorY, bodyColor = figureColor, skin = skin, raiseHands = true, anim = sway)
                    // 3 rising golden Takbir stars representing the 3 closing Takbirs
                    for (i in 0..2) {
                        val sx = cx - 42f + i * 42f
                        val sy = floorY - 122f - sin((sway + i * 0.3f) * PI).toFloat() * 14f
                        drawStarDot(Offset(sx, sy), 9f, gold)
                    }
                }
            }
            }
        }
    }
}

private fun DrawScope.drawStandingFigure(
    cx: Float,
    floorY: Float,
    bodyColor: Color,
    skin: Color,
    handsMode: String,
    anim: Float
) {
    // Feet
    drawLine(bodyColor, Offset(cx - 10f, floorY - 4f), Offset(cx - 10f, floorY - 38f), strokeWidth = 14f, cap = StrokeCap.Round)
    drawLine(bodyColor, Offset(cx + 10f, floorY - 4f), Offset(cx + 10f, floorY - 38f), strokeWidth = 14f, cap = StrokeCap.Round)
    // Torso (prayer garment/thobe)
    drawRoundRect(
        color = bodyColor,
        topLeft = Offset(cx - 22f, floorY - 92f),
        size = Size(44f, 60f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    // Head
    drawCircle(color = skin, radius = 16f, center = Offset(cx, floorY - 109f))
    // Arms depending on Shia Prayer posture
    when (handsMode) {
        "sadl" -> {
            // Relaxed arms STRAIGHT down at the sides!
            drawLine(bodyColor, Offset(cx - 22f, floorY - 82f), Offset(cx - 26f, floorY - 40f), strokeWidth = 10f, cap = StrokeCap.Round)
            drawLine(bodyColor, Offset(cx + 22f, floorY - 82f), Offset(cx + 26f, floorY - 40f), strokeWidth = 10f, cap = StrokeCap.Round)
            drawCircle(skin, 5.5f, Offset(cx - 26f, floorY - 36f))
            drawCircle(skin, 5.5f, Offset(cx + 26f, floorY - 36f))
        }
        "ears" -> {
            val lift = anim * 8f
            drawLine(bodyColor, Offset(cx - 20f, floorY - 82f), Offset(cx - 32f, floorY - 104f - lift), strokeWidth = 10f, cap = StrokeCap.Round)
            drawLine(bodyColor, Offset(cx + 20f, floorY - 82f), Offset(cx + 32f, floorY - 104f - lift), strokeWidth = 10f, cap = StrokeCap.Round)
            drawCircle(skin, 6f, Offset(cx - 32f, floorY - 106f - lift))
            drawCircle(skin, 6f, Offset(cx + 32f, floorY - 106f - lift))
        }
        "qunoot" -> {
            val lift = anim * 6f
            drawLine(bodyColor, Offset(cx - 20f, floorY - 82f), Offset(cx - 18f, floorY - 94f - lift), strokeWidth = 10f, cap = StrokeCap.Round)
            drawLine(bodyColor, Offset(cx + 20f, floorY - 82f), Offset(cx + 18f, floorY - 94f - lift), strokeWidth = 10f, cap = StrokeCap.Round)
            drawRoundRect(skin, Offset(cx - 20f, floorY - 98f - lift), Size(40f, 10f), CornerRadius(5f, 5f))
        }
    }
}

private fun DrawScope.drawSittingFigure(
    cx: Float,
    floorY: Float,
    bodyColor: Color,
    skin: Color,
    raiseHands: Boolean = false,
    anim: Float = 0f
) {
    // Folded legs resting calmly
    drawRoundRect(bodyColor, Offset(cx - 30f, floorY - 22f), Size(60f, 18f), CornerRadius(9f, 9f))
    // Torso
    drawRoundRect(bodyColor, Offset(cx - 22f, floorY - 70f), Size(44f, 52f), CornerRadius(14f, 14f))
    // Head
    drawCircle(skin, radius = 16f, center = Offset(cx, floorY - 87f))
    if (raiseHands) {
        val lift = anim * 10f
        drawLine(bodyColor, Offset(cx - 20f, floorY - 60f), Offset(cx - 34f, floorY - 80f - lift), strokeWidth = 10f, cap = StrokeCap.Round)
        drawLine(bodyColor, Offset(cx + 20f, floorY - 60f), Offset(cx + 34f, floorY - 80f - lift), strokeWidth = 10f, cap = StrokeCap.Round)
        drawCircle(skin, 6f, Offset(cx - 34f, floorY - 82f - lift))
        drawCircle(skin, 6f, Offset(cx + 34f, floorY - 82f - lift))
    } else {
        drawLine(bodyColor, Offset(cx - 20f, floorY - 60f), Offset(cx - 18f, floorY - 26f), strokeWidth = 10f, cap = StrokeCap.Round)
        drawLine(bodyColor, Offset(cx + 20f, floorY - 60f), Offset(cx + 18f, floorY - 26f), strokeWidth = 10f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawWaterDrop(center: Offset, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - r * 1.4f)
        quadraticTo(center.x + r * 1.2f, center.y + r * 0.3f, center.x, center.y + r)
        quadraticTo(center.x - r * 1.2f, center.y + r * 0.3f, center.x, center.y - r * 1.4f)
        close()
    }
    drawPath(path, color = color.copy(alpha = 0.85f))
}

private fun DrawScope.drawArrow(start: Offset, end: Offset, color: Color) {
    drawLine(color = color, start = start, end = end, strokeWidth = 5f, cap = StrokeCap.Round)
    val dx = end.x - start.x
    val dy = end.y - start.y
    val angle = kotlin.math.atan2(dy.toDouble(), dx.toDouble())
    val head = 13f
    val p1 = Offset(
        end.x - (head * cos(angle - 0.55)).toFloat(),
        end.y - (head * sin(angle - 0.55)).toFloat()
    )
    val p2 = Offset(
        end.x - (head * cos(angle + 0.55)).toFloat(),
        end.y - (head * sin(angle + 0.55)).toFloat()
    )
    drawLine(color, end, p1, strokeWidth = 5f, cap = StrokeCap.Round)
    drawLine(color, end, p2, strokeWidth = 5f, cap = StrokeCap.Round)
}

private fun DrawScope.drawStarDot(center: Offset, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(center.x, center.y - r)
        lineTo(center.x + r * 0.4f, center.y - r * 0.4f)
        lineTo(center.x + r, center.y)
        lineTo(center.x + r * 0.4f, center.y + r * 0.4f)
        lineTo(center.x, center.y + r)
        lineTo(center.x - r * 0.4f, center.y + r * 0.4f)
        lineTo(center.x - r, center.y)
        lineTo(center.x - r * 0.4f, center.y - r * 0.4f)
        close()
    }
    drawPath(p, color = color)
}
