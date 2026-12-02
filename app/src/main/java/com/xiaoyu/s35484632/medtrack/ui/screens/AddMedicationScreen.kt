package com.xiaoyu.s35484632.medtrack.ui.screens



import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.xiaoyu.s35484632.medtrack.data.local.entity.MedicationEntity
import com.xiaoyu.s35484632.medtrack.data.viewmodel.MedicationViewModel
import kotlinx.coroutines.delay
import java.util.Calendar


@Composable
fun AddMedicationScreen(
    patientId: String,
    medicationViewModel: MedicationViewModel,
    onSaveSuccess: () -> Unit,
    onBackClick: () -> Unit
) {

    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf("") }
    var scheduledTime by remember { mutableStateOf("") }
    var medicationType by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }
    var dosageError by remember { mutableStateOf(false) }
    var frequencyError by remember { mutableStateOf(false) }
    var timeError by remember { mutableStateOf(false) }
    var typeError by remember { mutableStateOf(false) }

    var frequencyExpanded by remember { mutableStateOf(false) }
    var typeExpanded by remember { mutableStateOf(false) }

    var showTimePicker by remember { mutableStateOf(false) }

    var showSnackbar by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val frequencyOptions = listOf(
        "Once daily",
        "Twice daily",
        "Three times daily",
        "As needed"
    )

    val typeOptions = listOf(
        "Tablet",
        "Capsule",
        "Liquid",
        "Injection",
        "Topical",
        "Other"
    )

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "Add Medication",
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Medication Name") },
                modifier = Modifier.fillMaxWidth(),
                isError = nameError
            )
            if (nameError) {
                Text(
                    text = "Medication name is required",
                    color = MaterialTheme.colorScheme.error
                )
            }

            OutlinedTextField(
                value = dosage,
                onValueChange = { dosage = it },
                label = { Text("Dosage") },
                modifier = Modifier.fillMaxWidth(),
                isError = dosageError
            )
            if (dosageError) {
                Text(
                    text = "Invalid dosage. Example: 500mg, 10ml, 1.5g",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Box {

                OutlinedTextField(
                    value = frequency,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Frequency") },
                    modifier = Modifier.fillMaxWidth()
                )


                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable {
                            frequencyExpanded = true
                        }
                )

                DropdownMenu(
                    expanded = frequencyExpanded,
                    onDismissRequest = {
                        frequencyExpanded = false
                    }
                ) {
                    frequencyOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                frequency = option
                                frequencyExpanded = false
                            }
                        )
                    }
                }
            }
            if (frequencyError) {
                Text(
                    text = "Please select frequency",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Box {

                OutlinedTextField(
                    value = medicationType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Medication Type") },
                    modifier = Modifier.fillMaxWidth()
                )


                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable {
                            typeExpanded = true
                        }
                )

                DropdownMenu(
                    expanded = typeExpanded,
                    onDismissRequest = {
                        typeExpanded = false
                    }
                ) {
                    typeOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                medicationType = option
                                typeExpanded = false
                            }
                        )
                    }
                }
            }
            if (typeError) {
                Text("Please select medication type", color = MaterialTheme.colorScheme.error)
            }


            Box {

                OutlinedTextField(
                    value = scheduledTime,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Scheduled Time") },
                    modifier = Modifier.fillMaxWidth()
                )


                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable {
                            showTimePicker = true
                        }
                )
            }
            if (timeError) {
                Text("Please select scheduled time", color = MaterialTheme.colorScheme.error)
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {

                    nameError = false
                    dosageError = false
                    frequencyError = false
                    timeError = false
                    typeError = false

                    var hasError = false

                    if (name.isBlank()) {
                        nameError = true
                        hasError = true
                    }

                    if (dosage.isBlank() || !isValidDosage(dosage)) {
                        dosageError = true
                        hasError = true
                    }

                    if (frequency.isBlank()) {
                        frequencyError = true
                        hasError = true
                    }

                    if (scheduledTime.isBlank()) {
                        timeError = true
                        hasError = true
                    }

                    if (medicationType.isBlank()) {
                        typeError = true
                        hasError = true
                    }

                    if (hasError) return@Button

                    val medication = MedicationEntity(
                        patientId = patientId,
                        medicationName = name,
                        dosage = dosage,
                        frequency = frequency,
                        scheduledTime = scheduledTime,
                        medicationType = medicationType,
                        notes = notes
                    )

                    medicationViewModel.insertMedication(medication)

                    showSnackbar = true

                    name = ""
                    dosage = ""
                    frequency = ""
                    scheduledTime = ""
                    medicationType = ""
                    notes = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Medication")
            }

            OutlinedButton(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Back")
            }

            if (showSnackbar) {
                LaunchedEffect(showSnackbar) {

                    snackbarHostState.showSnackbar(
                        "Medication saved successfully"
                    )

                    delay(1500)

                    showSnackbar = false

                    onSaveSuccess()
                }
            }

            if (showTimePicker) {

                val calendar = Calendar.getInstance()

                TimePickerDialog(
                    context,
                    { _, hour, minute ->
                        scheduledTime =
                            String.format("%02d:%02d", hour, minute)

                        showTimePicker = false
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                ).show()
            }
        }
    }
}

fun isValidDosage(dosage: String): Boolean {
    return dosage.matches(Regex("^\\d+(\\.\\d+)?(mg|ml|g)$"))
}