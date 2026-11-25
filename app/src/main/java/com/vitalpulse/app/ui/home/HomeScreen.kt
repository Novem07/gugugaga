package com.vitalpulse.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vitalpulse.app.R
import com.vitalpulse.app.core.common.DateUtils
import com.vitalpulse.app.domain.model.HealthInsight
import com.vitalpulse.app.domain.model.VitalLog
import com.vitalpulse.app.domain.model.VitalType
import com.vitalpulse.app.domain.model.WellnessScore
import com.vitalpulse.app.ui.components.EmptyStateCard
import com.vitalpulse.app.ui.components.HydrationProgressRing
import com.vitalpulse.app.ui.components.wellnessLevelColor
import com.vitalpulse.app.ui.components.wellnessLevelLabel
import com.vitalpulse.app.ui.theme.ActivityAmber
import com.vitalpulse.app.ui.theme.HeartRose
import com.vitalpulse.app.ui.theme.HydrationBlue
import com.vitalpulse.app.ui.theme.SleepIndigo
import com.vitalpulse.app.ui.theme.TealPrimary
import com.vitalpulse.app.ui.theme.WellnessEmerald
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var sheetVitalType by remember { mutableStateOf<VitalType?>(null) }

    LaunchedEffect(Unit) {
        viewModel.onScreenVisible()
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is HomeUiEvent.ShowMessage -> {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = if (event.canUndo) "Undo" else null,
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed && event.canUndo) {
                        viewModel.undoDelete()
                    }
                }
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { sheetVitalType = VitalType.HEART_RATE },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.log_vital))
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                DashboardHeader(
                    userName = uiState.profile.displayName,
                    dateLabel = uiState.todayDateLabel,
                    score = uiState.wellnessScore
                )
            }

            item {
                AiCoachInsightCard(insight = uiState.insight)
            }

            item {
                HydrationHeroCard(
                    currentMl = uiState.summary.totalWaterMl,
                    goalMl = uiState.profile.waterGoalMl,
                    onQuickAdd = viewModel::quickAddWater
                )
            }

            item {
                MetricsGridSection(
                    heartRateBpm = uiState.summary.latestHeartRateBpm,
                    sleepHours = uiState.summary.sleepHours,
                    sleepGoal = uiState.profile.sleepGoalHours,
                    steps = uiState.summary.totalSteps,
                    stepsGoal = uiState.profile.stepsGoal,
                    bmi = uiState.profile.bmi,
                    bmiCategory = uiState.profile.bmiCategory.label,
                    onMetricClick = { sheetVitalType = it }
                )
            }

            item {
                Text(
                    text = stringResource(R.string.recent_logs),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (uiState.todayLogs.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Ready to track",
                        subtitle = stringResource(R.string.no_logs_today),
                        icon = Icons.Rounded.Favorite
                    )
                }
            } else {
                items(items = uiState.todayLogs, key = { it.id }) { log ->
                    VitalLogItemCard(
                        log = log,
                        onDelete = { viewModel.deleteLog(log) }
                    )
                }
            }
        }
    }

    sheetVitalType?.let { type ->
        LogVitalSheet(
            initialType = type,
            onDismiss = { sheetVitalType = null },
            onConfirm = { selectedType, value, note ->
                viewModel.logVital(selectedType, value, note)
            }
        )
    }
}

@Composable
private fun DashboardHeader(
    userName: String,
    dateLabel: String,
    score: WellnessScore
) {
    val greeting = when (DateUtils.currentHourOfDay()) {
        in 5..11 -> stringResource(R.string.greeting_morning)
        in 12..17 -> stringResource(R.string.greeting_afternoon)
        else -> stringResource(R.string.greeting_evening)
    }
    val scoreColor = wellnessLevelColor(score.level)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$greeting, $userName",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = scoreColor.copy(alpha = 0.14f)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${score.overall}",
                    style = MaterialTheme.typography.titleLarge,
                    color = scoreColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = wellnessLevelLabel(score.level),
                    style = MaterialTheme.typography.labelMedium,
                    color = scoreColor
                )
            }
        }
    }
}

@Composable
private fun AiCoachInsightCard(insight: HealthInsight) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(TealPrimary, Color(0xFF0F766E))
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFCCFBF1),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.smart_coach_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFCCFBF1)
                    )
                }
                Text(
                    text = insight.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Text(
                    text = insight.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
private fun HydrationHeroCard(
    currentMl: Int,
    goalMl: Int,
    onQuickAdd: (Int) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = null,
                        tint = HydrationBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.hydration_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                val remaining = (goalMl - currentMl).coerceAtLeast(0)
                Text(
                    text = if (remaining == 0) "Daily goal reached!" else "$remaining ml left today",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = { onQuickAdd(250) },
                        label = { Text("+250 ml") }
                    )
                    AssistChip(
                        onClick = { onQuickAdd(500) },
                        label = { Text("+500 ml") }
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            HydrationProgressRing(
                currentMl = currentMl,
                goalMl = goalMl,
                size = 122.dp
            )
        }
    }
}

@Composable
private fun MetricsGridSection(
    heartRateBpm: Int?,
    sleepHours: Double,
    sleepGoal: Double,
    steps: Int,
    stepsGoal: Int,
    bmi: Double,
    bmiCategory: String,
    onMetricClick: (VitalType) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricTile(
                title = stringResource(R.string.heart_rate),
                value = heartRateBpm?.let { "$it bpm" } ?: "-- bpm",
                subtitle = when (heartRateBpm) {
                    null -> "Tap to log"
                    in 55..85 -> "Resting Normal"
                    else -> "Check trend"
                },
                icon = Icons.Rounded.Favorite,
                accentColor = HeartRose,
                onClick = { onMetricClick(VitalType.HEART_RATE) },
                modifier = Modifier.weight(1f)
            )

            MetricTile(
                title = stringResource(R.string.sleep),
                value = if (sleepHours > 0) "${"%.1f".format(sleepHours)} hrs" else "-- hrs",
                subtitle = "Goal ${"%.1f".format(sleepGoal)} hrs",
                icon = Icons.Rounded.Bedtime,
                accentColor = SleepIndigo,
                onClick = { onMetricClick(VitalType.SLEEP) },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricTile(
                title = stringResource(R.string.steps),
                value = "%,d".format(steps),
                subtitle = "Goal %,d".format(stepsGoal),
                icon = Icons.Rounded.DirectionsWalk,
                accentColor = ActivityAmber,
                onClick = { onMetricClick(VitalType.STEPS) },
                modifier = Modifier.weight(1f)
            )

            MetricTile(
                title = stringResource(R.string.bmi),
                value = if (bmi > 0) "$bmi" else "--",
                subtitle = bmiCategory,
                icon = Icons.Rounded.MonitorWeight,
                accentColor = WellnessEmerald,
                onClick = null,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = accentColor
            )
        }
    }
}

@Composable
private fun VitalLogItemCard(
    log: VitalLog,
    onDelete: () -> Unit
) {
    val (icon, tint, label) = when (log.type) {
        VitalType.WATER -> Triple(Icons.Rounded.WaterDrop, HydrationBlue, "Hydration")
        VitalType.HEART_RATE -> Triple(Icons.Rounded.Favorite, HeartRose, "Heart Rate")
        VitalType.SLEEP -> Triple(Icons.Rounded.Bedtime, SleepIndigo, "Sleep")
        VitalType.STEPS -> Triple(Icons.Rounded.DirectionsWalk, ActivityAmber, "Steps")
        VitalType.MEAL -> Triple(Icons.Rounded.Restaurant, WellnessEmerald, "Nutrition")
    }

    val formattedValue = if (log.type == VitalType.SLEEP) {
        "${"%.1f".format(log.value)} ${log.unit}"
    } else {
        "${log.value.roundToInt()} ${log.unit}"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$label · $formattedValue",
                    style = MaterialTheme.typography.titleMedium
                )
                val subtitle = buildString {
                    append(DateUtils.formatTime(log.timestampMillis))
                    if (log.note.isNotBlank()) append(" · ${log.note}")
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete log",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
