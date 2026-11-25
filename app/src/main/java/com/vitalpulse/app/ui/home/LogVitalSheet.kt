package com.vitalpulse.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vitalpulse.app.domain.model.VitalType
import com.vitalpulse.app.ui.components.SegmentedOptionRow
import com.vitalpulse.app.ui.theme.AppStrings
import com.vitalpulse.app.ui.theme.LocalStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogVitalSheet(
    initialType: VitalType,
    onDismiss: () -> Unit,
    onConfirm: (VitalType, Double, String) -> Unit
) {
    val strings = LocalStrings.current
    val loggableTypes = remember {
        listOf(VitalType.WATER, VitalType.HEART_RATE, VitalType.SLEEP, VitalType.STEPS)
    }
    var selectedType by remember { mutableStateOf(initialType) }
    var valueText by remember(selectedType) {
        mutableStateOf(
            when (selectedType) {
                VitalType.WATER -> "250"
                VitalType.HEART_RATE -> "72"
                VitalType.SLEEP -> "7.5"
                VitalType.STEPS -> "1500"
                VitalType.MEAL -> "400"
            }
        )
    }
    var noteText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = strings.logVitalTitle,
                style = MaterialTheme.typography.headlineMedium
            )

            SegmentedOptionRow(
                options = loggableTypes,
                selected = selectedType,
                labelProvider = strings::vitalShortChip,
                onSelect = {
                    selectedType = it
                    errorMessage = null
                }
            )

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
                        onConfirm(selectedType, parsed, noteText)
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
        VitalType.MEAL -> null
    }
}
