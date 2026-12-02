package com.xiaoyu.s35484632.medtrack.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.xiaoyu.s35484632.medtrack.data.local.entity.MedicationRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationRecordDao {

    /**
     * Inserts one daily medication record.
     *
     * This is used when the patient clicks "Save Today Record".
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: MedicationRecordEntity)

    /**
     * Gets all medication records for one patient.
     *
     * The records are ordered by date, with the newest record first.
     * Flow allows the calendar screen to update automatically.
     */
    @Query("""
        SELECT * FROM medication_records
        WHERE patientId = :patientId
        ORDER BY date DESC
    """)
    fun getRecordsByPatientId(patientId: String): Flow<List<MedicationRecordEntity>>

    /**
     * Gets one record for a specific patient and date.
     *
     * This can help us check whether today's record already exists.
     */
    @Query("""
        SELECT * FROM medication_records
        WHERE patientId = :patientId
        AND date = :date
        LIMIT 1
    """)
    suspend fun getRecordByDate(
        patientId: String,
        date: String
    ): MedicationRecordEntity?
}