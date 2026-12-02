package com.xiaoyu.s35484632.medtrack.data.local.dao


import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.xiaoyu.s35484632.medtrack.data.local.entity.MedicationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationDao {

    /**
     * Inserts one medication into the database.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedication(medication: MedicationEntity)

    /**
     * Inserts multiple medications into the database.
     * This is mainly used when importing medications from CSV.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMedications(medications: List<MedicationEntity>)

    /**
     * Gets all medications for one patient.
     * Flow allows the UI to update automatically when the data changes.
     */
    @Query("SELECT * FROM medications WHERE patientId = :patientId")
    fun getMedicationsByPatientId(patientId: String): Flow<List<MedicationEntity>>

    /**
     * Gets all medications in the database.
     * This can be used later for clinician dashboard statistics.
     */
    @Query("SELECT * FROM medications")
    fun getAllMedications(): Flow<List<MedicationEntity>>

    /**
     * Deletes one medication by its medication ID.
     */
    @Query("DELETE FROM medications WHERE medicationId = :medicationId")
    suspend fun deleteMedicationById(medicationId: Int)


    /**
     * Updates an existing medication record.
     */
    @Query("UPDATE medications SET isTaken = :taken, takenDate = :date WHERE patientId = :patient AND medicationId = :id")
    suspend fun mark(patient: String, id: Int, taken: Boolean, date: String?): Int

    @Update
    suspend fun updateMedication(medication: MedicationEntity)

    /**
     * Gets the average number of medications per patient.
     */
    @Query("""
    SELECT COUNT(*) * 1.0 / 
    (SELECT COUNT(*) FROM patients)
    FROM medications
    """)
    suspend fun getAverageMedicationsPerPatient(): Double
}
