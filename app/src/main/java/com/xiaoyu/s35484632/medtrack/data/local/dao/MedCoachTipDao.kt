package com.xiaoyu.s35484632.medtrack.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.xiaoyu.s35484632.medtrack.data.local.entity.MedCoachTipEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MedCoachTipDao {

    /**
     * Inserts one AI-generated tip into the database.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTip(tip: MedCoachTipEntity)

    /**
     * Inserts multiple AI-generated tips into the database.
     * This function may be useful for testing or bulk imports.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTips(tips: List<MedCoachTipEntity>)

    /**
     * Gets all tips for one patient ordered by newest first.
     * Flow is used for reactive UI updates.
     */
    @Query("SELECT * FROM medcoach_tips WHERE patientId = :patientId ORDER BY timestamp DESC")
    fun getTipsByPatientId(
        patientId: String
    ): Flow<List<MedCoachTipEntity>>

    /**
     * Gets all AI-generated tips in the database.
     * This can later be used for clinician statistics or AI analysis.
     */
    @Query("SELECT * FROM medcoach_tips")
    fun getAllTips(): Flow<List<MedCoachTipEntity>>

    /**
     * Deletes one tip using its tip ID.
     */
    @Query("DELETE FROM medcoach_tips WHERE tipId = :tipId")
    suspend fun deleteTipById(tipId: Int)
}