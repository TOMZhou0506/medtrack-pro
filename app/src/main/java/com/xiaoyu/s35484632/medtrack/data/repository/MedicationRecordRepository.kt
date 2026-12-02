package com.xiaoyu.s35484632.medtrack.data.repository

import android.app.Application
import com.xiaoyu.s35484632.medtrack.data.local.dao.MedicationRecordDao
import com.xiaoyu.s35484632.medtrack.data.local.database.MedTrackDatabase
import com.xiaoyu.s35484632.medtrack.data.local.entity.MedicationRecordEntity
import kotlinx.coroutines.flow.Flow
class MedicationRecordRepository(application: Application) {

    private val recordDao: MedicationRecordDao =
        MedTrackDatabase.getDatabase(application).medicationRecordDao()

    /**
     * Insert one daily medication record into Room
     */
    suspend fun insertRecord(record: MedicationRecordEntity) {
        recordDao.insertRecord(record)
    }

    /**
     * Get all records for a specific patient, newest first
     */
    fun getRecordsByPatient(patientId: String): Flow<List<MedicationRecordEntity>> {
        return recordDao.getRecordsByPatientId(patientId)
    }

    /**
     * Get one record for a specific patient and date
     * Useful to prevent duplicating today's record
     */
    suspend fun getRecordByDate(patientId: String, date: String): MedicationRecordEntity? {
        return recordDao.getRecordByDate(patientId, date)
    }
}