package com.example.liftquest.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.liftquest.viewmodel.ChartPoint

//==========================================
// Weight chart
//==========================================
@Composable
fun WeightChart(points: List<ChartPoint>, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Canvas(modifier = modifier.fillMaxWidth().height(180.dp)) {
        if (points.isEmpty()) return@Canvas
        val minW = points.minOf { it.weightKg }
        val maxW = points.maxOf { it.weightKg }
        val low = if (maxW == minW) minW - 1.0 else minW
        val high = if (maxW == minW) maxW + 1.0 else maxW
        val pad = 12.dp.toPx()
        val w = size.width - pad * 2
        val h = size.height - pad * 2

        for (i in 0..2) {
            val y = pad + h * i / 2f
            drawLine(
                color = gridColor,
                start = Offset(pad, y),
                end = Offset(size.width - pad, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        fun xAt(i: Int): Float =
            if (points.size == 1) pad + w / 2f else pad + w * i / (points.size - 1).toFloat()

        fun yAt(value: Double): Float =
            pad + h * (1f - ((value - low) / (high - low)).toFloat())

        val path = Path()
        points.forEachIndexed { i, point ->
            val x = xAt(i)
            val y = yAt(point.weightKg)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        points.forEachIndexed { i, point ->
            drawCircle(color = lineColor, radius = 5.dp.toPx(), center = Offset(xAt(i), yAt(point.weightKg)))
        }
    }
}
