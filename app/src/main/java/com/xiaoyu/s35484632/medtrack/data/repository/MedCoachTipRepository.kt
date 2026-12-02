package com.xiaoyu.s35484632.medtrack.data.repository


import android.content.Context
import com.xiaoyu.s35484632.medtrack.data.local.database.MedTrackDatabase
import com.xiaoyu.s35484632.medtrack.data.local.entity.MedCoachTipEntity
import com.xiaoyu.s35484632.medtrack.data.local.entity.MedicationEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repository class for managing GenAI-generated medication tips.
 *
 * This class acts as the middle layer between the ViewModel
 * and the MedCoachTipDao.
 *
 * @param context The application context used to access the Room database.
 */
class MedCoachTipRepository(context: Context) {


    /**
     * DAO used for AI tip database operations.
     */
    private val medCoachTipDao = MedTrackDatabase
        .getDatabase(context)
        .medCoachTipDao()

    /**
     * Inserts one AI-generated tip into the database.
     */
    suspend fun insertTip(tip: MedCoachTipEntity) {
        medCoachTipDao.insertTip(tip)
    }

    /**
     * Inserts multiple AI-generated tips into the database.
     */
    suspend fun insertAllTips(tips: List<MedCoachTipEntity>) {
        medCoachTipDao.insertAllTips(tips)
    }

    /**
     * Gets all AI-generated tips for one patient.
     */
    fun getTipsByPatientId(
        patientId: String
    ): Flow<List<MedCoachTipEntity>> {
        return medCoachTipDao.getTipsByPatientId(patientId)
    }

    /**
     * Gets all AI-generated tips in the database.
     */
    fun getAllTips(): Flow<List<MedCoachTipEntity>> {
        return medCoachTipDao.getAllTips()
    }

    /**
     * Deletes one AI-generated tip using its tip ID.
     */
    suspend fun deleteTipById(tipId: Int) {
        medCoachTipDao.deleteTipById(tipId)
    }


}