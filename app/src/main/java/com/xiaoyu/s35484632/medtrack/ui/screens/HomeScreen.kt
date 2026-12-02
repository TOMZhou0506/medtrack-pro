package com.xiaoyu.s35484632.medtrack.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoyu.s35484632.medtrack.data.local.entity.MedicationEntity
import com.xiaoyu.s35484632.medtrack.data.viewmodel.MedicationViewModel
import com.xiaoyu.s35484632.medtrack.data.viewmodel.PatientViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import com.xiaoyu.s35484632.medtrack.data.viewmodel.MedicationRecordViewModel
@Composable
fun HomeScreen(
    patientId: String,
    patientViewModel: PatientViewModel,
    medicationViewModel: MedicationViewModel,
    medicationRecordViewModel: MedicationRecordViewModel,
    onAddMedicationClick: () -> Unit,
    onMedicationRecordClick: () -> Unit  // medication record button(HD I)
){
    var patientName by remember { mutableStateOf("") }


    val todayDate = remember {
        SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault()).format(Date())
    }

    LaunchedEffect(patientId) {
        patientViewModel.getPatientById(patientId) { patient ->
            patientName = patient?.name ?: "Patient"
        }
    }


    val medications by medicationViewModel
        .getMedicationsByPatientId(patientId)
        .collectAsState(initial = emptyList())

    val recordMessage by medicationRecordViewModel
        .message
        .collectAsState()

    LaunchedEffect(recordMessage) {
        if (recordMessage.isNotBlank()) {
            kotlinx.coroutines.delay(2000)
            medicationRecordViewModel.clearMessage()
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Hello, $patientName",
            fontSize = 26.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(text = todayDate)

        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "Patient ID: $patientId")

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Today's Medications",
            fontSize = 22.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onAddMedicationClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Medication")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {

                val today =
                    java.time.LocalDate.now().toString()

                val totalMedications =
                    medications.size

                val takenMedications =
                    medications.count { medication ->
                        medication.isTaken &&
                                medication.takenDate == today
                    }

                medicationRecordViewModel.saveTodayRecord(
                    patientId = patientId,
                    totalMedications = totalMedications,
                    takenMedications = takenMedications
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Today Record")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onMedicationRecordClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("View Medication Record Calendar")
        }
        if (recordMessage.isNotBlank()) {

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = recordMessage)
        }


        Spacer(modifier = Modifier.height(12.dp))

        if (medications.isEmpty()) {
            Text(text = "No medications found.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(medications) { medication ->
                    val today =
                        java.time.LocalDate.now().toString()
                    val takenToday =
                        medication.isTaken &&
                                medication.takenDate == today
                    MedicationCard(
                        medication = medication,
                        isTaken = takenToday,
                        onTakenChange = { checked: Boolean ->
                            medicationViewModel.updateTakenStatus(
                                medication = medication,
                                isTaken = checked
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MedicationCard(
    medication: MedicationEntity,
    isTaken: Boolean,
    onTakenChange: (Boolean) -> Unit
)
{
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = medication.medicationName,
                        fontSize = 20.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(text = "Time: ${medication.scheduledTime}")
                }

                Checkbox(
                    checked = isTaken,
                    onCheckedChange = onTakenChange
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = "Dosage: ${medication.dosage}")
            Text(text = "Frequency: ${medication.frequency}")
            Text(text = "Type: ${medication.medicationType}")

            if (medication.notes.isNotBlank()) {
                Text(text = "Notes: ${medication.notes}")
            }
        }
    }
}