package com.vitalpulse.app.ui.profile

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
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import com.vitalpulse.app.core.common.DateUtils
import com.vitalpulse.app.domain.model.AppLanguage
import com.vitalpulse.app.domain.model.ThemeMode
import com.vitalpulse.app.domain.model.UserProfile
import com.vitalpulse.app.ui.components.BmiGaugeBar
import com.vitalpulse.app.ui.components.EditorialCard
import com.vitalpulse.app.ui.components.SegmentedOptionRow
import com.vitalpulse.app.ui.theme.LocalStrings

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = LocalStrings.current
    val snackbarHostState = remember { SnackbarHostState() }

    var name by remember(uiState.profile.displayName) { mutableStateOf(uiState.profile.displayName) }
    var waterGoal by remember(uiState.profile.waterGoalMl) { mutableStateOf(uiState.profile.waterGoalMl.toString()) }
    var sleepGoal by remember(uiState.profile.sleepGoalHours) { mutableStateOf(uiState.profile.sleepGoalHours.toString()) }
    var stepsGoal by remember(uiState.profile.stepsGoal) { mutableStateOf(uiState.profile.stepsGoal.toString()) }
    var heightCm by remember(uiState.profile.heightCm) { mutableStateOf(uiState.profile.heightCm.toString()) }
    var weightKg by remember(uiState.profile.weightKg) { mutableStateOf(uiState.profile.weightKg.toString()) }
    var showAnalyticsLog by remember { mutableStateOf(false) }

    val previewProfile = remember(
        name, waterGoal, sleepGoal, stepsGoal, heightCm, weightKg,
        uiState.profile.themeMode, uiState.profile.language
    ) {
        UserProfile(
            displayName = name,
            waterGoalMl = waterGoal.toIntOrNull() ?: uiState.profile.waterGoalMl,
            sleepGoalHours = sleepGoal.toDoubleOrNull() ?: uiState.profile.sleepGoalHours,
            stepsGoal = stepsGoal.toIntOrNull() ?: uiState.profile.stepsGoal,
            heightCm = heightCm.toDoubleOrNull() ?: uiState.profile.heightCm,
            weightKg = weightKg.toDoubleOrNull() ?: uiState.profile.weightKg,
            themeMode = uiState.profile.themeMode,
            language = uiState.profile.language
        )
    }

    LaunchedEffect(Unit) {
        viewModel.onScreenVisible()
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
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
                                onSelect = viewModel::updateLanguage
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = strings.appearanceSection,
                                style = MaterialTheme.typography.titleMedium
                            )
                            SegmentedOptionRow(
                                options = ThemeMode.entries,
                                selected = uiState.profile.themeMode,
                                labelProvider = strings::themeLabel,
                                onSelect = viewModel::updateThemeMode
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
                            shape = RoundedCornerShape(12.dp),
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
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = weightKg,
                                onValueChange = { weightKg = it },
                                label = { Text(strings.weightLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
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
                            shape = RoundedCornerShape(12.dp),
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
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = stepsGoal,
                                onValueChange = { stepsGoal = it },
                                label = { Text(strings.stepsGoalLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Button(
                            onClick = { viewModel.saveProfile(previewProfile) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.saveChanges)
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
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
