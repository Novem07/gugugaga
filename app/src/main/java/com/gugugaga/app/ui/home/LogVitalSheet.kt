package com.gugugaga.app.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gugugaga.app.domain.model.AppLanguage
import com.gugugaga.app.domain.model.MealSlot
import com.gugugaga.app.domain.model.VitalType
import com.gugugaga.app.ui.components.SegmentedOptionRow
import com.gugugaga.app.ui.theme.AppStrings
import com.gugugaga.app.ui.theme.LocalStrings

private data class QuickCaloriePreset(
    val labelVi: String,
    val labelEn: String,
    val kcal: Int,
    val proteinG: Int = 0,
    val carbsG: Int = 0,
    val fatG: Int = 0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogVitalSheet(
    initialType: VitalType,
    currentWeightKg: Double = 63.0,
    onDismiss: () -> Unit,
    onConfirm: (
        type: VitalType,
        value: Double,
        note: String,
        proteinG: Int,
        carbsG: Int,
        fatG: Int,
        mealSlot: MealSlot?
    ) -> Unit
) {
    val strings = LocalStrings.current
    val isVi = strings.language == AppLanguage.VI
    val loggableTypes = remember {
        listOf(
            VitalType.MEAL,
            VitalType.EXERCISE,
            VitalType.WEIGHT,
            VitalType.WATER,
            VitalType.HEART_RATE,
            VitalType.SLEEP,
            VitalType.STEPS
        )
    }
    var selectedType by remember { mutableStateOf(initialType) }
    var valueText by remember(selectedType) {
        mutableStateOf(
            when (selectedType) {
                VitalType.MEAL -> "420"
                VitalType.EXERCISE -> "250"
                VitalType.WEIGHT -> "%.1f".format(currentWeightKg)
                VitalType.WATER -> "250"
                VitalType.HEART_RATE -> "72"
                VitalType.SLEEP -> "7.5"
                VitalType.STEPS -> "1500"
            }
        )
    }
    var noteText by remember(selectedType) { mutableStateOf("") }
    var mealSlot by remember { mutableStateOf(MealSlot.LUNCH) }
    var proteinText by remember(selectedType) { mutableStateOf("") }
    var carbsText by remember(selectedType) { mutableStateOf("") }
    var fatText by remember(selectedType) { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val mealPresets = remember {
        listOf(
            QuickCaloriePreset("Ăn nhẹ (180)", "Light snack (180)", 180, 10, 22, 5),
            QuickCaloriePreset("Bữa vừa (400)", "Balanced meal (400)", 400, 28, 45, 11),
            QuickCaloriePreset("Bữa lớn (650)", "Hearty meal (650)", 650, 40, 72, 20),
            QuickCaloriePreset("Sinh tố tăng cân (380)", "Gain shake (380)", 380, 24, 46, 12)
        )
    }

    val exercisePresets = remember {
        listOf(
            QuickCaloriePreset("Đi bộ 30p (150)", "30m walk (150)", 150),
            QuickCaloriePreset("Tập gym 45p (260)", "45m gym (260)", 260),
            QuickCaloriePreset("Chạy bộ 30p (320)", "30m run (320)", 320),
            QuickCaloriePreset("Đạp xe 30p (240)", "30m cycle (240)", 240)
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.logVitalTitle,
                style = MaterialTheme.typography.headlineMedium
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(loggableTypes, key = { it.name }) { type ->
                    val selected = selectedType == type
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                selectedType = type
                                errorMessage = null
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = strings.vitalShortChip(type),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            if (selectedType == VitalType.MEAL) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.mealSlotTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SegmentedOptionRow(
                        options = MealSlot.entries,
                        selected = mealSlot,
                        labelProvider = strings::mealSlotLabel,
                        onSelect = { mealSlot = it }
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.quickPresetsTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(mealPresets, key = { it.labelEn }) { preset ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        valueText = preset.kcal.toString()
                                        proteinText = preset.proteinG.toString()
                                        carbsText = preset.carbsG.toString()
                                        fatText = preset.fatG.toString()
                                        noteText = if (isVi) preset.labelVi.substringBefore(" (") else preset.labelEn.substringBefore(" (")
                                        errorMessage = null
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = if (isVi) preset.labelVi else preset.labelEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (selectedType == VitalType.EXERCISE) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.quickPresetsTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(exercisePresets, key = { it.labelEn }) { preset ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        valueText = preset.kcal.toString()
                                        noteText = if (isVi) preset.labelVi.substringBefore(" (") else preset.labelEn.substringBefore(" (")
                                        errorMessage = null
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = if (isVi) preset.labelVi else preset.labelEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = valueText,
                onValueChange = {
                    valueText = it
                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(strings.valueLabel(strings.vitalUnit(selectedType))) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                isError = errorMessage != null,
                supportingText = errorMessage?.let { msg -> { Text(msg) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            if (selectedType == VitalType.MEAL) {
                Text(
                    text = strings.macrosOptionalTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = proteinText,
                        onValueChange = { proteinText = it },
                        label = { Text("${strings.proteinLabel} (g)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = carbsText,
                        onValueChange = { carbsText = it },
                        label = { Text("${strings.carbsLabel} (g)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fatText,
                        onValueChange = { fatText = it },
                        label = { Text("${strings.fatLabel} (g)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(strings.noteOptional) },
                placeholder = { Text(strings.notePlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = {
                    val parsed = valueText.replace(',', '.').toDoubleOrNull()
                    val validationError = validateVitalValue(selectedType, parsed, strings)
                    if (validationError != null) {
                        errorMessage = validationError
                    } else if (parsed != null) {
                        onConfirm(
                            selectedType,
                            parsed,
                            noteText,
                            proteinText.toIntOrNull() ?: 0,
                            carbsText.toIntOrNull() ?: 0,
                            fatText.toIntOrNull() ?: 0,
                            if (selectedType == VitalType.MEAL) mealSlot else null
                        )
                        onDismiss()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(strings.saveEntry)
            }
        }
    }
}

private fun validateVitalValue(type: VitalType, value: Double?, strings: AppStrings): String? {
    if (value == null || value <= 0.0) return strings.errPositiveNumber
    return when (type) {
        VitalType.WATER -> if (value > 5000) strings.errMaxWater else null
        VitalType.HEART_RATE -> if (value !in 35.0..220.0) strings.errHeartRateRange else null
        VitalType.SLEEP -> if (value > 24.0) strings.errMaxSleep else null
        VitalType.STEPS -> if (value > 100000) strings.errMaxSteps else null
        VitalType.MEAL, VitalType.EXERCISE -> if (value > 5000) strings.errMaxCalories else null
        VitalType.WEIGHT -> if (value !in 30.0..250.0) strings.errWeightRange else null
    }
}
