package com.example.liftquest.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.liftquest.domain.Rank
import kotlin.math.PI
import kotlin.math.sin

//==========================================
// Rank colours
//==========================================
private data class RankColors(val light: Color, val base: Color, val dark: Color)

private fun rankColors(rank: Rank): RankColors = when (rank) {
    Rank.BRONZE -> RankColors(Color(0xFFF0B27A), Color(0xFFCD7F32), Color(0xFF8B5A2B))
    Rank.SILVER -> RankColors(Color(0xFFF1F3F8), Color(0xFFC0C6D0), Color(0xFF8A919E))
    Rank.GOLD -> RankColors(Color(0xFFFFE9A8), Color(0xFFFFC94D), Color(0xFFC58F00))
    Rank.PLATINUM -> RankColors(Color(0xFFE3F6F5), Color(0xFF8FD3D0), Color(0xFF4A9A9A))
    Rank.DIAMOND -> RankColors(Color(0xFFFFFFFF), Color(0xFF9ED8FF), Color(0xFF7B5CE6))
}

//==========================================
// Sparkle positions
//==========================================
private data class SparkleSpec(val x: Float, val y: Float, val phase: Float, val size: Float)

private val sparkleSpecs = listOf(
    SparkleSpec(0.10f, 0.14f, 0.00f, 0.10f),
    SparkleSpec(0.92f, 0.22f, 0.30f, 0.08f),
    SparkleSpec(0.80f, 0.86f, 0.55f, 0.09f),
    SparkleSpec(0.14f, 0.78f, 0.75f, 0.07f),
    SparkleSpec(0.52f, 0.075f, 0.15f, 0.06f)
)

//==========================================
// Rank badge
//==========================================
@Composable
fun RankBadge(rank: Rank, modifier: Modifier = Modifier, size: Dp = 96.dp) {
    val transition = rememberInfiniteTransition(label = "rankBadge")
    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "sparkleTime"
    )
    val bob by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(2000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bob"
    )
    val colors = rankColors(rank)
    val sparkleCount = rank.ordinal + 1

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "${rank.displayName} rank badge" }
    ) {
        val w = this.size.width
        translate(top = bob * w * 0.015f) {
            drawGem(colors, w)
        }
        sparkleSpecs.take(sparkleCount).forEach { spec ->
            val cycle = (time + spec.phase) % 1f
            val intensity = if (cycle < 0.5f) sin(cycle / 0.5f * PI.toFloat()) else 0f
            if (intensity > 0f) {
                drawSparkle(
                    center = Offset(spec.x * w, spec.y * w),
                    radius = spec.size * w * (0.4f + 0.6f * intensity),
                    edgeColor = colors.dark,
                    alpha = intensity
                )
            }
        }
    }
}

//==========================================
// Gem drawing
//==========================================
private fun DrawScope.drawGem(colors: RankColors, w: Float) {
    fun facet(color: Color, vararg coords: Float) {
        val path = Path().apply {
            moveTo(coords[0] * w, coords[1] * w)
            for (i in 2 until coords.size step 2) lineTo(coords[i] * w, coords[i + 1] * w)
            close()
        }
        drawPath(path, color, style = Fill)
    }

    facet(colors.light, 0.25f, 0.12f, 0.75f, 0.12f, 0.62f, 0.40f, 0.38f, 0.40f)
    facet(lerp(colors.light, colors.base, 0.5f), 0.25f, 0.12f, 0.38f, 0.40f, 0.02f, 0.40f)
    facet(colors.base, 0.75f, 0.12f, 0.98f, 0.40f, 0.62f, 0.40f)
    facet(lerp(colors.base, colors.dark, 0.4f), 0.02f, 0.40f, 0.38f, 0.40f, 0.5f, 0.92f)
    facet(colors.base, 0.38f, 0.40f, 0.62f, 0.40f, 0.5f, 0.92f)
    facet(colors.dark, 0.62f, 0.40f, 0.98f, 0.40f, 0.5f, 0.92f)

    val outline = Path().apply {
        moveTo(0.25f * w, 0.12f * w)
        lineTo(0.75f * w, 0.12f * w)
        lineTo(0.98f * w, 0.40f * w)
        lineTo(0.5f * w, 0.92f * w)
        lineTo(0.02f * w, 0.40f * w)
        close()
    }
    drawPath(outline, colors.dark, style = Stroke(width = w * 0.025f, join = StrokeJoin.Round))
}

//==========================================
// Sparkle drawing
//==========================================
private fun DrawScope.drawSparkle(center: Offset, radius: Float, edgeColor: Color, alpha: Float) {
    val inner = radius * 0.28f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path, Color.White, alpha = alpha, style = Fill)
    drawPath(
        path,
        edgeColor,
        alpha = alpha,
        style = Stroke(width = radius * 0.12f, join = StrokeJoin.Round)
    )
}
