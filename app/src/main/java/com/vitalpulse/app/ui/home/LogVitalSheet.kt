package com.vitalpulse.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vitalpulse.app.R
import com.vitalpulse.app.domain.model.VitalType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogVitalSheet(
    initialType: VitalType,
    onDismiss: () -> Unit,
    onConfirm: (VitalType, Double, String) -> Unit
) {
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

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.log_vital),
                style = MaterialTheme.typography.headlineMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                loggableTypes.forEach { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = {
                            selectedType = type
                            errorMessage = null
                        },
                        label = {
                            Text(
                                text = when (type) {
                                    VitalType.WATER -> "Water"
                                    VitalType.HEART_RATE -> "BPM"
                                    VitalType.SLEEP -> "Sleep"
                                    VitalType.STEPS -> "Steps"
                                    VitalType.MEAL -> "Meal"
                                }
                            )
                        }
                    )
                }
            }

            OutlinedTextField(
                value = valueText,
                onValueChange = {
                    valueText = it
                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Value (${selectedType.defaultUnit})") },
                singleLine = true,
                isError = errorMessage != null,
                supportingText = errorMessage?.let { msg -> { Text(msg) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Note (optional)") },
                placeholder = { Text("e.g. After morning run") },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val parsed = valueText.toDoubleOrNull()
                    val validationError = validateVitalValue(selectedType, parsed)
                    if (validationError != null) {
                        errorMessage = validationError
                    } else if (parsed != null) {
                        onConfirm(selectedType, parsed, noteText)
                        onDismiss()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Save Entry")
            }
        }
    }
}

private fun validateVitalValue(type: VitalType, value: Double?): String? {
    if (value == null || value <= 0.0) return "Enter a valid positive number"
    return when (type) {
        VitalType.WATER -> if (value > 5000) "Max 5,000 ml per entry" else null
        VitalType.HEART_RATE -> if (value !in 35.0..220.0) "Heart rate should be 35–220 bpm" else null
        VitalType.SLEEP -> if (value > 24.0) "Sleep cannot exceed 24 hours" else null
        VitalType.STEPS -> if (value > 100000) "Max 100,000 steps per entry" else null
        VitalType.MEAL -> null
    }
}
