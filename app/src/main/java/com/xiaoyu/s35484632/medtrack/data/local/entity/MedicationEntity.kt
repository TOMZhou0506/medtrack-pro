package com.xiaoyu.s35484632.medtrack.data.local.entity


import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * Represents a medication record in the Room database.
 *
 * Each medication belongs to one patient.
 * The patientId is used as a foreign key to connect this table
 * with the PatientEntity table.
 */
@Entity(
    tableName = "medications",
    foreignKeys = [
        ForeignKey(
            entity = PatientEntity::class,
            parentColumns = ["patientId"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MedicationEntity(

    /**
     * Auto-generated primary key for each medication record.
     */
    @PrimaryKey(autoGenerate = true)
    val medicationId: Int = 0,

    /**
     * The patient ID this medication belongs to.
     */
    val patientId: String,

    /**
     * Name of the medication.
     */
    val medicationName: String,

    /**
     * Dosage amount, for example 500mg or 10ml.
     */
    val dosage: String,

    /**
     * How often the patient takes the medication.
     */
    val frequency: String,

    /**
     * Scheduled medication time.
     */
    val scheduledTime: String,

    /**
     * Type of medication, such as tablet, capsule, or liquid.
     */
    val medicationType: String,

    /**
     * Optional notes about the medication.
     */
    val notes: String,
    /**
     * Whether the medication has been taken today.
     */
    val isTaken: Boolean = false,

    /**
     * Stores the date when the medication was taken.
     */
    val takenDate: String? = null
)