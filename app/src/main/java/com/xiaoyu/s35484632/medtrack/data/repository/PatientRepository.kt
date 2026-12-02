package com.xiaoyu.s35484632.medtrack.repository

import android.content.Context
import com.xiaoyu.s35484632.medtrack.data.local.database.MedTrackDatabase
import com.xiaoyu.s35484632.medtrack.data.local.entity.PatientEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repository class for managing patient data.
 *
 * The repository is the middle layer between the ViewModel and the DAO.
 * The ViewModel calls the repository, and the repository calls the DAO.
 *
 * @param context The application context used to access the Room database.
 */
class PatientRepository(context: Context) {

    /**
     * Patient DAO used to perform database operations.
     */
    private val patientDao = MedTrackDatabase
        .getDatabase(context)
        .patientDao()

    /**
     * Flow of all patients in the database.
     */
    val allPatients: Flow<List<PatientEntity>> = patientDao.getAllPatients()

    /**
     * Inserts one patient into the database.
     */
    suspend fun insertPatient(patient: PatientEntity) {
        patientDao.insertPatient(patient)
    }

    /**
     * Inserts multiple patients into the database.
     * This is used for CSV seeding.
     */
    suspend fun insertAllPatients(patients: List<PatientEntity>) {
        patientDao.insertAllPatients(patients)
    }

    /**
     * Gets one patient by patient ID.
     */
    suspend fun getPatientById(patientId: String): PatientEntity? {
        return patientDao.getPatientById(patientId)
    }
    /**
     * Gets all patient IDs from the database.
     * This is used to generate the next PatientID for new users.
     */
    suspend fun getAllPatientIds(): List<String> {
        return patientDao.getAllPatientIds()
    }

    /**
     * Checks login credentials.
     */
    suspend fun login(
        patientId: String,
        password: String
    ): PatientEntity? {
        return patientDao.login(patientId, password)
    }

    /**
     * Finds a patient for first-time account claiming.
     */
    suspend fun findPatientForClaim(
        patientId: String,
        phoneNumber: String
    ): PatientEntity? {
        return patientDao.findPatientForClaim(
            patientId = patientId,
            phoneNumber = phoneNumber
        )
    }

    /**
     * Updates a patient's password.
     */
    suspend fun updatePassword(
        patientId: String,
        password: String
    ) {
        patientDao.updatePassword(
            patientId = patientId,
            password = password
        )
    }

    /**
     * Gets the total number of patients in the database.
     */
    suspend fun getTotalPatients(): Int {
        return patientDao.getTotalPatients()
    }
}