package com.xiaoyu.s35484632.medtrack


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

import com.xiaoyu.s35484632.medtrack.data.viewmodel.MedCoachViewModel
import com.xiaoyu.s35484632.medtrack.data.viewmodel.MedicationViewModel
import com.xiaoyu.s35484632.medtrack.data.viewmodel.PatientViewModel
import com.xiaoyu.s35484632.medtrack.data.viewmodel.SymptomViewModel

import com.xiaoyu.s35484632.medtrack.ui.theme.MedtrackProTheme
import androidx.lifecycle.lifecycleScope
import com.xiaoyu.s35484632.medtrack.data.seeder.CsvSeeder
import kotlinx.coroutines.launch

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.xiaoyu.s35484632.medtrack.ui.navigation.MedTrackNavGraph
import com.xiaoyu.s35484632.medtrack.data.viewmodel.ClinicianDashboardViewModel
import com.xiaoyu.s35484632.medtrack.data.viewmodel.MedicationRecordViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            CsvSeeder.seedDatabaseIfNeeded(applicationContext)
        }

        val patientViewModel = PatientViewModel(application)
        val medicationViewModel = MedicationViewModel(application)
        val symptomViewModel = SymptomViewModel(application)
        val medCoachViewModel = MedCoachViewModel(application)
        val clinicianDashboardViewModel = ClinicianDashboardViewModel(application)
        val medicationRecordViewModel = MedicationRecordViewModel(application)
        setContent {

            MedtrackProTheme {
                MedTrackNavGraph(
                    patientViewModel = patientViewModel,
                    medicationViewModel = medicationViewModel,
                    symptomViewModel = symptomViewModel,
                    medCoachViewModel = medCoachViewModel,
                    clinicianDashboardViewModel = clinicianDashboardViewModel,
                    medicationRecordViewModel = medicationRecordViewModel
                )
            }
        }
    }
}

@Composable
fun MedTrackApp(
    patientViewModel: PatientViewModel,
    medicationViewModel: MedicationViewModel,
    symptomViewModel: SymptomViewModel,
    medCoachViewModel: MedCoachViewModel,
    clinicianDashboardViewModel: ClinicianDashboardViewModel,
    medicationRecordViewModel : MedicationRecordViewModel
) {
    MedTrackNavGraph(
        patientViewModel = patientViewModel,
        medicationViewModel = medicationViewModel,
        symptomViewModel = symptomViewModel,
        medCoachViewModel = medCoachViewModel,
        clinicianDashboardViewModel = clinicianDashboardViewModel,
        medicationRecordViewModel = medicationRecordViewModel
    )
}










