package com.xiaoyu.s35484632.medtrack.ui.screens


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoyu.s35484632.medtrack.data.viewmodel.MedicationRecordViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import java.time.YearMonth
import java.time.LocalDate


import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape



@Composable
fun MedicationRecordCalendarScreen(
    patientId: String,
    medicationRecordViewModel: MedicationRecordViewModel
) {
    val records by medicationRecordViewModel
        .records
        .collectAsState()

    var selectedYearMonth by remember {
        mutableStateOf(YearMonth.now())
    }
    val daysInMonth =
        selectedYearMonth.lengthOfMonth()
    val monthPrefix =
        selectedYearMonth.toString()

    LaunchedEffect(patientId) {
        medicationRecordViewModel.loadRecords(patientId)
    }

    val completedDays =
        records.count {
            it.status == "Completed"
        }

    val partialDays =
        records.count {
            it.status == "Partial"
        }

    val missedDays =
        records.count {
            it.status == "Missed"
        }

    val totalRecordedDays =
        records.size

    val completionRate =
        if (totalRecordedDays > 0) {
            completedDays * 100.0 / totalRecordedDays
        } else {
            0.0
        }



    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {

            Row {

                Button(
                    onClick = {
                        selectedYearMonth =
                            selectedYearMonth.minusYears(1)
                    }
                ) {
                    Text("<<")
                }

                Spacer(modifier = Modifier.width(4.dp))

                Button(
                    onClick = {
                        selectedYearMonth =
                            selectedYearMonth.minusMonths(1)
                    }
                ) {
                    Text("<")
                }
            }

            Text(
                text = "${selectedYearMonth.month.name} ${selectedYearMonth.year}",
                fontSize = 18.sp,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )

            Row {

                Button(
                    onClick = {
                        selectedYearMonth =
                            selectedYearMonth.plusMonths(1)
                    }
                ) {
                    Text(">")
                }

                Spacer(modifier = Modifier.width(4.dp))

                Button(
                    onClick = {
                        selectedYearMonth =
                            selectedYearMonth.plusYears(1)
                    }
                ) {
                    Text(">>")
                }
            }
        }


        Spacer(modifier = Modifier.height(16.dp))

        val days =
            (1..daysInMonth).toList()

        val recordMap =
            records.associateBy { record ->
                record.date
            }

        val firstDayOfMonth = selectedYearMonth.atDay(1)
        val dayOfWeekValue = firstDayOfMonth.dayOfWeek.value // Monday=1 .. Sunday=7

        val offset = dayOfWeekValue - 1
        val paddedDays = List(offset) { 0 } + days



        val weekDays =
            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            weekDays.forEach { dayName ->
                Text(
                    text = dayName,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.height(260.dp)
        ) {
            items(paddedDays) { day ->

                if (day == 0) {

                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .size(40.dp)
                    ) {}

                } else {

                    val dateString =
                        "${selectedYearMonth}-${
                            day.toString().padStart(2, '0')
                        }"

                    val record =
                        recordMap[dateString]

                    val boxColor = when (record?.status) {
                        "Completed" -> MaterialTheme.colorScheme.primary
                        "Partial" -> MaterialTheme.colorScheme.tertiary
                        "Missed" -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }

                    val today =
                        LocalDate.now().toString()

                    val isToday =
                        dateString == today

                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))// round the corner
                            .background(boxColor)
                            .border(
                                width = if (isToday) 2.dp else 0.dp, // add border if today
                                color = if (isToday) // set border color
                                    MaterialTheme.colorScheme.onSurface
                                else
                                    Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = day.toString())
                    }
                }
            }
        }
        Text(
            text = "Medication Record Calendar",
            fontSize = 24.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Monthly Record Summary",
            fontSize = 20.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "Completed days: $completedDays")
        Text(text = "Partial days: $partialDays")
        Text(text = "Missed days: $missedDays")
        Text(
            text = "Completion rate: ${
                String.format("%.1f", completionRate)
            }%"
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Saved Records",
            fontSize = 20.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (records.isEmpty()) {

            Text(
                text = "No medication records saved yet."
            )

        } else {

            LazyColumn {

                items(records) { record ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = record.date,
                                fontSize = 18.sp
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Status: ${record.status}"
                            )

                            Text(
                                text = "Taken: ${record.takenMedications}/${record.totalMedications}"
                            )
                        }
                    }
                }
            }
        }
    }
}