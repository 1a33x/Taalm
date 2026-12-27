package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LocalAppStrings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen animated Quran opening experience shown every time the app opens
 * (and replayable from Settings).
 */
@Composable
fun SplashQuranScreen(
    onFinished: () -> Unit
) {
    val strings = LocalAppStrings.current

    val scaleIn = remember { Animatable(0.75f) }
    val coverOpen = remember { Animatable(0f) }       // 0 = closed, 1 = opened wide
    val innerGlow = remember { Animatable(0f) }
    val pageTurn = remember { Animatable(0f) }
    val textReveal = remember { Animatable(0f) }
    val fadeOut = remember { Animatable(1f) }

    val infinite = rememberInfiniteTransition(label = "splash_ambient")
    val starRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(22000, easing = LinearEasing), RepeatMode.Restart),
        label = "star_rot"
    )
    val twinkle by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "twinkle"
    )

    LaunchedEffect(Unit) {
        launch {
            scaleIn.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        }
        delay(450)
        launch {
            coverOpen.animateTo(1f, tween(1150, easing = FastOutSlowInEasing))
        }
        delay(320)
        launch {
            innerGlow.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
        }
        delay(220)
        launch {
            pageTurn.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
        }
        delay(350)
        launch {
            textReveal.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
        }
        delay(1450)
        fadeOut.animateTo(0f, tween(420))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(fadeOut.value)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF041A15),
                        Color(0xFF083529),
                        Color(0xFF052019)
                    )
                )
            )
            .clickable(onClick = onFinished)
            .testTag("splash_quran_screen")
    ) {
        // Subtle geometric rotating background star & twinkling sky motes
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.44f)

            // Radiating golden aura emerging as Quran opens
            if (innerGlow.value > 0.01f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            GoldBright.copy(alpha = 0.46f * innerGlow.value),
                            GoldPrimary.copy(alpha = 0.16f * innerGlow.value),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.minDimension * (0.45f + 0.35f * innerGlow.value)
                    ),
                    radius = size.minDimension * 0.9f,
                    center = center
                )

                // Soft sunbeams shooting upward from open book
                for (i in -3..3) {
                    val angle = -90.0 + i * 16.0
                    val rad = Math.toRadians(angle)
                    val endX = center.x + (cos(rad) * size.height * 0.55f).toFloat()
                    val endY = center.y + (sin(rad) * size.height * 0.55f).toFloat()
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                GoldBright.copy(alpha = 0.24f * innerGlow.value),
                                Color.Transparent
                            ),
                            start = center,
                            end = Offset(endX, endY)
                        ),
                        start = center,
                        end = Offset(endX, endY),
                        strokeWidth = 22f
                    )
                }
            }

            // Large subtle rotating Islamic star mandala
            rotate(starRotation, pivot = center) {
                val r = size.minDimension * 0.43f
                val sq = r * 1.1f
                drawRect(
                    color = GoldPrimary.copy(alpha = 0.12f),
                    topLeft = Offset(center.x - sq / 2f, center.y - sq / 2f),
                    size = Size(sq, sq),
                    style = Stroke(width = 2.2f)
                )
                rotate(45f, pivot = center) {
                    drawRect(
                        color = GoldPrimary.copy(alpha = 0.12f),
                        topLeft = Offset(center.x - sq / 2f, center.y - sq / 2f),
                        size = Size(sq, sq),
                        style = Stroke(width = 2.2f)
                    )
                }
            }

            // Twinkling stars
            val starCoords = listOf(
                0.15f to 0.12f, 0.82f to 0.15f, 0.28f to 0.23f, 0.72f to 0.26f,
                0.12f to 0.55f, 0.88f to 0.52f, 0.20f to 0.78f, 0.80f to 0.76f,
                0.50f to 0.10f, 0.35f to 0.85f, 0.65f to 0.88f
            )
            starCoords.forEachIndexed { idx, (fx, fy) ->
                val a = if (idx % 2 == 0) twinkle else (1.2f - twinkle).coerceIn(0.2f, 0.9f)
                drawCircle(
                    color = GoldBright.copy(alpha = a * 0.7f),
                    radius = if (idx % 3 == 0) 4.2f else 2.6f,
                    center = Offset(size.width * fx, size.height * fy)
                )
            }
        }

        // Skip button in corner respecting safe insets
        TextButton(
            onClick = onFinished,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .testTag("splash_skip_button")
        ) {
            Text(
                text = strings.skip,
                color = GoldBright.copy(alpha = 0.85f),
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }

        // Centerpiece: Animated 3D Opening Quran Book + Title + Creator Credit
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Animated Book Assembly
            Box(
                modifier = Modifier
                    .size(width = 270.dp, height = 210.dp)
                    .graphicsLayer {
                        scaleX = scaleIn.value
                        scaleY = scaleIn.value
                    },
                contentAlignment = Alignment.Center
            ) {
                // Wooden Rehal Stand silhouette beneath book
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val midX = size.width / 2f
                    val baseY = size.height * 0.86f
                    val standPath = Path().apply {
                        moveTo(midX - 95f, baseY - 22f)
                        lineTo(midX + 95f, baseY + 26f)
                        lineTo(midX + 82f, baseY + 38f)
                        lineTo(midX - 108f, baseY - 8f)
                        close()
                    }
                    val standPath2 = Path().apply {
                        moveTo(midX + 95f, baseY - 22f)
                        lineTo(midX - 95f, baseY + 26f)
                        lineTo(midX - 82f, baseY + 38f)
                        lineTo(midX + 108f, baseY - 8f)
                        close()
                    }
                    drawPath(standPath, color = Color(0xFF5D3A1E))
                    drawPath(standPath2, color = Color(0xFF704724))
                }

                // Right illuminated page (stationary base)
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .graphicsLayer {
                            translationX = (coverOpen.value * 58f) * density
                        }
                        .size(width = 114.dp, height = 152.dp)
                ) {
                    IlluminatedPageCanvas(isRightPage = true, glow = innerGlow.value)
                }

                // Left illuminated page fanning open
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .graphicsLayer {
                            cameraDistance = 16f * density
                            transformOrigin = TransformOrigin(1f, 0.5f)
                            translationX = (-coverOpen.value * 56f) * density
                            rotationY = (1f - coverOpen.value) * 165f
                            alpha = if (coverOpen.value > 0.08f) 1f else 0f
                        }
                        .size(width = 114.dp, height = 152.dp)
                ) {
                    IlluminatedPageCanvas(isRightPage = false, glow = innerGlow.value)
                }

                // Floating turning page inside
                if (coverOpen.value > 0.35f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .graphicsLayer {
                                cameraDistance = 18f * density
                                transformOrigin = TransformOrigin(0f, 0.5f)
                                rotationY = -pageTurn.value * 165f
                                alpha = (1f - (pageTurn.value - 0.8f).coerceAtLeast(0f) * 5f).coerceIn(0f, 0.9f)
                            }
                            .size(width = 108.dp, height = 146.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRoundRect(
                                color = Color(0xFFFFF8E8),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                            drawRoundRect(
                                color = GoldPrimary.copy(alpha = 0.5f),
                                cornerRadius = CornerRadius(6f, 6f),
                                style = Stroke(width = 2f)
                            )
                        }
                    }
                }

                // Ornate Front Cover swinging open smoothly
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .graphicsLayer {
                            cameraDistance = 18f * density
                            transformOrigin = TransformOrigin(0f, 0.5f)
                            translationX = (coverOpen.value * 4f) * density
                            rotationY = -coverOpen.value * 172f
                            alpha = (1f - coverOpen.value * 0.92f).coerceIn(0f, 1f)
                        }
                        .size(width = 122.dp, height = 160.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Emerald embossed leather cover
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF0E6852), Color(0xFF073A2D))
                            ),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                        // Gold ornate border
                        drawRoundRect(
                            color = GoldBright,
                            topLeft = Offset(10f, 10f),
                            size = Size(size.width - 20f, size.height - 20f),
                            cornerRadius = CornerRadius(8f, 8f),
                            style = Stroke(width = 3.2f)
                        )
                        // Center medallion
                        val c = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(color = GoldPrimary.copy(alpha = 0.35f), radius = 32f, center = c)
                        drawCircle(color = GoldBright, radius = 26f, center = c, style = Stroke(width = 2.6f))
                        rotate(45f, pivot = c) {
                            drawRect(
                                color = GoldBright,
                                topLeft = Offset(c.x - 16f, c.y - 16f),
                                size = Size(32f, 32f),
                                style = Stroke(width = 2.2f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // App Name Reveal
            Column(
                modifier = Modifier.graphicsLayer {
                    alpha = textReveal.value
                    translationY = (1f - textReveal.value) * 28f
                },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَٰنِ ٱلرَّحِيمِ",
                    fontFamily = AmiriFontFamily,
                    color = GoldBright,
                    fontSize = 20.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.appName,
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFF8E8),
                    fontSize = 54.sp,
                    lineHeight = 62.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.appTagline,
                    fontFamily = CairoFontFamily,
                    color = Color(0xFFCFE8DE),
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(18.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GoldPrimary.copy(alpha = 0.16f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GoldBright.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = strings.madeBy,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 7.dp),
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = GoldBright,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun IlluminatedPageCanvas(
    isRightPage: Boolean,
    glow: Float
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        // Warm illuminated parchment page
        val bgColors = if (isRightPage) {
            listOf(Color(0xFFFFF6E0), Color(0xFFF3E4C2))
        } else {
            listOf(Color(0xFFF3E4C2), Color(0xFFFFF6E0))
        }
        drawRoundRect(
            brush = Brush.horizontalGradient(bgColors),
            cornerRadius = CornerRadius(8f, 8f)
        )
        // Outer gold illuminated frame
        drawRoundRect(
            color = GoldPrimary,
            topLeft = Offset(7f, 7f),
            size = Size(size.width - 14f, size.height - 14f),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = 2.6f)
        )
        drawRoundRect(
            color = Color(0xFF0A5C48).copy(alpha = 0.65f),
            topLeft = Offset(12f, 12f),
            size = Size(size.width - 24f, size.height - 24f),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 1.4f)
        )
        // Ornamental golden header arch
        drawRoundRect(
            color = GoldPrimary.copy(alpha = 0.35f + 0.35f * glow),
            topLeft = Offset(18f, 20f),
            size = Size(size.width - 36f, 18f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // Simulated glowing calligraphy lines
        var y = 50f
        for (i in 0 until 8) {
            val inset = if (i == 7) 34f else 20f
            drawLine(
                color = Color(0xFF2B2318).copy(alpha = 0.45f),
                start = Offset(inset, y),
                end = Offset(size.width - inset, y),
                strokeWidth = 3.2f
            )
            y += 11f
        }
        // Subtle glow shimmer
        if (glow > 0.05f) {
            drawCircle(
                color = GoldBright.copy(alpha = 0.16f * glow),
                radius = size.minDimension * 0.42f,
                center = Offset(size.width / 2f, size.height / 2f)
            )
        }
    }
}
