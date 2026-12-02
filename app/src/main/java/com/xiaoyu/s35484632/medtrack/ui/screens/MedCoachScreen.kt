package com.xiaoyu.s35484632.medtrack.ui.screens


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaoyu.s35484632.medtrack.data.viewmodel.DrugInfoViewModel
import com.xiaoyu.s35484632.medtrack.data.viewmodel.MedicationViewModel
import androidx.compose.foundation.layout.Box
import com.xiaoyu.s35484632.medtrack.data.viewmodel.MedCoachViewModel
import androidx.compose.foundation.layout.heightIn
@Composable
fun MedCoachScreen(
    patientId: String,
    medicationViewModel: MedicationViewModel,
    medCoachViewModel: MedCoachViewModel,
    drugInfoViewModel: DrugInfoViewModel = viewModel()
){
    var drugName by remember { mutableStateOf("") }

    var expanded by remember { mutableStateOf(false) }
    val medications by medicationViewModel
        .getMedicationsByPatientId(patientId)
        .collectAsState(initial = emptyList())
    val medicationNames = medications
        .map { it.medicationName }
        .distinct()

    val drugResult by drugInfoViewModel.drugResult.collectAsState()
    val isLoading by drugInfoViewModel.isLoading.collectAsState()
    val errorMessage by drugInfoViewModel.errorMessage.collectAsState()

    val latestTip by medCoachViewModel.latestTip.collectAsState()
    val isGenerating by medCoachViewModel.isGenerating.collectAsState()
    val aiErrorMessage by medCoachViewModel.errorMessage.collectAsState()

    var showTipsDialog by remember { mutableStateOf(false) }

    val allTips by medCoachViewModel
        .getTipsByPatientId(patientId)
        .collectAsState(initial = emptyList())
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {

        Text(
            text = "MedCoach",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Drug Information",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (medicationNames.isNotEmpty()) {

            Box (
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Select from my medications")
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    medicationNames.forEach { name ->
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = {
                                drugName = name
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
        OutlinedTextField(
            value = drugName,
            onValueChange = { drugName = it },
            label = { Text("Enter medication name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                drugInfoViewModel.searchDrug(drugName)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Search Drug Info")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            CircularProgressIndicator()
        }
        errorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }
        drugResult?.let { drug ->
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Purpose",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(drug.purpose?.firstOrNull() ?: "Not available")

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Warnings",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(drug.warnings?.firstOrNull() ?: "Not available")

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Dosage and Administration",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(drug.dosage_and_administration?.firstOrNull() ?: "Not available")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Divider()

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "GenAI Medication Tips",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                medCoachViewModel.generateMedicationTip(patientId)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Generate MedCoach Tip")
        }
        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { showTipsDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Show All Tips")
        }

        Spacer(modifier = Modifier.height(8.dp))
        if (isGenerating) {
            CircularProgressIndicator()
        }
        aiErrorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }
        latestTip?.let {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Latest Tip",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(text = it)
                }
            }
        }
        if (showTipsDialog) {
            AlertDialog(
                onDismissRequest = { showTipsDialog = false },
                title = {
                    Text("All MedCoach Tips")
                },
                text = {
                    if (allTips.isEmpty()) {
                        Text("No tips generated yet.")
                    } else {
                        Column(
                            modifier = Modifier
                                .heightIn(max = 400.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            allTips.forEach { tip ->
                                Text(text = tip.tipText)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = tip.timestamp,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Divider()
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showTipsDialog = false }
                    ) {
                        Text("Close")
                    }
                }
            )
        }

    }
}