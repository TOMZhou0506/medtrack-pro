package com.xiaoyu.s35484632.medtrack.ui.screens


import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoyu.s35484632.medtrack.data.local.entity.PatientEntity
import com.xiaoyu.s35484632.medtrack.data.viewmodel.PatientViewModel

@Composable
fun SettingsScreen(
    patientId: String,
    patientViewModel: PatientViewModel,
    onLogoutClick: () -> Unit,
    onClinicianLoginClick: () -> Unit
) {
    var patient by remember { mutableStateOf<PatientEntity?>(null) }

    LaunchedEffect(patientId) {
        patientViewModel.getPatientById(patientId) { result ->
            patient = result
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Settings",
            fontSize = 24.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "Name: ${patient?.name ?: ""}")
        Text(text = "Phone Number: ${patient?.phoneNumber ?: ""}")
        Text(text = "Patient ID: $patientId")

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onLogoutClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Logout")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onClinicianLoginClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Clinician Login")
        }
    }
}