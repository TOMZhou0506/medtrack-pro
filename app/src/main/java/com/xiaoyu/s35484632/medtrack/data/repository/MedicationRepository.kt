package com.xiaoyu.s35484632.medtrack.data.repository

import android.content.Context
import com.xiaoyu.s35484632.medtrack.data.local.database.MedTrackDatabase
import com.xiaoyu.s35484632.medtrack.data.local.entity.MedicationEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repository class for managing medication data.
 *
 * This class acts as the middle layer between the ViewModel
 * and the MedicationDao.
 *
 * @param context The application context used to access the Room database.
 */
class MedicationRepository(context: Context) {

    /**
     * Medication DAO used for database operations.
     */
    private val medicationDao = MedTrackDatabase
        .getDatabase(context)
        .medicationDao()

    /**
     * Inserts one medication into the database.
     */
    suspend fun insertMedication(medication: MedicationEntity) {
        medicationDao.insertMedication(medication)
    }

    /**
     * Inserts multiple medications into the database.
     * This is mainly used for CSV seeding.
     */
    suspend fun insertAllMedications(medications: List<MedicationEntity>) {
        medicationDao.insertAllMedications(medications)
    }

    /**
     * Gets all medications for one patient.
     */
    fun getMedicationsByPatientId(
        patientId: String
    ): Flow<List<MedicationEntity>> {
        return medicationDao.getMedicationsByPatientId(patientId)
    }

    /**
     * Gets all medications in the database.
     * This can be used later for clinician statistics.
     */
    fun getAllMedications(): Flow<List<MedicationEntity>> {
        return medicationDao.getAllMedications()
    }

    /**
     * Deletes one medication using its medication ID.
     */
    suspend fun deleteMedicationById(medicationId: Int) {
        medicationDao.deleteMedicationById(medicationId)
    }

    /**
     * Updates an existing medication record.(HD G)
     */
    suspend fun updateMedication(medication: MedicationEntity) {
        medicationDao.updateMedication(medication)
    }

    /**
     * Gets the average number of medications per patient.
     */
    suspend fun getAverageMedicationsPerPatient(): Double {
        return medicationDao.getAverageMedicationsPerPatient()
    }
}