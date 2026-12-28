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
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.AdhkarAnimKind
import com.example.data.model.GhuslAnimType
import com.example.data.model.InvalidatorAnimType
import com.example.data.model.PillarAnimType
import com.example.data.model.TayammumAnimType
import com.example.ui.theme.GoldBright
import com.example.ui.theme.KidsCoral
import com.example.ui.theme.PrayerWarmAmber
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WuduSkyBlue
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Ambient hero animation banner for the 3 Adhkar categories.
 */
@Composable
fun AdhkarAmbientAnimation(
    kind: AdhkarAnimKind,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "adhkar_ambient")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "adhkar_t"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "adhkar_pulse"
    )

    val bg = when (kind) {
        AdhkarAnimKind.MORNING_EVENING -> Brush.verticalGradient(
            listOf(Color(0xFF184A52), Color(0xFF3E6359), Color(0xFFC48E3F).copy(alpha = 0.65f))
        )
        AdhkarAnimKind.ENTER_EXIT -> Brush.verticalGradient(
            listOf(Color(0xFF0A3D31), Color(0xFF125A49), Color(0xFF1C755F))
        )
        AdhkarAnimKind.WAKE_SLEEP -> Brush.verticalGradient(
            listOf(Color(0xFF091A2E), Color(0xFF142D4B), Color(0xFF214062))
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(195.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(bg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            scale(scale = 1.24f, pivot = Offset(cx, cy)) {
            when (kind) {
                AdhkarAnimKind.MORNING_EVENING -> {
                    // Golden rising sun on right + glowing crescent moon on left
                    val sunX = w * 0.72f
                    val sunY = h * 0.56f - sin(t * 2f * PI.toFloat()) * 10f
                    drawCircle(GoldBright.copy(alpha = 0.16f * pulse), 48f * pulse, Offset(sunX, sunY))
                    rotate(degrees = t * 360f, pivot = Offset(sunX, sunY)) {
                        for (i in 0 until 8) {
                            val a = i * (PI / 4.0)
                            val x1 = sunX + (cos(a) * 28f).toFloat()
                            val y1 = sunY + (sin(a) * 28f).toFloat()
                            val x2 = sunX + (cos(a) * 40f).toFloat()
                            val y2 = sunY + (sin(a) * 40f).toFloat()
                            drawLine(GoldBright.copy(alpha = 0.8f), Offset(x1, y1), Offset(x2, y2), 3.5f, StrokeCap.Round)
                        }
                    }
                    drawCircle(GoldBright, 22f, Offset(sunX, sunY))

                    // Crescent on left
                    val moonX = w * 0.25f
                    val moonY = h * 0.44f + cos(t * 2f * PI.toFloat()) * 8f
                    drawCircle(Color(0xFFFFF7DC).copy(alpha = 0.18f * pulse), 36f * pulse, Offset(moonX, moonY))
                    drawCrescentMoon(Offset(moonX, moonY), 22f, Color(0xFFFFF4C7), Color(0xFF1F4F52))

                    // Gentle twinkling stars between
                    for (i in 0..4) {
                        val sx = w * (0.38f + i * 0.055f)
                        val sy = h * (0.25f + (i % 2) * 0.22f)
                        val alpha = 0.35f + 0.65f * ((sin((t * 2 + i * 0.3f) * PI.toFloat()) + 1f) / 2f)
                        drawCircle(Color.White.copy(alpha = alpha), 3.5f, Offset(sx, sy))
                    }
                }

                AdhkarAnimKind.ENTER_EXIT -> {
                    // Luminous Islamic arched doorway + animated light rays + stepping motes
                    val archW = 76f
                    val archH = 98f
                    val archPath = Path().apply {
                        moveTo(cx - archW / 2f, h - 10f)
                        lineTo(cx - archW / 2f, cy + 4f)
                        quadraticTo(cx - archW / 2f, cy - archH * 0.42f, cx, cy - archH * 0.56f)
                        quadraticTo(cx + archW / 2f, cy - archH * 0.42f, cx + archW / 2f, cy + 4f)
                        lineTo(cx + archW / 2f, h - 10f)
                        close()
                    }
                    drawPath(
                        archPath,
                        brush = Brush.verticalGradient(
                            listOf(GoldBright.copy(alpha = 0.55f * pulse), GoldBright.copy(alpha = 0.10f))
                        )
                    )
                    drawPath(archPath, color = GoldBright, style = Stroke(width = 3.5f))

                    // Glowing light particles stepping gently in & out
                    for (i in -2..2) {
                        val phase = (t + i * 0.18f + 1f) % 1f
                        val py = h - 22f - phase * 62f
                        val px = cx + i * 32f * (1f - phase * 0.4f)
                        drawCircle(
                            GoldBright.copy(alpha = (1f - phase) * 0.85f),
                            4f + (1f - phase) * 2.5f,
                            Offset(px, py)
                        )
                    }
                    drawLine(GoldBright.copy(alpha = 0.55f), Offset(w * 0.15f, h - 10f), Offset(w * 0.85f, h - 10f), 3f, StrokeCap.Round)
                }

                AdhkarAnimKind.WAKE_SLEEP -> {
                    // Peaceful starry night sky + glowing crescent + soft clouds
                    val moonCenter = Offset(cx, cy - 6f + sin(t * 2f * PI.toFloat()) * 6f)
                    drawCircle(GoldBright.copy(alpha = 0.16f * pulse), 50f * pulse, moonCenter)
                    drawCrescentMoon(moonCenter, 28f, GoldBright, Color(0xFF122843))

                    val stars = listOf(
                        Offset(w * 0.14f, h * 0.28f),
                        Offset(w * 0.26f, h * 0.52f),
                        Offset(w * 0.34f, h * 0.24f),
                        Offset(w * 0.66f, h * 0.22f),
                        Offset(w * 0.78f, h * 0.55f),
                        Offset(w * 0.86f, h * 0.30f),
                        Offset(w * 0.50f, h * 0.18f)
                    )
                    stars.forEachIndexed { idx, p ->
                        val tw = 0.3f + 0.7f * ((sin((t * 2f + idx * 0.45f) * PI.toFloat()) + 1f) / 2f)
                        drawCircle(Color(0xFFFFF6D6).copy(alpha = tw), 3f + tw * 2.5f, p)
                    }
                    // Gentle drifting cloud ellipses
                    val cloudShift = sin(t * 2f * PI.toFloat()) * 16f
                    drawOval(
                        Color.White.copy(alpha = 0.12f),
                        topLeft = Offset(w * 0.10f + cloudShift, h * 0.70f),
                        size = Size(92f, 22f)
                    )
                    drawOval(
                        Color.White.copy(alpha = 0.12f),
                        topLeft = Offset(w * 0.62f - cloudShift, h * 0.66f),
                        size = Size(105f, 24f)
                    )
                }
            }
            }
        }
    }
}

/**
 * Animated step-by-step Shia Ja'fari Ghusl al-Janabah (Tarteebi) demonstration.
 */
@Composable
fun GhuslStepAnimation(
    type: GhuslAnimType,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "ghusl_anim")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2300, easing = LinearEasing), RepeatMode.Restart),
        label = "ghusl_t"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ghusl_pulse"
    )

    val bgTop = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
    val bgBottom = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)
    val water = WuduSkyBlue
    val emerald = MaterialTheme.colorScheme.primary
    val skin = Color(0xFFEBC3A2)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(305.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f

            scale(scale = 1.40f, pivot = Offset(cx, cy)) {
            drawCircle(water.copy(alpha = 0.14f), 68f * pulse, Offset(cx, cy + 16f))

            when (type) {
                GhuslAnimType.INTENTION -> {
                    drawCircle(GoldBright.copy(alpha = 0.22f * pulse), 62f, Offset(cx, cy))
                    val heart = Path().apply {
                        moveTo(cx, cy + 28f)
                        cubicTo(cx - 56f, cy - 10f, cx - 40f, cy - 50f, cx, cy - 22f)
                        cubicTo(cx + 40f, cy - 50f, cx + 56f, cy - 10f, cx, cy + 28f)
                        close()
                    }
                    drawPath(heart, color = Color(0xFFE05D56).copy(alpha = 0.9f))
                    drawPath(heart, color = GoldBright, style = Stroke(width = 3.5f))
                    for (i in 0..5) {
                        val a = i * (PI / 3.0) + t * 2 * PI
                        val rx = cx + (cos(a) * 62f).toFloat()
                        val ry = cy + (sin(a) * 42f).toFloat()
                        drawSmallDrop(Offset(rx, ry), 6f, water)
                    }
                }

                GhuslAnimType.HEAD_NECK -> {
                    drawSimpleBody(cx, cy, skin, emerald, highlightPart = 0, water = water, pulse = pulse)
                    // Sparkling water drops cascading strictly over head & neck
                    for (i in -2..2) {
                        val dropY = cy - 82f + ((t + (i + 2) * 0.2f) % 1f) * 68f
                        drawSmallDrop(Offset(cx + i * 16f, dropY), 7f, water)
                    }
                    // Highlight ring around head/neck
                    drawCircle(water.copy(alpha = 0.7f), 30f * (0.95f + 0.08f * pulse), Offset(cx, cy - 42f), style = Stroke(3.5f))
                }

                GhuslAnimType.RIGHT_SIDE -> {
                    drawSimpleBody(cx, cy, skin, emerald, highlightPart = 1, water = water, pulse = pulse)
                    for (i in 0..3) {
                        val dy = cy - 30f + ((t + i * 0.25f) % 1f) * 102f
                        drawSmallDrop(Offset(cx + 22f + (i % 2) * 14f, dy), 7f, water)
                    }
                    drawSimpleArrow(Offset(cx + 68f, cy - 32f), Offset(cx + 68f, cy + 56f), water)
                }

                GhuslAnimType.LEFT_SIDE -> {
                    drawSimpleBody(cx, cy, skin, emerald, highlightPart = 2, water = water, pulse = pulse)
                    for (i in 0..3) {
                        val dy = cy - 30f + ((t + i * 0.25f) % 1f) * 102f
                        drawSmallDrop(Offset(cx - 22f - (i % 2) * 14f, dy), 7f, water)
                    }
                    drawSimpleArrow(Offset(cx - 68f, cy - 32f), Offset(cx - 68f, cy + 56f), water)
                    // Subtle completion star glow at top
                    drawCircle(GoldBright.copy(alpha = 0.7f * pulse), 7f, Offset(cx, cy - 80f))
                }
            }
            }
        }
    }
}

/**
 * Animated step-by-step Shia Ja'fari Tayammum demonstration canvas.
 */
@Composable
fun TayammumStepAnimation(
    type: TayammumAnimType,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "tayammum_anim")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "tay_t"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.10f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tay_pulse"
    )

    val earth = Color(0xFFB38655)
    val earthLight = Color(0xFFD9B282)
    val bgTop = earthLight.copy(alpha = 0.28f)
    val bgBottom = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f)
    val skin = Color(0xFFEBC3A2)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(305.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f

            scale(scale = 1.40f, pivot = Offset(cx, cy)) {
            when (type) {
                TayammumAnimType.INTENTION -> {
                    drawCircle(earth.copy(alpha = 0.20f * pulse), 64f, Offset(cx, cy))
                    val heart = Path().apply {
                        moveTo(cx, cy + 28f)
                        cubicTo(cx - 56f, cy - 10f, cx - 40f, cy - 50f, cx, cy - 22f)
                        cubicTo(cx + 40f, cy - 50f, cx + 56f, cy - 10f, cx, cy + 28f)
                        close()
                    }
                    drawPath(heart, color = earth.copy(alpha = 0.88f))
                    drawPath(heart, color = GoldBright, style = Stroke(3.5f))
                }

                TayammumAnimType.STRIKE_EARTH -> {
                    // Pure earth slab / Turbah below
                    drawRoundRect(
                        color = earth,
                        topLeft = Offset(cx - 95f, cy + 28f),
                        size = Size(190f, 34f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    drawRoundRect(
                        color = earthLight,
                        topLeft = Offset(cx - 88f, cy + 32f),
                        size = Size(176f, 10f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    // Palms descending smoothly & tapping once with ripple
                    val tapPhase = sin(t * PI.toFloat())
                    val palmY = cy - 42f + tapPhase * 52f
                    drawPalm(Offset(cx - 38f, palmY), skin)
                    drawPalm(Offset(cx + 38f, palmY), skin)
                    if (tapPhase > 0.8f) {
                        drawCircle(
                            GoldBright.copy(alpha = (1f - (tapPhase - 0.8f) * 5f).coerceIn(0f, 0.8f)),
                            radius = 34f + (tapPhase - 0.8f) * 180f,
                            center = Offset(cx, cy + 32f),
                            style = Stroke(3f)
                        )
                    }
                }

                TayammumAnimType.WIPE_FOREHEAD -> {
                    // Face + golden wiping band moving top -> bridge of nose
                    drawCircle(skin, 46f, Offset(cx, cy))
                    drawArc(Color(0xFF4B372B), 180f, 180f, true, Offset(cx - 46f, cy - 46f), Size(92f, 44f))
                    drawCircle(Color(0xFF2D241E), 4f, Offset(cx - 15f, cy + 2f))
                    drawCircle(Color(0xFF2D241E), 4f, Offset(cx + 15f, cy + 2f))
                    val wipeY = cy - 30f + t * 30f
                    drawRoundRect(
                        color = earthLight.copy(alpha = 0.72f),
                        topLeft = Offset(cx - 40f, wipeY),
                        size = Size(80f, 12f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawSimpleArrow(Offset(cx + 68f, cy - 32f), Offset(cx + 68f, cy + 4f), earth)
                    drawSimpleArrow(Offset(cx - 68f, cy - 32f), Offset(cx - 68f, cy + 4f), earth)
                }

                TayammumAnimType.WIPE_RIGHT_HAND, TayammumAnimType.WIPE_LEFT_HAND -> {
                    val dir = if (type == TayammumAnimType.WIPE_RIGHT_HAND) 1f else -1f
                    // Base hand silhouette (wrist -> fingertips)
                    drawLine(
                        color = skin,
                        start = Offset(cx - dir * 56f, cy),
                        end = Offset(cx + dir * 56f, cy),
                        strokeWidth = 34f,
                        cap = StrokeCap.Round
                    )
                    // Moving wiping palm bar from wrist -> fingertips
                    val progressX = cx - dir * 48f + dir * t * 96f
                    drawRoundRect(
                        color = earth.copy(alpha = 0.75f),
                        topLeft = Offset(progressX - 18f, cy - 26f),
                        size = Size(36f, 52f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    drawSimpleArrow(
                        Offset(cx - dir * 52f, cy + 42f),
                        Offset(cx + dir * 52f, cy + 42f),
                        earth
                    )
                }
            }
            }
        }
    }
}

/**
 * Compact animated emblem for each of the 6 Wudu Invalidators.
 */
@Composable
fun InvalidatorBadgeAnimation(
    type: InvalidatorAnimType,
    size: Dp = 74.dp
) {
    val infinite = rememberInfiniteTransition(label = "inv_anim")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "inv_t"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "inv_pulse"
    )

    val tint = when (type) {
        InvalidatorAnimType.URINE_STOOL -> WuduSkyBlue
        InvalidatorAnimType.WIND -> Color(0xFF56A8B8)
        InvalidatorAnimType.SLEEP -> Color(0xFF6B65C7)
        InvalidatorAnimType.UNCONSCIOUS -> PrayerWarmAmber
        InvalidatorAnimType.ISTIHADHA -> KidsCoral
        InvalidatorAnimType.GHUSL_REQUIRED -> MaterialTheme.colorScheme.primary
    }

    Box(modifier = Modifier.size(size)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val r = this.size.minDimension / 2f
            drawCircle(tint.copy(alpha = 0.16f), r * 0.96f, Offset(cx, cy))
            drawCircle(tint.copy(alpha = 0.4f), r * 0.92f, Offset(cx, cy), style = Stroke(2f))

            when (type) {
                InvalidatorAnimType.URINE_STOOL -> {
                    val dy = cy - r * 0.2f + t * r * 0.4f
                    drawSmallDrop(Offset(cx, dy), r * 0.28f, tint)
                }
                InvalidatorAnimType.WIND -> {
                    val shift = sin(t * 2f * PI.toFloat()) * 4f
                    drawLine(tint, Offset(cx - r * 0.45f + shift, cy - 8f), Offset(cx + r * 0.35f + shift, cy - 8f), 4f, StrokeCap.Round)
                    drawLine(tint, Offset(cx - r * 0.35f - shift, cy + 2f), Offset(cx + r * 0.45f - shift, cy + 2f), 4f, StrokeCap.Round)
                    drawLine(tint, Offset(cx - r * 0.40f + shift, cy + 12f), Offset(cx + r * 0.22f + shift, cy + 12f), 4f, StrokeCap.Round)
                }
                InvalidatorAnimType.SLEEP -> {
                    drawCrescentMoon(Offset(cx, cy + 2f), r * 0.38f * pulse, tint, tint.copy(alpha = 0.01f))
                }
                InvalidatorAnimType.UNCONSCIOUS -> {
                    rotate(t * 360f, Offset(cx, cy)) {
                        drawArc(tint, 0f, 220f, false, Offset(cx - r * 0.42f, cy - r * 0.42f), Size(r * 0.84f, r * 0.84f), style = Stroke(4.5f, cap = StrokeCap.Round))
                    }
                    drawCircle(tint, 4.5f * pulse, Offset(cx, cy))
                }
                InvalidatorAnimType.ISTIHADHA -> {
                    drawSmallDrop(Offset(cx, cy), r * 0.32f * pulse, tint)
                }
                InvalidatorAnimType.GHUSL_REQUIRED -> {
                    drawCircle(tint.copy(alpha = 0.3f * pulse), r * 0.56f, Offset(cx, cy))
                    drawSmallDrop(Offset(cx - 7f, cy + 2f), r * 0.24f, tint)
                    drawSmallDrop(Offset(cx + 8f, cy - 4f), r * 0.20f, WuduSkyBlue)
                }
            }
        }
    }
}

/**
 * Unique animated Islamic emblem for every Pillar of Islam (5) and Pillar of Faith (5).
 */
@Composable
fun PillarEmblemAnimation(
    type: PillarAnimType,
    size: Dp = 86.dp
) {
    val infinite = rememberInfiniteTransition(label = "pillar_anim")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4500, easing = LinearEasing), RepeatMode.Restart),
        label = "pil_t"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.10f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pil_pulse"
    )

    val emerald = MaterialTheme.colorScheme.primary
    val gold = GoldBright

    Box(modifier = Modifier.size(size)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val r = this.size.minDimension / 2f

            drawCircle(emerald.copy(alpha = 0.14f), r * 0.96f, Offset(cx, cy))
            drawCircle(gold.copy(alpha = 0.55f), r * 0.90f, Offset(cx, cy), style = Stroke(2f))

            when (type) {
                PillarAnimType.TAWHEED -> {
                    // Single luminous central star-sun pulsing with radiant symmetry
                    rotate(t * 360f, Offset(cx, cy)) {
                        for (i in 0 until 8) {
                            val a = i * (PI / 4.0)
                            drawLine(
                                gold,
                                Offset(cx + (cos(a) * r * 0.22f).toFloat(), cy + (sin(a) * r * 0.22f).toFloat()),
                                Offset(cx + (cos(a) * r * 0.62f).toFloat(), cy + (sin(a) * r * 0.62f).toFloat()),
                                3.5f,
                                StrokeCap.Round
                            )
                        }
                    }
                    drawCircle(gold, r * 0.24f * pulse, Offset(cx, cy))
                    drawCircle(emerald, r * 0.11f, Offset(cx, cy))
                }

                PillarAnimType.ADL -> {
                    // Balanced golden scales swaying gently into equilibrium
                    val tilt = sin(t * 2f * PI.toFloat()) * 6f
                    drawLine(emerald, Offset(cx, cy - r * 0.45f), Offset(cx, cy + r * 0.5f), 4f, StrokeCap.Round)
                    drawLine(gold, Offset(cx - r * 0.3f, cy + r * 0.5f), Offset(cx + r * 0.3f, cy + r * 0.5f), 4f, StrokeCap.Round)
                    rotate(tilt, Offset(cx, cy - r * 0.35f)) {
                        drawLine(gold, Offset(cx - r * 0.5f, cy - r * 0.35f), Offset(cx + r * 0.5f, cy - r * 0.35f), 4f, StrokeCap.Round)
                        drawCircle(gold, r * 0.14f, Offset(cx - r * 0.48f, cy))
                        drawCircle(gold, r * 0.14f, Offset(cx + r * 0.48f, cy))
                        drawLine(emerald, Offset(cx - r * 0.48f, cy - r * 0.35f), Offset(cx - r * 0.48f, cy), 2f)
                        drawLine(emerald, Offset(cx + r * 0.48f, cy - r * 0.35f), Offset(cx + r * 0.48f, cy), 2f)
                    }
                }

                PillarAnimType.NUBUWWAH -> {
                    // Radiant open lamp/lantern of guidance
                    drawCircle(gold.copy(alpha = 0.28f * pulse), r * 0.46f, Offset(cx, cy))
                    drawOval(gold, Offset(cx - r * 0.28f, cy - r * 0.32f), Size(r * 0.56f, r * 0.64f))
                    drawOval(Color(0xFFFFF8DF), Offset(cx - r * 0.16f, cy - r * 0.18f), Size(r * 0.32f, r * 0.36f))
                    drawRect(emerald, Offset(cx - r * 0.2f, cy + r * 0.3f), Size(r * 0.4f, r * 0.16f))
                }

                PillarAnimType.IMAMAH -> {
                    // Twelve glowing golden nodes orbiting smoothly (12 Imams)
                    rotate(t * 360f, Offset(cx, cy)) {
                        for (i in 0 until 12) {
                            val a = i * (2.0 * PI / 12.0)
                            val px = cx + (cos(a) * r * 0.62f).toFloat()
                            val py = cy + (sin(a) * r * 0.62f).toFloat()
                            drawCircle(gold, 4f, Offset(px, py))
                        }
                    }
                    drawCircle(emerald, r * 0.28f * pulse, Offset(cx, cy))
                    drawCircle(gold, r * 0.14f, Offset(cx, cy))
                }

                PillarAnimType.MAAD -> {
                    // Rising luminous golden path toward the horizon gate
                    val path = Path().apply {
                        moveTo(cx - r * 0.5f, cy + r * 0.52f)
                        lineTo(cx - r * 0.12f, cy - r * 0.18f)
                        lineTo(cx + r * 0.12f, cy - r * 0.18f)
                        lineTo(cx + r * 0.5f, cy + r * 0.52f)
                        close()
                    }
                    drawPath(path, brush = Brush.verticalGradient(listOf(gold, emerald.copy(alpha = 0.4f))))
                    drawCircle(gold.copy(alpha = 0.85f * pulse), r * 0.22f, Offset(cx, cy - r * 0.3f))
                }

                PillarAnimType.SALAH -> {
                    // Arched Mihrab + Turbah glow
                    val arch = Path().apply {
                        moveTo(cx - r * 0.36f, cy + r * 0.45f)
                        lineTo(cx - r * 0.36f, cy - r * 0.05f)
                        quadraticTo(cx, cy - r * 0.6f, cx + r * 0.36f, cy - r * 0.05f)
                        lineTo(cx + r * 0.36f, cy + r * 0.45f)
                        close()
                    }
                    drawPath(arch, emerald.copy(alpha = 0.6f))
                    drawPath(arch, gold, style = Stroke(3f))
                    drawRoundRect(gold, Offset(cx - r * 0.16f, cy + r * 0.28f), Size(r * 0.32f, r * 0.16f), CornerRadius(6f, 6f))
                }

                PillarAnimType.ZAKAH -> {
                    // Floating golden coins descending into open hand
                    val coinY = cy - r * 0.45f + t * r * 0.45f
                    drawCircle(gold, r * 0.17f, Offset(cx, coinY))
                    drawArc(emerald, 0f, 180f, false, Offset(cx - r * 0.45f, cy - r * 0.05f), Size(r * 0.9f, r * 0.55f), style = Stroke(5f, cap = StrokeCap.Round))
                }

                PillarAnimType.SAWM -> {
                    drawCrescentMoon(Offset(cx, cy), r * 0.48f * pulse, gold, emerald.copy(alpha = 0.08f))
                }

                PillarAnimType.HAJJ -> {
                    // Stylized Kaaba with golden Kiswah band + orbiting Tawaf ring
                    drawRect(Color(0xFF1D2220), Offset(cx - r * 0.30f, cy - r * 0.28f), Size(r * 0.60f, r * 0.58f))
                    drawRect(gold, Offset(cx - r * 0.30f, cy - r * 0.12f), Size(r * 0.60f, r * 0.11f))
                    val px = cx + (cos(t * 2f * PI.toFloat()) * r * 0.60f)
                    val py = cy + (sin(t * 2f * PI.toFloat()) * r * 0.22f)
                    drawOval(gold.copy(alpha = 0.38f), Offset(cx - r * 0.60f, cy - r * 0.22f), Size(r * 1.20f, r * 0.44f), style = Stroke(2f))
                    drawCircle(gold, 5f, Offset(px, py))
                }

                PillarAnimType.WILAYAH -> {
                    // Radiant emerald & gold loving heart
                    drawCircle(gold.copy(alpha = 0.24f * pulse), r * 0.65f, Offset(cx, cy))
                    val heart = Path().apply {
                        moveTo(cx, cy + r * 0.42f)
                        cubicTo(cx - r * 0.68f, cy - r * 0.06f, cx - r * 0.46f, cy - r * 0.58f, cx, cy - r * 0.22f)
                        cubicTo(cx + r * 0.46f, cy - r * 0.58f, cx + r * 0.68f, cy - r * 0.06f, cx, cy + r * 0.42f)
                        close()
                    }
                    drawPath(heart, SuccessGreen)
                    drawPath(heart, gold, style = Stroke(3f))
                }
            }
        }
    }
}

private fun DrawScope.drawCrescentMoon(center: Offset, radius: Float, moonColor: Color, cutoutColor: Color) {
    val outer = Path().apply {
        addOval(
            androidx.compose.ui.geometry.Rect(
                left = center.x - radius,
                top = center.y - radius,
                right = center.x + radius,
                bottom = center.y + radius
            )
        )
    }
    val cutR = radius * 0.80f
    val cutCx = center.x + radius * 0.35f
    val cutCy = center.y - radius * 0.15f
    val inner = Path().apply {
        addOval(
            androidx.compose.ui.geometry.Rect(
                left = cutCx - cutR,
                top = cutCy - cutR,
                right = cutCx + cutR,
                bottom = cutCy + cutR
            )
        )
    }
    val crescent = Path.combine(PathOperation.Difference, outer, inner)
    drawPath(crescent, color = moonColor)
}

private fun DrawScope.drawSmallDrop(tip: Offset, size: Float, color: Color) {
    val p = Path().apply {
        moveTo(tip.x, tip.y - size)
        cubicTo(tip.x + size, tip.y, tip.x + size * 0.9f, tip.y + size, tip.x, tip.y + size)
        cubicTo(tip.x - size * 0.9f, tip.y + size, tip.x - size, tip.y, tip.x, tip.y - size)
        close()
    }
    drawPath(p, color)
}

private fun DrawScope.drawSimpleArrow(from: Offset, to: Offset, color: Color) {
    drawLine(color, from, to, 4f, StrokeCap.Round)
    val dx = to.x - from.x
    val dy = to.y - from.y
    val len = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
    val ux = dx / len
    val uy = dy / len
    val head = 11f
    drawLine(color, to, Offset(to.x - ux * head - uy * head * 0.6f, to.y - uy * head + ux * head * 0.6f), 4f, StrokeCap.Round)
    drawLine(color, to, Offset(to.x - ux * head + uy * head * 0.6f, to.y - uy * head - ux * head * 0.6f), 4f, StrokeCap.Round)
}

private fun DrawScope.drawPalm(center: Offset, skin: Color) {
    drawRoundRect(
        color = skin,
        topLeft = Offset(center.x - 18f, center.y - 14f),
        size = Size(36f, 28f),
        cornerRadius = CornerRadius(12f, 12f)
    )
}

private fun DrawScope.drawSimpleBody(
    cx: Float,
    cy: Float,
    skin: Color,
    emerald: Color,
    highlightPart: Int, // 0=head, 1=right, 2=left
    water: Color,
    pulse: Float
) {
    // Head
    drawCircle(skin, 22f, Offset(cx, cy - 42f))
    // Torso
    drawRoundRect(
        color = emerald.copy(alpha = 0.85f),
        topLeft = Offset(cx - 28f, cy - 16f),
        size = Size(56f, 72f),
        cornerRadius = CornerRadius(18f, 18f)
    )
    // Highlight overlay for right or left side
    if (highlightPart == 1) {
        drawRoundRect(
            color = water.copy(alpha = 0.55f * pulse),
            topLeft = Offset(cx, cy - 16f),
            size = Size(28f, 72f),
            cornerRadius = CornerRadius(14f, 14f)
        )
    } else if (highlightPart == 2) {
        drawRoundRect(
            color = water.copy(alpha = 0.55f * pulse),
            topLeft = Offset(cx - 28f, cy - 16f),
            size = Size(28f, 72f),
            cornerRadius = CornerRadius(14f, 14f)
        )
    }
    // Legs
    drawLine(if (highlightPart == 2) water else emerald, Offset(cx - 12f, cy + 52f), Offset(cx - 12f, cy + 84f), 14f, StrokeCap.Round)
    drawLine(if (highlightPart == 1) water else emerald, Offset(cx + 12f, cy + 52f), Offset(cx + 12f, cy + 84f), 14f, StrokeCap.Round)
}
