package com.gugugaga.app.ui.trends

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gugugaga.app.ui.components.CalorieBarChart
import com.gugugaga.app.ui.components.EditorialCard
import com.gugugaga.app.ui.components.HeartRateLineChart
import com.gugugaga.app.ui.components.HydrationBarChart
import com.gugugaga.app.ui.components.SegmentedOptionRow
import com.gugugaga.app.ui.components.WeightTrendChart
import com.gugugaga.app.ui.theme.LocalDataColors
import com.gugugaga.app.ui.theme.LocalStrings

@Composable
fun TrendsScreen(
    viewModel: TrendsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onScreenVisible()
    }

    TrendsScreenContent(
        uiState = uiState,
        onSelectRange = viewModel::selectRange
    )
}

@Composable
internal fun TrendsScreenContent(
    uiState: TrendsUiState,
    onSelectRange: (TrendRange) -> Unit = {}
) {
    val strings = LocalStrings.current
    val dataColors = LocalDataColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header") {
            Text(
                text = strings.trendsTitle,
                style = MaterialTheme.typography.headlineLarge
            )
            Spacer(modifier = Modifier.height(12.dp))
            SegmentedOptionRow(
                options = TrendRange.entries,
                selected = uiState.selectedRange,
                labelProvider = { it.label(strings.language) },
                onSelect = onSelectRange
            )
        }

        item(key = "stats") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryStatCard(
                    label = strings.avgCalories,
                    value = if (uiState.avgNetCalories > 0) "%,d".format(uiState.avgNetCalories) else "—",
                    unit = "kcal",
                    accent = dataColors.steps,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    label = strings.avgWater,
                    value = "${uiState.avgWaterMl}",
                    unit = "ml",
                    accent = dataColors.water,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryStatCard(
                    label = strings.avgBpm,
                    value = uiState.avgHeartRateBpm?.let { "$it" } ?: "—",
                    unit = "bpm",
                    accent = dataColors.heart,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    label = strings.avgSleep,
                    value = "${"%.1f".format(uiState.avgSleepHours)}",
                    unit = strings.hoursUnit,
                    accent = dataColors.sleep,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item(key = "calorie_chart") {
            ChartContainerCard(
                title = strings.calorieTrendTitle,
                subtitle = strings.calorieTrendSub(uiState.calorieGoalKcal)
            ) {
                CalorieBarChart(
                    summaries = uiState.summaries,
                    goalKcal = uiState.calorieGoalKcal,
                    weightGoal = uiState.weightGoal
                )
            }
        }

        item(key = "weight_chart") {
            ChartContainerCard(
                title = strings.weightTrendTitle,
                subtitle = strings.weightTrendSub(uiState.targetWeightKg)
            ) {
                WeightTrendChart(
                    summaries = uiState.summaries,
                    targetWeightKg = uiState.targetWeightKg
                )
            }
        }

        item(key = "hr_chart") {
            ChartContainerCard(
                title = strings.heartRateTrendTitle,
                subtitle = strings.heartRateTrendSub
            ) {
                HeartRateLineChart(summaries = uiState.summaries)
            }
        }

        item(key = "water_chart") {
            ChartContainerCard(
                title = strings.hydrationTrendTitle,
                subtitle = strings.hydrationTrendSub(uiState.waterGoalMl)
            ) {
                HydrationBarChart(
                    summaries = uiState.summaries,
                    goalMl = uiState.waterGoalMl
                )
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    label: String,
    value: String,
    unit: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    EditorialCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium,
                    color = accent,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = unit,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun ChartContainerCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    EditorialCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            content()
        }
    }
}
