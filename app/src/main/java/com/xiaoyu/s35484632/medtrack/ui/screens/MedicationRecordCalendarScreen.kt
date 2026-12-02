package com.xiaoyu.s35484632.medtrack.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.xiaoyu.s35484632.medtrack.data.viewmodel.MedicationRecordViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun MedicationRecordCalendarScreen(patientId: String, medicationRecordViewModel: MedicationRecordViewModel) {
    val flow = remember(patientId, medicationRecordViewModel) { medicationRecordViewModel.recordsFor(patientId) }
    val records by flow.collectAsState(initial = emptyList())
    val today = LocalDate.now()
    var selection by rememberSaveable(patientId) { mutableStateOf(today.toEpochDay()) }
    val day = LocalDate.ofEpochDay(selection)
    val first = day.withDayOfMonth(1)
    val month = first.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
    val byDate = remember(records, first) {
        records.filter { it.date.startsWith(first.toString().take(7) + "-") }.associateBy { it.date }
    }
    val record = byDate[day.toString()]
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Calendar", Modifier.weight(1f), style = MaterialTheme.typography.headlineLarge)
            TextButton(onClick = { selection = LocalDate.now().toEpochDay() }) { Text("Today") }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { selection = day.minusMonths(1).toEpochDay() },
                modifier = Modifier.semantics { contentDescription = "Previous month" }) { Text("‹") }
            Text(month, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleLarge)
            IconButton(onClick = { selection = day.plusMonths(1).toEpochDay() },
                modifier = Modifier.semantics { contentDescription = "Next month" }) { Text("›") }
        }
        Row {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                Text(it, Modifier.weight(1f), textAlign = TextAlign.Center)
            }
        }
        val offset = first.dayOfWeek.value - 1
        repeat((offset + first.lengthOfMonth() + 6) / 7) { week ->
            Row {
                repeat(7) { weekday ->
                    val n = week * 7 + weekday - offset + 1
                    if (n !in 1..first.lengthOfMonth()) Spacer(Modifier.weight(1f))
                    else {
                        val date = first.withDayOfMonth(n)
                        val saved = byDate.containsKey(date.toString())
                        Surface(selected = date == day, onClick = { selection = date.toEpochDay() },
                            modifier = Modifier.weight(1f).height(48.dp).semantics {
                                contentDescription = date.toString() + if (saved) ", recorded" else ", no record"
                            },
                            shape = MaterialTheme.shapes.medium,
                            color = if (date == day) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            border = if (date == today) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Text(n.toString())
                                if (saved) Text("•", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
        OutlinedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(day.format(DateTimeFormatter.ofPattern("EEEE, MMMM d")), style = MaterialTheme.typography.titleMedium)
                Text(if (record == null) "No record for this day" else "${record.takenMedications} of ${record.totalMedications} medications marked as taken")
            }
        }
        Text("Monthly summary", style = MaterialTheme.typography.titleMedium)
        Text("${byDate.size} recorded days · ${byDate.values.count { it.status == "Completed" }} complete")
        Text("${byDate.values.count { it.status == "Partial" }} partial · ${byDate.values.count { it.status == "Missed" }} with none marked")
    }
}
