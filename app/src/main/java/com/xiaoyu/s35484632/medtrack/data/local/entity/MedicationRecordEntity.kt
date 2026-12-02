package com.xiaoyu.s35484632.medtrack.data.local.entity


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medication_records")
data class MedicationRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val recordId: Int = 0,
    val patientId: String,
    val date: String,
    val totalMedications: Int,
    val takenMedications: Int,
    val status: String // "Completed", "Partial", "Missed"
)