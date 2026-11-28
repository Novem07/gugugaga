package com.gugugaga.app.ui.components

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
import androidx.compose.runtime.remember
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gugugaga.app.core.common.DateUtils
import com.gugugaga.app.domain.model.CalorieStatus
import com.gugugaga.app.domain.model.DailyHealthSummary
import com.gugugaga.app.domain.model.WeightGoal
import com.gugugaga.app.ui.theme.LocalDataColors
import com.gugugaga.app.ui.theme.LocalStrings
import kotlin.math.abs

@Composable
fun CalorieProgressRing(
    netKcal: Int,
    goalKcal: Int,
    status: CalorieStatus,
    weightGoal: WeightGoal,
    size: Dp = 120.dp,
    modifier: Modifier = Modifier
) {
    val rawProgress = if (goalKcal > 0) (netKcal.toFloat() / goalKcal.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "calorie_ring"
    )
    val dataColors = LocalDataColors.current
    val (startColor, endColor) = when {
        status == CalorieStatus.ON_TRACK -> dataColors.positive to Color(0xFF5CE1A8)
        weightGoal == WeightGoal.LOSE && status == CalorieStatus.OVER_TARGET -> dataColors.heart to Color(0xFFFF6961)
        status == CalorieStatus.OVER_TARGET -> dataColors.heart to dataColors.steps
        else -> dataColors.steps to dataColors.gold
    }
    val trackColor = startColor.copy(alpha = if (dataColors.isDark) 0.20f else 0.14f)
    val density = LocalDensity.current
    val strokePx = remember(density) { with(density) { 12.dp.toPx() } }
    val ringStroke = remember(strokePx) { Stroke(width = strokePx, cap = StrokeCap.Round) }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = ringStroke
            )

            if (animatedProgress > 0f) {
                drawArc(
                    brush = Brush.linearGradient(
                        colors = listOf(startColor, endColor)
                    ),
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = ringStroke
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "%,d".format(netKcal),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "/ %,d".format(goalKcal),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun HydrationProgressRing(
    currentMl: Int,
    goalMl: Int,
    size: Dp = 112.dp,
    modifier: Modifier = Modifier
) {
    val rawProgress = if (goalMl > 0) (currentMl.toFloat() / goalMl.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "hydration_ring"
    )
    val dataColors = LocalDataColors.current
    val activeColor = if (rawProgress >= 1f) dataColors.positive else dataColors.water
    val trackColor = activeColor.copy(alpha = if (dataColors.isDark) 0.22f else 0.14f)
    val density = LocalDensity.current
    val strokePx = remember(density) { with(density) { 11.dp.toPx() } }
    val ringStroke = remember(strokePx) { Stroke(width = strokePx, cap = StrokeCap.Round) }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = ringStroke
            )

            if (animatedProgress > 0f) {
                drawArc(
                    brush = Brush.linearGradient(
                        colors = listOf(activeColor, activeColor.copy(alpha = 0.72f))
                    ),
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = ringStroke
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${(rawProgress * 100).toInt()}%",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$currentMl ml",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun CalorieBarChart(
    summaries: List<DailyHealthSummary>,
    goalKcal: Int,
    weightGoal: WeightGoal,
    modifier: Modifier = Modifier
) {
    val maxVal = remember(summaries, goalKcal) {
        maxOf(
            (goalKcal * 1.15f).toInt(),
            summaries.maxOfOrNull { it.netCalories.coerceAtLeast(0) } ?: goalKcal,
            1000
        ).toFloat()
    }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val dataColors = LocalDataColors.current
    val goalLineColor = dataColors.positive.copy(alpha = 0.7f)
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f) }

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
        ) {
            if (summaries.isEmpty()) return@Canvas
            val padH = 6.dp.toPx()
            val padTop = 12.dp.toPx()
            val padBottom = 6.dp.toPx()
            val chartW = size.width - padH * 2
            val chartH = size.height - padTop - padBottom

            val goalY = padTop + chartH * (1f - (goalKcal / maxVal).coerceIn(0f, 1f))
            drawLine(
                color = goalLineColor,
                start = Offset(padH, goalY),
                end = Offset(size.width - padH, goalY),
                strokeWidth = 1.4.dp.toPx(),
                pathEffect = dashEffect
            )

            val slotWidth = chartW / summaries.size.coerceAtLeast(1)
            val barWidth = (slotWidth * 0.46f).coerceIn(6.dp.toPx(), 20.dp.toPx())
            val radius = CornerRadius(barWidth / 2f, barWidth / 2f)

            summaries.forEachIndexed { index, summary ->
                val net = summary.netCalories.coerceAtLeast(0)
                val left = padH + index * slotWidth + (slotWidth - barWidth) / 2f
                val ratio = (net / maxVal).coerceIn(0f, 1f)
                val barHeight = (ratio * chartH).coerceAtLeast(4.dp.toPx())
                val top = padTop + chartH - barHeight

                drawRoundRect(
                    color = trackColor.copy(alpha = 0.55f),
                    topLeft = Offset(left, padTop),
                    size = Size(barWidth, chartH),
                    cornerRadius = radius
                )

                val barColor = when {
                    net == 0 -> trackColor
                    weightGoal == WeightGoal.LOSE && net <= goalKcal + 100 -> dataColors.positive
                    weightGoal == WeightGoal.LOSE -> dataColors.heart
                    weightGoal == WeightGoal.GAIN && net >= goalKcal - 100 -> dataColors.positive
                    weightGoal == WeightGoal.GAIN -> dataColors.steps
                    abs(net - goalKcal) <= 200 -> dataColors.positive
                    else -> dataColors.steps
                }

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(barColor, barColor.copy(alpha = 0.78f)),
                        startY = top,
                        endY = padTop + chartH
                    ),
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = radius
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        ChartDateAxis(summaries = summaries)
    }
}

@Composable
fun WeightTrendChart(
    summaries: List<DailyHealthSummary>,
    targetWeightKg: Double,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val dataColors = LocalDataColors.current
    val points = remember(summaries) {
        summaries.mapIndexedNotNull { index, s -> s.latestWeightKg?.let { index to it } }
    }
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val surfaceColor = MaterialTheme.colorScheme.surface
    val lineColor = dataColors.positive
    val targetLineColor = dataColors.steps.copy(alpha = 0.8f)
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f) }

    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(145.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = strings.noWeightData,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val minW = remember(points, targetWeightKg) {
        (minOf(points.minOf { it.second }, targetWeightKg) - 1.5).coerceAtLeast(25.0)
    }
    val maxW = remember(points, targetWeightKg) {
        maxOf(points.maxOf { it.second }, targetWeightKg) + 1.5
    }
    val span = (maxW - minW).coerceAtLeast(2.0).toFloat()

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
        ) {
            val padH = 12.dp.toPx()
            val padV = 14.dp.toPx()
            val chartW = size.width - padH * 2
            val chartH = size.height - padV * 2

            for (i in 0..2) {
                val y = padV + (chartH / 2f) * i
                drawLine(
                    color = gridColor.copy(alpha = 0.7f),
                    start = Offset(padH, y),
                    end = Offset(size.width - padH, y),
                    strokeWidth = 0.8.dp.toPx(),
                    pathEffect = dashEffect
                )
            }

            val targetNorm = ((targetWeightKg - minW) / span).toFloat().coerceIn(0f, 1f)
            val targetY = padV + chartH - (targetNorm * chartH)
            drawLine(
                color = targetLineColor,
                start = Offset(padH, targetY),
                end = Offset(size.width - padH, targetY),
                strokeWidth = 1.4.dp.toPx(),
                pathEffect = dashEffect
            )

            val totalSlots = (summaries.size - 1).coerceAtLeast(1)
            val offsets = points.map { (idx, kg) ->
                val x = padH + (idx.toFloat() / totalSlots.toFloat()) * chartW
                val normalized = ((kg - minW) / span).toFloat().coerceIn(0f, 1f)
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
                        colors = listOf(lineColor.copy(alpha = 0.22f), Color.Transparent),
                        startY = padV,
                        endY = padV + chartH
                    )
                )

                drawPath(
                    path = strokePath,
                    color = lineColor,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            offsets.forEach { pt ->
                drawCircle(color = lineColor, radius = 4.5.dp.toPx(), center = pt)
                drawCircle(color = surfaceColor, radius = 2.2.dp.toPx(), center = pt)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        ChartDateAxis(summaries = summaries)
    }
}

@Composable
fun HeartRateLineChart(
    summaries: List<DailyHealthSummary>,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val dataColors = LocalDataColors.current
    val points = remember(summaries) {
        summaries.mapIndexedNotNull { index, s -> s.avgHeartRateBpm?.let { index to it } }
    }
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val surfaceColor = MaterialTheme.colorScheme.surface
    val lineColor = dataColors.heart
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f) }

    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(150.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = strings.noHeartRateData,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val minBpm = remember(points) { (points.minOf { it.second } - 8).coerceAtLeast(45) }
    val maxBpm = remember(points) { (points.maxOf { it.second } + 8).coerceAtMost(130) }
    val span = (maxBpm - minBpm).coerceAtLeast(10).toFloat()

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
        ) {
            val padH = 12.dp.toPx()
            val padV = 14.dp.toPx()
            val chartW = size.width - padH * 2
            val chartH = size.height - padV * 2

            for (i in 0..2) {
                val y = padV + (chartH / 2f) * i
                drawLine(
                    color = gridColor.copy(alpha = 0.7f),
                    start = Offset(padH, y),
                    end = Offset(size.width - padH, y),
                    strokeWidth = 0.8.dp.toPx(),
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
                        colors = listOf(lineColor.copy(alpha = 0.18f), Color.Transparent),
                        startY = padV,
                        endY = padV + chartH
                    )
                )

                drawPath(
                    path = strokePath,
                    color = lineColor,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            offsets.forEach { pt ->
                drawCircle(color = lineColor, radius = 4.5.dp.toPx(), center = pt)
                drawCircle(color = surfaceColor, radius = 2.2.dp.toPx(), center = pt)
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
    val maxVal = remember(summaries, goalMl) {
        maxOf(goalMl, summaries.maxOfOrNull { it.totalWaterMl } ?: goalMl, 500).toFloat()
    }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val dataColors = LocalDataColors.current
    val goalLineColor = dataColors.positive.copy(alpha = 0.65f)
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f) }

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
        ) {
            if (summaries.isEmpty()) return@Canvas
            val padH = 6.dp.toPx()
            val padTop = 12.dp.toPx()
            val padBottom = 6.dp.toPx()
            val chartW = size.width - padH * 2
            val chartH = size.height - padTop - padBottom

            val goalY = padTop + chartH * (1f - (goalMl / maxVal).coerceIn(0f, 1f))
            drawLine(
                color = goalLineColor,
                start = Offset(padH, goalY),
                end = Offset(size.width - padH, goalY),
                strokeWidth = 1.2.dp.toPx(),
                pathEffect = dashEffect
            )

            val slotWidth = chartW / summaries.size.coerceAtLeast(1)
            val barWidth = (slotWidth * 0.46f).coerceIn(6.dp.toPx(), 20.dp.toPx())
            val radius = CornerRadius(barWidth / 2f, barWidth / 2f)

            summaries.forEachIndexed { index, summary ->
                val left = padH + index * slotWidth + (slotWidth - barWidth) / 2f
                val ratio = (summary.totalWaterMl / maxVal).coerceIn(0f, 1f)
                val barHeight = (ratio * chartH).coerceAtLeast(4.dp.toPx())
                val top = padTop + chartH - barHeight

                drawRoundRect(
                    color = trackColor.copy(alpha = 0.55f),
                    topLeft = Offset(left, padTop),
                    size = Size(barWidth, chartH),
                    cornerRadius = radius
                )

                val color = if (summary.totalWaterMl >= goalMl) dataColors.positive else dataColors.water
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(color, color.copy(alpha = 0.78f)),
                        startY = top,
                        endY = padTop + chartH
                    ),
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = radius
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        ChartDateAxis(summaries = summaries)
    }
}

@Composable
private fun ChartDateAxis(summaries: List<DailyHealthSummary>) {
    val lang = LocalStrings.current.language
    if (summaries.isEmpty()) return
    val labels = remember(summaries, lang) {
        if (summaries.size <= 7) {
            summaries.map { DateUtils.formatShortDay(it.epochDay, lang) }
        } else {
            listOf(
                DateUtils.formatMonthDay(summaries.first().epochDay, lang),
                DateUtils.formatMonthDay(summaries[summaries.size / 2].epochDay, lang),
                DateUtils.formatMonthDay(summaries.last().epochDay, lang)
            )
        }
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
        animationSpec = tween(450),
        label = "bmi_indicator"
    )
    val indicatorColor = MaterialTheme.colorScheme.onSurface
    val surfaceColor = MaterialTheme.colorScheme.surface
    val dataColors = LocalDataColors.current

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp)
    ) {
        val barHeight = 7.dp.toPx()
        val barTop = (size.height - barHeight) / 2f
        val segments = listOf(
            0.20f to dataColors.water,
            0.30f to dataColors.positive,
            0.23f to dataColors.steps,
            0.27f to dataColors.heart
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
        drawCircle(color = indicatorColor, radius = 7.dp.toPx(), center = Offset(cx, size.height / 2f))
        drawCircle(color = surfaceColor, radius = 3.dp.toPx(), center = Offset(cx, size.height / 2f))
    }
}
