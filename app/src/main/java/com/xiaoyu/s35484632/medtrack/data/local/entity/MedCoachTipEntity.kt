package com.xiaoyu.s35484632.medtrack.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * Represents a GenAI-generated medication tip stored in the Room database.
 *
 * Each tip belongs to one patient.
 * The patientId acts as a foreign key linking this table
 * to the PatientEntity table.
 */
@Entity(
    tableName = "medcoach_tips",
    foreignKeys = [
        ForeignKey(
            entity = PatientEntity::class,
            parentColumns = ["patientId"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MedCoachTipEntity(

    /**
     * Auto-generated primary key for each tip record.
     */
    @PrimaryKey(autoGenerate = true)
    val tipId: Int = 0,

    /**
     * The ID of the patient who received this GenAI tip.
     */
    val patientId: String,

    /**
     * The AI-generated medication or health advice text.
     */
    val tipText: String,

    /**
     * Timestamp showing when the tip was generated.
     */
    val timestamp: String
)