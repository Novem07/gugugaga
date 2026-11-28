package com.gugugaga.app.ui.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gugugaga.app.R
import com.gugugaga.app.core.common.DateUtils
import com.gugugaga.app.domain.model.ActivityLevel
import com.gugugaga.app.domain.model.AppLanguage
import com.gugugaga.app.domain.model.CaloriePlan
import com.gugugaga.app.domain.model.Gender
import com.gugugaga.app.domain.model.ThemeMode
import com.gugugaga.app.domain.model.UserProfile
import com.gugugaga.app.domain.model.WeightGoal
import com.gugugaga.app.ui.components.AppleIconBadge
import com.gugugaga.app.ui.components.BmiGaugeBar
import com.gugugaga.app.ui.components.CompanionAvatar
import com.gugugaga.app.ui.components.EditorialCard
import com.gugugaga.app.ui.components.SegmentedOptionRow
import com.gugugaga.app.ui.theme.LocalDataColors
import com.gugugaga.app.ui.theme.LocalStrings

@Composable
fun ProfileScreen(
    onOpenReminders: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.onScreenVisible()
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    ProfileScreenContent(
        uiState = uiState,
        previewCaloriePlan = viewModel::previewCaloriePlan,
        snackbarHostState = snackbarHostState,
        onOpenReminders = onOpenReminders,
        onUpdateLanguage = viewModel::updateLanguage,
        onUpdateThemeMode = viewModel::updateThemeMode,
        onSaveProfile = viewModel::saveProfile
    )
}

@Composable
internal fun ProfileScreenContent(
    uiState: ProfileUiState,
    previewCaloriePlan: (UserProfile) -> CaloriePlan,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onOpenReminders: () -> Unit = {},
    onUpdateLanguage: (AppLanguage) -> Unit = {},
    onUpdateThemeMode: (ThemeMode) -> Unit = {},
    onSaveProfile: (UserProfile) -> Unit = {}
) {
    val strings = LocalStrings.current
    val dataColors = LocalDataColors.current
    val isVi = strings.language == AppLanguage.VI

    var name by remember(uiState.profile.displayName) { mutableStateOf(uiState.profile.displayName) }
    var waterGoal by remember(uiState.profile.waterGoalMl) { mutableStateOf(uiState.profile.waterGoalMl.toString()) }
    var sleepGoal by remember(uiState.profile.sleepGoalHours) { mutableStateOf(uiState.profile.sleepGoalHours.toString()) }
    var stepsGoal by remember(uiState.profile.stepsGoal) { mutableStateOf(uiState.profile.stepsGoal.toString()) }
    var heightCm by remember(uiState.profile.heightCm) { mutableStateOf(uiState.profile.heightCm.toString()) }
    var weightKg by remember(uiState.profile.weightKg) { mutableStateOf(uiState.profile.weightKg.toString()) }
    var ageText by remember(uiState.profile.age) { mutableStateOf(uiState.profile.age.toString()) }
    var gender by remember(uiState.profile.gender) { mutableStateOf(uiState.profile.gender) }
    var activityLevel by remember(uiState.profile.activityLevel) { mutableStateOf(uiState.profile.activityLevel) }
    var weightGoal by remember(uiState.profile.weightGoal) { mutableStateOf(uiState.profile.weightGoal) }
    var targetWeightKg by remember(uiState.profile.targetWeightKg) { mutableStateOf(uiState.profile.targetWeightKg.toString()) }
    var weeklyRateKg by remember(uiState.profile.weeklyRateKg) { mutableStateOf(uiState.profile.weeklyRateKg) }
    var customCalText by remember(uiState.profile.customCalorieGoal) {
        mutableStateOf(uiState.profile.customCalorieGoal?.toString().orEmpty())
    }
    var showAnalyticsLog by remember { mutableStateOf(false) }

    val weeklyRates = remember { listOf(0.25, 0.5, 0.75) }

    val previewProfile = remember(
        name, waterGoal, sleepGoal, stepsGoal, heightCm, weightKg,
        ageText, gender, activityLevel, weightGoal, targetWeightKg, weeklyRateKg, customCalText,
        uiState.profile.themeMode, uiState.profile.language
    ) {
        UserProfile(
            displayName = name,
            waterGoalMl = waterGoal.toIntOrNull() ?: uiState.profile.waterGoalMl,
            sleepGoalHours = sleepGoal.toDoubleOrNull() ?: uiState.profile.sleepGoalHours,
            stepsGoal = stepsGoal.toIntOrNull() ?: uiState.profile.stepsGoal,
            heightCm = heightCm.toDoubleOrNull() ?: uiState.profile.heightCm,
            weightKg = weightKg.toDoubleOrNull() ?: uiState.profile.weightKg,
            age = ageText.toIntOrNull() ?: uiState.profile.age,
            gender = gender,
            activityLevel = activityLevel,
            weightGoal = weightGoal,
            targetWeightKg = targetWeightKg.toDoubleOrNull() ?: uiState.profile.targetWeightKg,
            weeklyRateKg = weeklyRateKg,
            customCalorieGoal = customCalText.trim().toIntOrNull()?.takeIf { it in 1000..5500 },
            themeMode = uiState.profile.themeMode,
            language = uiState.profile.language
        )
    }

    val previewPlan = remember(previewProfile) {
        previewCaloriePlan(previewProfile)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "title") {
                Text(
                    text = strings.profileTitle,
                    style = MaterialTheme.typography.headlineLarge
                )
            }

            item(key = "apple_account_hero") {
                EditorialCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CompanionAvatar(
                            drawableRes = R.drawable.cc_portrait,
                            contentDescription = "C.C.",
                            size = 64.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = previewProfile.displayName.ifBlank { "Gugugaga" },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${strings.weightGoalLabel(previewProfile.weightGoal)} · ${strings.weightSummaryFormat(previewProfile.weightKg, previewProfile.targetWeightKg)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = dataColors.positive.copy(alpha = 0.13f)
                            ) {
                                Text(
                                    text = if (isVi) "Nhân vật: C.C. (Code Geass)" else "Companion: C.C. (Code Geass)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = dataColors.positive,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            item(key = "reminders_shortcut") {
                EditorialCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenReminders
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AppleIconBadge(
                            icon = Icons.Rounded.NotificationsActive,
                            tint = dataColors.heart,
                            size = 34.dp,
                            iconSize = 18.dp,
                            cornerRadius = 10.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.remindersSectionTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = strings.remindersActiveFormat(uiState.activeRemindersCount),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item(key = "weight_control") {
                EditorialCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AppleIconBadge(
                                icon = Icons.Rounded.LocalFireDepartment,
                                tint = dataColors.steps,
                                size = 30.dp,
                                iconSize = 16.dp
                            )
                            Text(
                                text = strings.weightControlSection,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        SegmentedOptionRow(
                            options = WeightGoal.entries,
                            selected = weightGoal,
                            labelProvider = strings::weightGoalLabel,
                            onSelect = { weightGoal = it }
                        )

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    CalorieMetricItem(strings.bmrShort, "${previewPlan.bmr} kcal")
                                    CalorieMetricItem(strings.tdeeShort, "${previewPlan.tdee} kcal")
                                    CalorieMetricItem(
                                        strings.dailyTargetShort,
                                        "${previewPlan.dailyCalorieGoal} kcal",
                                        highlight = true
                                    )
                                }
                                Text(
                                    text = "${strings.proteinLabel} ${previewPlan.proteinGoalG}g · ${strings.carbsLabel} ${previewPlan.carbsGoalG}g · ${strings.fatLabel} ${previewPlan.fatGoalG}g",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                previewPlan.estimatedWeeksToGoal?.takeIf { it > 0 }?.let { weeks ->
                                    Text(
                                        text = strings.estWeeksFormat(weeks),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1.3f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = strings.genderTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                SegmentedOptionRow(
                                    options = Gender.entries,
                                    selected = gender,
                                    labelProvider = strings::genderLabel,
                                    onSelect = { gender = it }
                                )
                            }
                            OutlinedTextField(
                                value = ageText,
                                onValueChange = { ageText = it },
                                label = { Text(strings.ageLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(0.7f)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = strings.activityLevelTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            SegmentedOptionRow(
                                options = ActivityLevel.entries,
                                selected = activityLevel,
                                labelProvider = strings::activityLevelLabel,
                                onSelect = { activityLevel = it }
                            )
                        }

                        if (weightGoal != WeightGoal.MAINTAIN) {
                            OutlinedTextField(
                                value = targetWeightKg,
                                onValueChange = { targetWeightKg = it },
                                label = { Text(strings.targetWeightLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = strings.weeklyPaceTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                SegmentedOptionRow(
                                    options = weeklyRates,
                                    selected = weeklyRateKg,
                                    labelProvider = { "${it} kg" },
                                    onSelect = { weeklyRateKg = it }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = customCalText,
                            onValueChange = { customCalText = it },
                            label = { Text(strings.customCalorieLabel) },
                            placeholder = { Text(strings.customCalorieHint(previewPlan.dailyCalorieGoal)) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item(key = "lang_theme") {
                EditorialCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = strings.languageSection,
                                style = MaterialTheme.typography.titleMedium
                            )
                            SegmentedOptionRow(
                                options = AppLanguage.entries,
                                selected = uiState.profile.language,
                                labelProvider = { if (it == AppLanguage.VI) "Tiếng Việt" else "English" },
                                onSelect = onUpdateLanguage
                            )
                        }

                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = strings.appearanceSection,
                                style = MaterialTheme.typography.titleMedium
                            )
                            SegmentedOptionRow(
                                options = ThemeMode.entries,
                                selected = uiState.profile.themeMode,
                                labelProvider = strings::themeLabel,
                                onSelect = onUpdateThemeMode
                            )
                        }
                    }
                }
            }

            item(key = "body") {
                EditorialCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = strings.bodyMetricsSection,
                            style = MaterialTheme.typography.titleMedium
                        )

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(strings.displayNameLabel) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = heightCm,
                                onValueChange = { heightCm = it },
                                label = { Text(strings.heightLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = weightKg,
                                onValueChange = { weightKg = it },
                                label = { Text(strings.weightLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.liveBmiLabel(previewProfile.bmi),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = strings.bmiLabel(previewProfile.bmiCategory),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        BmiGaugeBar(bmi = previewProfile.bmi)
                    }
                }
            }

            item(key = "goals") {
                EditorialCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = strings.dailyGoalsSection,
                            style = MaterialTheme.typography.titleMedium
                        )

                        OutlinedTextField(
                            value = waterGoal,
                            onValueChange = { waterGoal = it },
                            label = { Text(strings.waterGoalLabel) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = sleepGoal,
                                onValueChange = { sleepGoal = it },
                                label = { Text(strings.sleepGoalLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = stepsGoal,
                                onValueChange = { stepsGoal = it },
                                label = { Text(strings.stepsGoalLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Button(
                            onClick = { onSaveProfile(previewProfile) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(strings.saveChanges, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }

            item(key = "analytics") {
                EditorialCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAnalyticsLog = !showAnalyticsLog }
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.analyticsTitle,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = strings.analyticsCaptured(uiState.recentAnalyticsEvents.size),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = if (showAnalyticsLog) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null
                            )
                        }

                        AnimatedVisibility(visible = showAnalyticsLog) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                uiState.recentAnalyticsEvents.take(10).forEach { event ->
                                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                                    Text(
                                        text = "${DateUtils.formatTime(event.timestampMillis)} · ${event.name}",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    if (event.params.isNotEmpty()) {
                                        Text(
                                            text = event.params.entries.joinToString { "${it.key}=${it.value}" },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalorieMetricItem(label: String, value: String, highlight: Boolean = false) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}
