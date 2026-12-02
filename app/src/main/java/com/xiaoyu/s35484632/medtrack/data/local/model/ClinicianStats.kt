package com.xiaoyu.s35484632.medtrack.data.local.model



data class ClinicianStats(
    val totalPatients: Int = 0,
    val averageMedicationsPerPatient: Double = 0.0,
    val mostCommonSymptomCategory: String = "Not available",
    val averageSymptomSeverity: Double = 0.0
)