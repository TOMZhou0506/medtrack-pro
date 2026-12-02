package com.xiaoyu.s35484632.medtrack.data.local.dao


import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.xiaoyu.s35484632.medtrack.data.local.entity.SymptomEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SymptomDao {

    /**
     * Inserts one symptom record into the database.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSymptom(symptom: SymptomEntity)

    /**
     * Inserts multiple symptom records into the database.
     * This is mainly used during CSV seeding.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSymptoms(symptoms: List<SymptomEntity>)

    /**
     * Gets all symptoms for one patient.
     * Results are returned as a Flow for reactive UI updates.
     */
    @Query("SELECT * FROM symptoms WHERE patientId = :patientId ORDER BY dateTime DESC")
    fun getSymptomsByPatientId(
        patientId: String
    ): Flow<List<SymptomEntity>>

    /**
     * Gets all symptom records in the database.
     * This can later be used for clinician statistics.
     */
    @Query("SELECT * FROM symptoms")
    fun getAllSymptoms(): Flow<List<SymptomEntity>>

    /**
     * Deletes one symptom record using its symptom ID.
     */
    @Query("DELETE FROM symptoms WHERE symptomId = :symptomId")
    suspend fun deleteSymptomById(symptomId: Int)

    /**
     * Gets the most common symptom category.
     */
    @Query("""
    SELECT category
    FROM symptoms
    GROUP BY category
    ORDER BY COUNT(*) DESC
    LIMIT 1
    """)
    suspend fun getMostCommonSymptomCategory(): String?


    /**
     * Gets the average symptom severity.
     */
    @Query("SELECT AVG(severity) FROM symptoms")
    suspend fun getAverageSymptomSeverity(): Double?
}