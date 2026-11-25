package com.vitalpulse.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vitalpulse.app.core.common.DateUtils
import com.vitalpulse.app.domain.model.DailyHealthSummary
import com.vitalpulse.app.ui.theme.ActivityAmber
import com.vitalpulse.app.ui.theme.HeartRose
import com.vitalpulse.app.ui.theme.HydrationBlue
import com.vitalpulse.app.ui.theme.TealPrimary
import com.vitalpulse.app.ui.theme.WellnessEmerald

@Composable
fun HydrationProgressRing(
    currentMl: Int,
    goalMl: Int,
    size: Dp = 148.dp,
    modifier: Modifier = Modifier
) {
    val rawProgress = if (goalMl > 0) (currentMl.toFloat() / goalMl.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "hydration_ring"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = 14.dp.toPx()
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(HydrationBlue, TealPrimary, WellnessEmerald, HydrationBlue)
                ),
                startAngle = -90f,
                sweepAngle = animatedProgress * 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$currentMl",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "/ $goalMl ml",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${(rawProgress * 100).toInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = HydrationBlue
            )
        }
    }
}

@Composable
fun HeartRateLineChart(
    summaries: List<DailyHealthSummary>,
    modifier: Modifier = Modifier
) {
    val points = summaries.mapIndexedNotNull { index, s ->
        s.avgHeartRateBpm?.let { index to it }
    }
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val surfaceColor = MaterialTheme.colorScheme.surface

    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(170.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Log heart rate readings to see your trend curve",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val minBpm = (points.minOf { it.second } - 8).coerceAtLeast(45)
    val maxBpm = (points.maxOf { it.second } + 8).coerceAtMost(130)
    val span = (maxBpm - minBpm).coerceAtLeast(10).toFloat()

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
        ) {
            val padH = 16.dp.toPx()
            val padV = 18.dp.toPx()
            val chartW = size.width - padH * 2
            val chartH = size.height - padV * 2

            // Reference dashed horizontal lines
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            for (i in 0..2) {
                val y = padV + (chartH / 2f) * i
                drawLine(
                    color = gridColor,
                    start = Offset(padH, y),
                    end = Offset(size.width - padH, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dashEffect
                )
            }

            val totalSlots = (summaries.size - 1).coerceAtLeast(1)
            val offsets = points.map { (idx, bpm) ->
                val x = padH + (idx.toFloat() / totalSlots.toFloat()) * chartW
                val normalized = (bpm - minBpm) / span
                val y = padV + chartH - (normalized * chartH)
                Offset(x, y)
            }

            if (offsets.size >= 2) {
                val strokePath = Path().apply {
                    moveTo(offsets.first().x, offsets.first().y)
                    for (i in 1 until offsets.size) {
                        val prev = offsets[i - 1]
                        val curr = offsets[i]
                        val midX = (prev.x + curr.x) / 2f
                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(strokePath)
                    lineTo(offsets.last().x, padV + chartH)
                    lineTo(offsets.first().x, padV + chartH)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(HeartRose.copy(alpha = 0.28f), Color.Transparent),
                        startY = padV,
                        endY = padV + chartH
                    )
                )

                drawPath(
                    path = strokePath,
                    color = HeartRose,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            offsets.forEach { pt ->
                drawCircle(color = HeartRose, radius = 5.dp.toPx(), center = pt)
                drawCircle(color = surfaceColor, radius = 2.5.dp.toPx(), center = pt)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        ChartDateAxis(summaries = summaries)
    }
}

@Composable
fun HydrationBarChart(
    summaries: List<DailyHealthSummary>,
    goalMl: Int,
    modifier: Modifier = Modifier
) {
    val maxVal = maxOf(goalMl, summaries.maxOfOrNull { it.totalWaterMl } ?: goalMl, 500).toFloat()
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val goalLineColor = TealPrimary.copy(alpha = 0.65f)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(165.dp)
        ) {
            if (summaries.isEmpty()) return@Canvas
            val padH = 10.dp.toPx()
            val padTop = 14.dp.toPx()
            val padBottom = 8.dp.toPx()
            val chartW = size.width - padH * 2
            val chartH = size.height - padTop - padBottom

            // Goal dashed line
            val goalY = padTop + chartH * (1f - (goalMl / maxVal).coerceIn(0f, 1f))
            drawLine(
                color = goalLineColor,
                start = Offset(padH, goalY),
                end = Offset(size.width - padH, goalY),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
            )

            val slotWidth = chartW / summaries.size.coerceAtLeast(1)
            val barWidth = (slotWidth * 0.56f).coerceIn(6.dp.toPx(), 28.dp.toPx())

            summaries.forEachIndexed { index, summary ->
                val left = padH + index * slotWidth + (slotWidth - barWidth) / 2f
                val ratio = (summary.totalWaterMl / maxVal).coerceIn(0f, 1f)
                val barHeight = (ratio * chartH).coerceAtLeast(4.dp.toPx())
                val top = padTop + chartH - barHeight

                // Background slot track
                drawRoundRect(
                    color = trackColor.copy(alpha = 0.45f),
                    topLeft = Offset(left, padTop),
                    size = Size(barWidth, chartH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )

                val reachedGoal = summary.totalWaterMl >= goalMl
                val barBrush = Brush.verticalGradient(
                    colors = if (reachedGoal) {
                        listOf(WellnessEmerald, TealPrimary)
                    } else {
                        listOf(HydrationBlue, HydrationBlue.copy(alpha = 0.7f))
                    }
                )

                drawRoundRect(
                    brush = barBrush,
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        ChartDateAxis(summaries = summaries)
    }
}

@Composable
private fun ChartDateAxis(summaries: List<DailyHealthSummary>) {
    if (summaries.isEmpty()) return
    val labels = if (summaries.size <= 7) {
        summaries.map { DateUtils.formatShortDay(it.epochDay) }
    } else {
        listOf(
            DateUtils.formatMonthDay(summaries.first().epochDay),
            DateUtils.formatMonthDay(summaries[summaries.size / 2].epochDay),
            DateUtils.formatMonthDay(summaries.last().epochDay)
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        labels.forEach { label ->
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun BmiGaugeBar(
    bmi: Double,
    modifier: Modifier = Modifier
) {
    val clamped = ((bmi - 14.0) / 22.0).toFloat().coerceIn(0f, 1f)
    val animatedPos by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(500),
        label = "bmi_indicator"
    )
    val indicatorColor = MaterialTheme.colorScheme.onSurface

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp)
    ) {
        val barHeight = 8.dp.toPx()
        val barTop = (size.height - barHeight) / 2f
        val segments = listOf(
            0.20f to HydrationBlue,
            0.30f to WellnessEmerald,
            0.23f to ActivityAmber,
            0.27f to HeartRose
        )
        var startX = 0f
        segments.forEach { (fraction, color) ->
            val segW = size.width * fraction
            drawRoundRect(
                color = color,
                topLeft = Offset(startX, barTop),
                size = Size((segW - 3.dp.toPx()).coerceAtLeast(1f), barHeight),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            startX += segW
        }

        val cx = (animatedPos * size.width).coerceIn(8.dp.toPx(), size.width - 8.dp.toPx())
        drawCircle(
            color = indicatorColor,
            radius = 7.dp.toPx(),
            center = Offset(cx, size.height / 2f)
        )
        drawCircle(
            color = Color.White,
            radius = 3.dp.toPx(),
            center = Offset(cx, size.height / 2f)
        )
    }
}
