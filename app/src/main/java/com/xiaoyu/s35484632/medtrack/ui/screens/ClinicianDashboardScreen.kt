package com.xiaoyu.s35484632.medtrack.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import com.xiaoyu.s35484632.medtrack.data.viewmodel.ClinicianDashboardViewModel
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator

@Composable
fun ClinicianDashboardScreen(
    clinicianDashboardViewModel: ClinicianDashboardViewModel
) {
    val stats by clinicianDashboardViewModel.stats.collectAsState()

    val insightState by clinicianDashboardViewModel
        .insightState
        .collectAsState()

    LaunchedEffect(Unit) {
        clinicianDashboardViewModel.loadStats()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Clinician Dashboard",
            fontSize = 26.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Aggregate Statistics", fontSize = 22.sp)

        Spacer(modifier = Modifier.height(12.dp))

        Text(text = "Total patients: ${stats.totalPatients}")
        Text(
            text = "Average medications per patient: ${
                String.format("%.2f", stats.averageMedicationsPerPatient)
            }"
        )
        Text(text = "Most common symptom category: ${stats.mostCommonSymptomCategory}")
        Text(
            text = "Average symptom severity: ${
                String.format("%.2f", stats.averageSymptomSeverity)
            }"
        )


        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "AI Pattern Analysis",
            fontSize = 22.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                clinicianDashboardViewModel.generateInsights()
            }
        ) {
            Text("Find Patterns")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (insightState.isLoading) {

            CircularProgressIndicator()
        }

        if (insightState.errorMessage.isNotBlank()) {

            Text(
                text = insightState.errorMessage
            )
        }

        insightState.insights.forEach { insight ->

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "$insight"
            )
        }


    }
}