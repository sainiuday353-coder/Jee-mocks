package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PercentilePredictor
import com.example.ui.theme.CobaltSecondary
import com.example.ui.theme.GoldBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SurfaceWhite
import java.util.Locale

@Composable
fun PercentileTrendCard(
    userMarks: Int,
    userPercentile: Double,
    modifier: Modifier = Modifier
) {
    val points = PercentilePredictor.curvePoints.filter { it.marks >= 0 }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceWhite,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "NTA Marks vs Percentile Trend",
                        style = MaterialTheme.typography.headlineSmall,
                        color = NavyPrimary
                    )
                    Text(
                        text = "Estimated from 2024–2026 JEE Mains shifts",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(GoldBright)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "You",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                val padLeft = 10f
                val padRight = 16f
                val padTop = 18f
                val padBottom = 16f
                val chartW = size.width - padLeft - padRight
                val chartH = size.height - padTop - padBottom

                fun xFor(marks: Float): Float = padLeft + (marks.coerceIn(0f, 300f) / 300f) * chartW
                fun yFor(pct: Float): Float = padTop + (1f - (pct.coerceIn(0f, 100f) / 100f)) * chartH

                // Horizontal grid lines at 25, 50, 75, 100
                listOf(25f, 50f, 75f, 100f).forEach { level ->
                    val y = yFor(level)
                    drawLine(
                        color = SlateBorder,
                        start = Offset(padLeft, y),
                        end = Offset(size.width - padRight, y),
                        strokeWidth = 1.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                    )
                }

                // Build curve path
                val linePath = Path()
                val fillPath = Path()
                points.forEachIndexed { idx, pt ->
                    val cx = xFor(pt.marks.toFloat())
                    val cy = yFor(pt.percentile.toFloat())
                    if (idx == 0) {
                        linePath.moveTo(cx, cy)
                        fillPath.moveTo(cx, size.height - padBottom)
                        fillPath.lineTo(cx, cy)
                    } else {
                        linePath.lineTo(cx, cy)
                        fillPath.lineTo(cx, cy)
                    }
                }
                fillPath.lineTo(xFor(300f), size.height - padBottom)
                fillPath.close()

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            CobaltSecondary.copy(alpha = 0.25f),
                            CobaltSecondary.copy(alpha = 0.02f)
                        ),
                        startY = padTop,
                        endY = size.height - padBottom
                    )
                )
                drawPath(
                    path = linePath,
                    color = CobaltSecondary,
                    style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // User marker
                val ux = xFor(userMarks.toFloat())
                val uy = yFor(userPercentile.toFloat())
                drawLine(
                    color = GoldBright.copy(alpha = 0.65f),
                    start = Offset(ux, uy),
                    end = Offset(ux, size.height - padBottom),
                    strokeWidth = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                )
                drawCircle(color = GoldBright.copy(alpha = 0.3f), radius = 20f, center = Offset(ux, uy))
                drawCircle(color = GoldBright, radius = 10f, center = Offset(ux, uy))
                drawCircle(color = Color.White, radius = 4.5f, center = Offset(ux, uy))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("0", "75", "150", "225", "300").forEach { lbl ->
                    Text(
                        text = lbl,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Your Position: $userMarks/300 → ${String.format(Locale.US, "%.2f", userPercentile)} %ile",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = NavyPrimary,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "NTA JEE Mains Score Benchmarks",
                style = MaterialTheme.typography.titleSmall,
                color = NavyPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))

            PercentilePredictor.referenceMilestones.forEach { (pct, marksBand) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = pct,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        fontWeight = FontWeight.Bold,
                        color = CobaltSecondary
                    )
                    Text(
                        text = marksBand,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
