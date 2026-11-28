package com.gugugaga.app.ui.home

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gugugaga.app.core.common.DateUtils
import com.gugugaga.app.domain.model.CalorieDayProgress
import com.gugugaga.app.domain.model.HealthInsight
import com.gugugaga.app.domain.model.VitalLog
import com.gugugaga.app.domain.model.VitalType
import com.gugugaga.app.domain.model.WeightGoal
import com.gugugaga.app.domain.model.WellnessScore
import com.gugugaga.app.ui.components.CalorieProgressRing
import com.gugugaga.app.ui.components.EditorialCard
import com.gugugaga.app.ui.components.EmptyStateCard
import com.gugugaga.app.ui.components.HydrationProgressRing
import com.gugugaga.app.ui.components.SegmentedOptionRow
import com.gugugaga.app.ui.components.wellnessLevelColor
import com.gugugaga.app.ui.theme.LocalDataColors
import com.gugugaga.app.ui.theme.LocalStrings
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    onOpenReminders: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = LocalStrings.current
    val snackbarHostState = remember { SnackbarHostState() }
    var sheetVitalType by remember { mutableStateOf<VitalType?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = viewModel::onStepPermissionResult
    )

    LaunchedEffect(Unit) {
        viewModel.onScreenVisible()
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is HomeUiEvent.ShowMessage -> {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = if (event.canUndo) strings.undo else null,
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed && event.canUndo) {
                        viewModel.undoDelete()
                    }
                }
            }
        }
    }

    HomeScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onOpenReminders = onOpenReminders,
        onSelectWeightGoal = viewModel::selectWeightGoal,
        onQuickAddWater = viewModel::quickAddWater,
        onStartSleep = viewModel::startSleep,
        onWakeUp = viewModel::finishSleep,
        onCancelSleep = viewModel::cancelSleep,
        onRequestStepPermission = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
            }
        },
        onOpenLogSheet = { sheetVitalType = it },
        onDeleteLog = viewModel::deleteLog
    )

    sheetVitalType?.let { type ->
        LogVitalSheet(
            initialType = type,
            currentWeightKg = uiState.profile.weightKg,
            onDismiss = { sheetVitalType = null },
            onConfirm = { selectedType, value, note, proteinG, carbsG, fatG, mealSlot ->
                viewModel.logVital(
                    type = selectedType,
                    value = value,
                    note = note,
                    proteinG = proteinG,
                    carbsG = carbsG,
                    fatG = fatG,
                    mealSlot = mealSlot
                )
            }
        )
    }
}

@Composable
internal fun HomeScreenContent(
    uiState: HomeUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onOpenReminders: () -> Unit = {},
    onSelectWeightGoal: (WeightGoal) -> Unit = {},
    onQuickAddWater: (Int) -> Unit = {},
    onStartSleep: () -> Unit = {},
    onWakeUp: () -> Unit = {},
    onCancelSleep: () -> Unit = {},
    onRequestStepPermission: () -> Unit = {},
    onOpenLogSheet: (VitalType) -> Unit = {},
    onDeleteLog: (VitalLog) -> Unit = {}
) {
    val strings = LocalStrings.current

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onOpenLogSheet(VitalType.MEAL) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp),
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = strings.logVitalTitle)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                EditorialHeader(
                    userName = uiState.profile.displayName,
                    dateLabel = uiState.todayDateLabel,
                    activeRemindersCount = uiState.activeRemindersCount,
                    onOpenReminders = onOpenReminders
                )
            }

            item(key = "calorie_control") {
                CalorieTrackerCard(
                    progress = uiState.calorieProgress,
                    weightGoal = uiState.profile.weightGoal,
                    currentWeightKg = uiState.profile.weightKg,
                    targetWeightKg = uiState.profile.targetWeightKg,
                    onSelectWeightGoal = onSelectWeightGoal,
                    onLogMeal = { onOpenLogSheet(VitalType.MEAL) },
                    onLogExercise = { onOpenLogSheet(VitalType.EXERCISE) },
                    onLogWeight = { onOpenLogSheet(VitalType.WEIGHT) }
                )
            }

            item(key = "readiness") {
                ReadinessSummaryCard(
                    score = uiState.wellnessScore,
                    insight = uiState.insight
                )
            }

            item(key = "hydration") {
                HydrationCard(
                    currentMl = uiState.summary.totalWaterMl,
                    goalMl = uiState.profile.waterGoalMl,
                    onQuickAdd = onQuickAddWater
                )
            }

            item(key = "sleep_tracker") {
                SleepTrackerCard(
                    loggedSleepHours = uiState.summary.sleepHours,
                    sleepGoalHours = uiState.profile.sleepGoalHours,
                    activeSleepStartMillis = uiState.activeSleepStartMillis,
                    onStartSleep = onStartSleep,
                    onWakeUp = onWakeUp,
                    onCancelSleep = onCancelSleep,
                    onManualEntry = { onOpenLogSheet(VitalType.SLEEP) }
                )
            }

            item(key = "steps_card") {
                StepsLiveCard(
                    steps = uiState.summary.totalSteps,
                    goal = uiState.profile.stepsGoal,
                    hasSensor = uiState.hasHardwareStepSensor,
                    isAuthorized = uiState.isStepSensorAuthorized,
                    onRequestPermission = onRequestStepPermission,
                    onManualLog = { onOpenLogSheet(VitalType.STEPS) }
                )
            }

            item(key = "heart_bmi_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CompactVitalTile(
                        title = strings.heartRate,
                        value = uiState.summary.latestHeartRateBpm?.let { "$it bpm" } ?: "—",
                        subtitle = when (uiState.summary.latestHeartRateBpm) {
                            null -> strings.tapToLog
                            in 55..85 -> strings.heartRateRestingNormal
                            else -> strings.heartRateCheckTrend
                        },
                        dotColor = LocalDataColors.current.heart,
                        onClick = { onOpenLogSheet(VitalType.HEART_RATE) },
                        modifier = Modifier.weight(1f)
                    )

                    CompactVitalTile(
                        title = strings.bmiTitle,
                        value = if (uiState.profile.bmi > 0) "${uiState.profile.bmi}" else "—",
                        subtitle = "${strings.bmiLabel(uiState.profile.bmiCategory)} · ${"%.1f".format(uiState.profile.weightKg)} kg",
                        dotColor = LocalDataColors.current.positive,
                        onClick = { onOpenLogSheet(VitalType.WEIGHT) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item(key = "logs_title") {
                Text(
                    text = strings.recentLogs,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                )
            }

            if (uiState.todayLogs.isEmpty()) {
                item(key = "empty_logs") {
                    EmptyStateCard(
                        title = strings.recentLogs,
                        subtitle = strings.noLogsToday,
                        icon = Icons.Rounded.Favorite
                    )
                }
            } else {
                item(key = "logs_card") {
                    EditorialCard(modifier = Modifier.fillMaxWidth()) {
                        uiState.todayLogs.forEachIndexed { idx, log ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant
                                )
                            }
                            VitalLogRow(
                                log = log,
                                onDelete = { onDeleteLog(log) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialHeader(
    userName: String,
    dateLabel: String,
    activeRemindersCount: Int,
    onOpenReminders: () -> Unit
) {
    val strings = LocalStrings.current
    val greeting = when (DateUtils.currentHourOfDay()) {
        in 5..11 -> strings.greetingMorning
        in 12..17 -> strings.greetingAfternoon
        else -> strings.greetingEvening
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "$greeting, $userName",
                style = MaterialTheme.typography.headlineLarge
            )
        }

        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenReminders),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = strings.remindersTitle,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "$activeRemindersCount",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun CalorieTrackerCard(
    progress: CalorieDayProgress,
    weightGoal: WeightGoal,
    currentWeightKg: Double,
    targetWeightKg: Double,
    onSelectWeightGoal: (WeightGoal) -> Unit,
    onLogMeal: () -> Unit,
    onLogExercise: () -> Unit,
    onLogWeight: () -> Unit
) {
    val strings = LocalStrings.current
    val dataColors = LocalDataColors.current

    val statusText = when {
        abs(progress.remainingKcal) <= 50 -> strings.caloriesGoalReached
        progress.remainingKcal > 0 -> strings.caloriesRemainingFormat(progress.remainingKcal)
        else -> strings.caloriesOverFormat(abs(progress.remainingKcal))
    }

    EditorialCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = dataColors.steps,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = strings.caloriesTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = strings.weightSummaryFormat(currentWeightKg, targetWeightKg),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            SegmentedOptionRow(
                options = WeightGoal.entries,
                selected = weightGoal,
                labelProvider = strings::weightGoalLabel,
                onSelect = onSelectWeightGoal
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                CalorieProgressRing(
                    netKcal = progress.netKcal.coerceAtLeast(0),
                    goalKcal = progress.plan.dailyCalorieGoal,
                    status = progress.status,
                    weightGoal = weightGoal,
                    size = 112.dp
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CalorieMiniStat(strings.caloriesInLabel, "${progress.consumedKcal}", dataColors.positive)
                        CalorieMiniStat(strings.caloriesBurnedLabel, "-${progress.burnedKcal}", dataColors.heart)
                        CalorieMiniStat(strings.caloriesNetLabel, "${progress.netKcal}", MaterialTheme.colorScheme.onSurface)
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    MacroProgressLine(
                        label = strings.proteinLabel,
                        current = progress.proteinG,
                        goal = progress.plan.proteinGoalG,
                        color = dataColors.positive
                    )
                    MacroProgressLine(
                        label = strings.carbsLabel,
                        current = progress.carbsG,
                        goal = progress.plan.carbsGoalG,
                        color = dataColors.steps
                    )
                    MacroProgressLine(
                        label = strings.fatLabel,
                        current = progress.fatG,
                        goal = progress.plan.fatGoalG,
                        color = dataColors.sleep
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onLogMeal,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Text(strings.logMealShort, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onLogExercise,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Text(strings.logExerciseShort, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onLogWeight,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Text(strings.logWeightShort, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun CalorieMiniStat(label: String, value: String, valueColor: Color) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = valueColor
        )
    }
}

@Composable
private fun MacroProgressLine(label: String, current: Int, goal: Int, color: Color) {
    val ratio = if (goal > 0) (current.toFloat() / goal.toFloat()).coerceIn(0f, 1f) else 0f
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${current}g / ${goal}g",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        LinearProgressIndicator(
            progress = { ratio },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
private fun ReadinessSummaryCard(
    score: WellnessScore,
    insight: HealthInsight
) {
    val strings = LocalStrings.current
    val dataColors = LocalDataColors.current
    val levelColor = wellnessLevelColor(score.level)

    EditorialCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.dailyOverview,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${score.overall}",
                            style = MaterialTheme.typography.displaySmall
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.scoreOutOf100,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(levelColor)
                        )
                        Text(
                            text = strings.wellnessLabel(score.level),
                            style = MaterialTheme.typography.labelLarge,
                            color = levelColor
                        )
                    }
                }

                Column(
                    modifier = Modifier.width(126.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniScoreBar(strings.vitalShortChip(VitalType.WATER), score.hydrationScore, dataColors.water)
                    MiniScoreBar(strings.vitalShortChip(VitalType.SLEEP), score.sleepScore, dataColors.sleep)
                    MiniScoreBar(strings.vitalShortChip(VitalType.HEART_RATE), score.heartRateScore, dataColors.heart)
                    MiniScoreBar(strings.vitalShortChip(VitalType.STEPS), score.activityScore, dataColors.steps)
                }
            }

            if (insight.message.isNotBlank()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = insight.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = insight.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniScoreBar(label: String, score: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$score%",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        LinearProgressIndicator(
            progress = { (score / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
private fun HydrationCard(
    currentMl: Int,
    goalMl: Int,
    onQuickAdd: (Int) -> Unit
) {
    val strings = LocalStrings.current
    val remaining = (goalMl - currentMl).coerceAtLeast(0)

    EditorialCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = strings.hydrationTitle,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = if (remaining == 0) strings.waterGoalReached else strings.waterRemaining(remaining),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onQuickAdd(250) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("+250 ml", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = { onQuickAdd(500) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("+500 ml", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            HydrationProgressRing(
                currentMl = currentMl,
                goalMl = goalMl,
                size = 104.dp
            )
        }
    }
}

@Composable
private fun SleepTrackerCard(
    loggedSleepHours: Double,
    sleepGoalHours: Double,
    activeSleepStartMillis: Long?,
    onStartSleep: () -> Unit,
    onWakeUp: () -> Unit,
    onCancelSleep: () -> Unit,
    onManualEntry: () -> Unit
) {
    val strings = LocalStrings.current
    val sleepColor = LocalDataColors.current.sleep
    val isSleeping = activeSleepStartMillis != null

    var nowMillis by remember(activeSleepStartMillis) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(activeSleepStartMillis) {
        if (activeSleepStartMillis != null) {
            while (true) {
                nowMillis = System.currentTimeMillis()
                delay(1_000L)
            }
        }
    }

    EditorialCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (isSleeping) sleepColor.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isSleeping) Icons.Rounded.Bedtime else Icons.Rounded.WbSunny,
                        contentDescription = null,
                        tint = sleepColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = strings.sleepTitle,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Text(
                    text = if (loggedSleepHours > 0) {
                        "${"%.1f".format(loggedSleepHours)} ${strings.hoursUnit} · ${strings.sleepGoalFormat(sleepGoalHours)}"
                    } else {
                        strings.sleepGoalFormat(sleepGoalHours)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (activeSleepStartMillis != null) {
                val elapsed = (nowMillis - activeSleepStartMillis).coerceAtLeast(0L)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = strings.sleepTrackingActive(DateUtils.formatTime(activeSleepStartMillis)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = sleepColor
                    )
                    Text(
                        text = DateUtils.formatElapsedDuration(elapsed, strings.language),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onWakeUp,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = sleepColor,
                            contentColor = Color.White
                        )
                    ) {
                        Text(strings.sleepWakeUpBtn)
                    }
                    TextButton(onClick = onCancelSleep) {
                        Text(
                            text = strings.sleepCancelBtn,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onStartSleep,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bedtime,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.sleepStartBtn)
                    }

                    OutlinedButton(
                        onClick = onManualEntry,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(strings.sleepManualBtn)
                    }
                }
            }
        }
    }
}

@Composable
private fun StepsLiveCard(
    steps: Int,
    goal: Int,
    hasSensor: Boolean,
    isAuthorized: Boolean,
    onRequestPermission: () -> Unit,
    onManualLog: () -> Unit
) {
    val strings = LocalStrings.current
    val dataColors = LocalDataColors.current
    val progress = if (goal > 0) (steps.toFloat() / goal.toFloat()).coerceIn(0f, 1f) else 0f

    EditorialCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onManualLog
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                        contentDescription = null,
                        tint = dataColors.steps,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = strings.stepsTitle,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                if (hasSensor && !isAuthorized && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    OutlinedButton(
                        onClick = onRequestPermission,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sensors,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.stepsEnableSensor, style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (hasSensor && isAuthorized) dataColors.positive
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                        )
                        Text(
                            text = if (hasSensor && isAuthorized) strings.stepsSensorActive else strings.stepsManualMode,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "%,d".format(steps),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = strings.stepsGoalFormat(goal),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (progress >= 1f) dataColors.positive else dataColors.steps,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun CompactVitalTile(
    title: String,
    value: String,
    subtitle: String,
    dotColor: Color,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    EditorialCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun VitalLogRow(
    log: VitalLog,
    onDelete: () -> Unit
) {
    val strings = LocalStrings.current
    val dataColors = LocalDataColors.current
    val (icon, tint) = when (log.type) {
        VitalType.WATER -> Icons.Rounded.WaterDrop to dataColors.water
        VitalType.HEART_RATE -> Icons.Rounded.Favorite to dataColors.heart
        VitalType.SLEEP -> Icons.Rounded.Bedtime to dataColors.sleep
        VitalType.STEPS -> Icons.AutoMirrored.Rounded.DirectionsWalk to dataColors.steps
        VitalType.MEAL -> Icons.Rounded.Restaurant to dataColors.positive
        VitalType.EXERCISE -> Icons.Rounded.FitnessCenter to dataColors.heart
        VitalType.WEIGHT -> Icons.Rounded.MonitorWeight to dataColors.sleep
    }

    val unit = strings.vitalUnit(log.type)
    val formattedValue = when (log.type) {
        VitalType.SLEEP, VitalType.WEIGHT -> "${"%.1f".format(log.value)} $unit"
        VitalType.EXERCISE -> "-${log.value.roundToInt()} $unit"
        VitalType.MEAL -> "+${log.value.roundToInt()} $unit"
        else -> "${log.value.roundToInt()} $unit"
    }

    val detailParts = buildList {
        add(DateUtils.formatTime(log.timestampMillis))
        log.mealSlot?.let { add(strings.mealSlotLabel(it)) }
        if (log.note.isNotBlank()) add(log.note)
        if (log.type == VitalType.MEAL && (log.proteinG > 0 || log.carbsG > 0 || log.fatG > 0)) {
            add("P${log.proteinG}·C${log.carbsG}·F${log.fatG}")
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(17.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${strings.vitalTypeLabel(log.type)} · $formattedValue",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = detailParts.joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }

        IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Delete",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
