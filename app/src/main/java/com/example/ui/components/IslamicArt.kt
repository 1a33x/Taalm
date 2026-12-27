package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ReadexProFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Eight-pointed Islamic geometric star badge (Rub el Hizb) used for Surah numbers and Ayah markers.
 */
@Composable
fun IslamicStarBadge(
    numberText: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    strokeColor: Color = MaterialTheme.colorScheme.secondary,
    fillColor: Color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
    textColor: Color = MaterialTheme.colorScheme.primary
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val side = this.size.minDimension * 0.66f
            val topLeft = Offset((this.size.width - side) / 2f, (this.size.height - side) / 2f)
            // First square
            drawRect(color = fillColor, topLeft = topLeft, size = Size(side, side))
            drawRect(color = strokeColor, topLeft = topLeft, size = Size(side, side), style = Stroke(width = 2.6f))
            // Second rotated 45° square
            rotate(45f) {
                drawRect(color = fillColor, topLeft = topLeft, size = Size(side, side))
                drawRect(color = strokeColor, topLeft = topLeft, size = Size(side, side), style = Stroke(width = 2.6f))
            }
            // Inner delicate circle
            drawCircle(
                color = strokeColor.copy(alpha = 0.45f),
                radius = this.size.minDimension * 0.25f,
                style = Stroke(width = 1.4f)
            )
        }
        Text(
            text = numberText,
            color = textColor,
            fontFamily = ReadexProFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (numberText.length >= 3) 11.sp else 13.sp,
            maxLines = 1
        )
    }
}

/**
 * Subtle repeating geometric lattice pattern drawn on Canvas behind headers/cards.
 */
@Composable
fun GeometricPatternCanvas(
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f)
) {
    Canvas(modifier = modifier) {
        val step = 64f
        var y = 0f
        while (y < size.height + step) {
            var x = 0f
            while (x < size.width + step) {
                val r = step * 0.32f
                val path = Path().apply {
                    moveTo(x, y - r)
                    lineTo(x + r, y)
                    lineTo(x, y + r)
                    lineTo(x - r, y)
                    close()
                }
                drawPath(path, color = lineColor, style = Stroke(width = 1.2f))
                drawCircle(color = lineColor, radius = r * 0.26f, center = Offset(x, y))
                x += step
            }
            y += step
        }
    }
}

/**
 * Decorative ornamental golden divider with central star.
 */
@Composable
fun OrnamentalDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)
) {
    Canvas(modifier = modifier) {
        val midY = size.height / 2f
        val midX = size.width / 2f
        val starR = minOf(size.height * 0.38f, 10f)
        // Left line
        drawLine(
            color = color.copy(alpha = 0.45f),
            start = Offset(0f, midY),
            end = Offset(midX - starR * 2.2f, midY),
            strokeWidth = 1.8f
        )
        // Right line
        drawLine(
            color = color.copy(alpha = 0.45f),
            start = Offset(midX + starR * 2.2f, midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.8f
        )
        // Central diamond star
        val p = Path().apply {
            moveTo(midX, midY - starR)
            lineTo(midX + starR, midY)
            lineTo(midX, midY + starR)
            lineTo(midX - starR, midY)
            close()
        }
        drawPath(p, color = color)
        drawCircle(color = color.copy(alpha = 0.55f), radius = starR * 0.35f, center = Offset(midX - starR * 1.6f, midY))
        drawCircle(color = color.copy(alpha = 0.55f), radius = starR * 0.35f, center = Offset(midX + starR * 1.6f, midY))
    }
}

/**
 * Joyful animated sparkle/star burst overlay triggered whenever a child taps a letter
 * or completes a step/quiz answer!
 */
@Composable
fun SparkleBurstOverlay(
    triggerKey: Int,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.secondary
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(triggerKey) {
        if (triggerKey > 0) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
            )
        }
    }

    if (triggerKey > 0 && progress.value < 1f) {
        val t = progress.value
        val palette = listOf(
            accentColor,
            Color(0xFFF3C65F),
            Color(0xFF4FD1A7),
            Color(0xFFE98A6D),
            Color(0xFF70C9E8)
        )
        Canvas(modifier = modifier) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxR = size.minDimension * 0.52f
            val count = 14
            for (i in 0 until count) {
                val angle = (2.0 * PI * i) / count + (t * 0.28)
                val dist = maxR * (0.18f + t * 0.85f) * if (i % 2 == 0) 1f else 0.72f
                val px = center.x + (cos(angle) * dist).toFloat()
                val py = center.y + (sin(angle) * dist).toFloat()
                val r = (1f - t) * if (i % 2 == 0) 11f else 7f
                val col = palette[i % palette.size].copy(alpha = (1f - t).coerceIn(0f, 1f))
                if (i % 3 == 0) {
                    val starPath = Path().apply {
                        moveTo(px, py - r * 1.4f)
                        lineTo(px + r * 0.45f, py - r * 0.45f)
                        lineTo(px + r * 1.4f, py)
                        lineTo(px + r * 0.45f, py + r * 0.45f)
                        lineTo(px, py + r * 1.4f)
                        lineTo(px - r * 0.45f, py + r * 0.45f)
                        lineTo(px - r * 1.4f, py)
                        lineTo(px - r * 0.45f, py - r * 0.45f)
                        close()
                    }
                    drawPath(starPath, color = col)
                } else {
                    drawCircle(color = col, radius = r, center = Offset(px, py))
                }
            }
        }
    }
}
