package com.xiaoyu.s35484632.medtrack.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xiaoyu.s35484632.medtrack.data.local.entity.MedicationEntity
import com.xiaoyu.s35484632.medtrack.data.viewmodel.MedicationRecordViewModel
import com.xiaoyu.s35484632.medtrack.data.viewmodel.MedicationViewModel
import com.xiaoyu.s35484632.medtrack.data.viewmodel.PatientViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    patientId: String,
    patientViewModel: PatientViewModel,
    medicationViewModel: MedicationViewModel,
    medicationRecordViewModel: MedicationRecordViewModel,
    onAddMedicationClick: () -> Unit,
    onMedicationRecordClick: () -> Unit
) {
    val medicationFlow = remember(patientId, medicationViewModel) {
        medicationViewModel.getMedicationsByPatientId(patientId)
    }
    val medications by medicationFlow.collectAsState(initial = emptyList())
    val schedule = remember(medications) { medications.sortedBy { it.scheduledTime.padStart(5, '0') } }
    var today by remember { mutableStateOf(LocalDate.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            today = LocalDate.now()
            delay(30_000)
        }
    }
    val takenCount = schedule.count { it.isTaken && it.takenDate == today.toString() }
    val message by medicationRecordViewModel.message.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(message) {
        if (message.isNotBlank()) {
            snackbar.showSnackbar(message, duration = SnackbarDuration.Short)
            medicationRecordViewModel.clearMessage()
        }
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Today", Modifier.weight(1f), style = MaterialTheme.typography.headlineLarge)
                    TextButton(onClick = onMedicationRecordClick) { Text("Calendar") }
                }
                Text(today.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (schedule.isEmpty()) {
                item {
                    OutlinedCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Your medication schedule", style = MaterialTheme.typography.titleLarge)
                            Text("Add a medication to start tracking it here.")
                            Button(onClick = onAddMedicationClick) { Text("Add your first medication") }
                        }
                    }
                }
            } else {
                item {
                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.large) {
                        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("$takenCount of ${schedule.size} marked as taken", style = MaterialTheme.typography.titleMedium)
                            LinearProgressIndicator(progress = { takenCount.toFloat() / schedule.size }, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Schedule", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                        TextButton(onClick = onAddMedicationClick) { Text("Add medication") }
                    }
                }
                items(schedule, key = { it.medicationId }) { medication ->
                    MedicationRow(medication, medication.isTaken && medication.takenDate == today.toString()) { checked ->
                        medicationViewModel.updateTakenStatus(medication, checked)
                    }
                    HorizontalDivider()
                }
                item {
                    OutlinedButton(onClick = {
                        medicationRecordViewModel.saveTodayRecord(patientId, schedule.size, takenCount)
                    }) { Text("Save daily summary") }
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun MedicationRow(medication: MedicationEntity, taken: Boolean, onChange: (Boolean) -> Unit) {
    var expanded by rememberSaveable(medication.medicationId) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(medication.scheduledTime, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) {
                Text(medication.medicationName, style = MaterialTheme.typography.titleMedium)
                Text(medication.dosage, style = MaterialTheme.typography.bodyMedium)
            }
            if (taken) {
                OutlinedButton(onClick = { onChange(false) }) { Text("Taken · Undo") }
            } else {
                FilledTonalButton(onClick = { onChange(true) }) { Text("Mark taken") }
            }
        }
        TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "Hide details" else "Show details") }
        if (expanded) {
            Text("Frequency: ${medication.frequency}")
            Text("Type: ${medication.medicationType}")
            if (medication.notes.isNotBlank()) Text("Notes: ${medication.notes}")
        }
    }
}
