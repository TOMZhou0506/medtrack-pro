package com.xiaoyu.s35484632.medtrack.ui.screens


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoyu.s35484632.medtrack.data.local.entity.SymptomEntity
import com.xiaoyu.s35484632.medtrack.data.viewmodel.SymptomViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SymptomsScreen(
    patientId: String,
    symptomViewModel: SymptomViewModel
) {
    var category by remember { mutableStateOf("") }
    var severity by remember { mutableFloatStateOf(5f) }
    var notes by remember { mutableStateOf("") }

    var expanded by remember { mutableStateOf(false) }

    val symptomCategories = listOf(
        "Headache",
        "Fever",
        "Nausea",
        "Fatigue",
        "Cough",
        "Pain",
        "Dizziness",
        "Other"
    )


    val symptoms by symptomViewModel
        .getSymptomsByPatientId(patientId)
        .collectAsState(initial = emptyList())

    val dateTimeFormatter = remember {
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Symptoms",
            fontSize = 26.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = category,
                onValueChange = {},
                readOnly = true,
                label = { Text("Symptom category") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                symptomCategories.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            category = option
                            expanded = false
                        }
                    )
                }
            }
        }


        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Severity: ${severity.toInt()} / 10")

        Slider(
            value = severity,
            onValueChange = { severity = it },
            valueRange = 1f..10f,
            steps = 8
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notes") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (category.isNotBlank()) {
                    val newSymptom = SymptomEntity(
                        patientId = patientId,
                        category = category,
                        severity = severity.toInt(),
                        notes = notes,
                        dateTime = dateTimeFormatter.format(Date())
                    )

                    symptomViewModel.insertSymptom(newSymptom)

                    category = ""
                    severity = 5f
                    notes = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Symptom")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Symptom History",
            fontSize = 22.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (symptoms.isEmpty()) {
            Text("No symptoms logged yet.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(symptoms) { symptom ->
                    SymptomCard(symptom = symptom)
                }
            }
        }
    }
}

@Composable
fun SymptomCard(
    symptom: SymptomEntity
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = symptom.category,
                fontSize = 20.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(text = "Severity: ${symptom.severity} / 10")
            Text(text = "Date: ${symptom.dateTime}")

            if (symptom.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Notes: ${symptom.notes}")
            }
        }
    }
}