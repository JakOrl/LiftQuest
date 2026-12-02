package com.example.liftquest.ui.components

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.liftquest.domain.Rank
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.launch

//==========================================
// Burst particles
//==========================================
private const val BURST_COUNT = 16
private val BurstGold = Color(0xFFFFC94D)

//==========================================
// Rank up celebration
//==========================================
@Composable
fun RankUpCelebration(rank: Rank, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scale = remember { Animatable(0f) }
    val spin = remember { Animatable(0f) }
    val burst = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }

    LaunchedEffect(rank) {
        val animationsOff = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
        if (animationsOff) {
            scale.snapTo(1f)
            textAlpha.snapTo(1f)
            return@LaunchedEffect
        }
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        launch {
            scale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        launch { burst.animateTo(1f, tween(1500, easing = FastOutSlowInEasing)) }
        spin.animateTo(720f, tween(1500, easing = FastOutSlowInEasing))
        textAlpha.animateTo(1f, tween(500))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.78f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(320.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawBurst(progress = burst.value)
                    }
                    RankBadge(
                        rank = rank,
                        size = 190.dp,
                        modifier = Modifier.graphicsLayer {
                            scaleX = scale.value
                            scaleY = scale.value
                            rotationY = spin.value
                            cameraDistance = 14f * density
                        }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "RANK UP",
                    color = BurstGold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 6.sp,
                    modifier = Modifier.graphicsLayer { alpha = textAlpha.value }
                )
                Text(
                    text = rank.displayName,
                    color = Color.White,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer { alpha = textAlpha.value }
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Tap anywhere to continue",
                    color = Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.graphicsLayer { alpha = textAlpha.value }
                )
            }
        }
    }
}

//==========================================
// Burst drawing
//==========================================
private fun DrawScope.drawBurst(progress: Float) {
    if (progress <= 0f) return
    val centre = Offset(size.width / 2f, size.height / 2f)
    val maxDistance = size.minDimension / 2f
    for (i in 0 until BURST_COUNT) {
        val angle = (i * 2.0 * PI / BURST_COUNT).toFloat() + (i % 3) * 0.12f
        val reach = 0.55f + 0.45f * ((i % 4) / 3f)
        val distance = maxDistance * reach * progress
        val position = Offset(
            centre.x + cos(angle) * distance,
            centre.y + sin(angle) * distance
        )
        val radius = size.minDimension * (0.035f + 0.02f * (i % 3)) * (1f - progress * 0.6f)
        val fade = (1f - progress).coerceIn(0f, 1f)
        drawBurstStar(position, radius, if (i % 2 == 0) Color.White else BurstGold, fade)
    }
}

private fun DrawScope.drawBurstStar(center: Offset, radius: Float, color: Color, alpha: Float) {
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
    drawPath(path, color, alpha = alpha)
}
