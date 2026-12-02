package com.xiaoyu.s35484632.medtrack.data.local.entity


import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * Represents a symptom record in the Room database.
 *
 * Each symptom belongs to one patient.
 * The patientId acts as a foreign key linking this table
 * to the PatientEntity table.
 */
@Entity(
    tableName = "symptoms",
    foreignKeys = [
        ForeignKey(
            entity = PatientEntity::class,
            parentColumns = ["patientId"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class SymptomEntity(

    /**
     * Auto-generated primary key for each symptom record.
     */
    @PrimaryKey(autoGenerate = true)
    val symptomId: Int = 0,

    /**
     * The ID of the patient who logged this symptom.
     */
    val patientId: String,

    /**
     * Symptom category such as headache, fever, nausea, etc.
     */
    val category: String,

    /**
     * Severity level of the symptom.
     * Usually represented as a number from 1 to 10.
     */
    val severity: Int,

    /**
     * Additional notes entered by the user.
     */
    val notes: String,

    /**
     * Date and time when the symptom was logged.
     */
    val dateTime: String
)