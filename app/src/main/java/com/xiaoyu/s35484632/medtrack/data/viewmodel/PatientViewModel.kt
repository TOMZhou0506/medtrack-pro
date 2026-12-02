package com.xiaoyu.s35484632.medtrack.data.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoyu.s35484632.medtrack.data.local.entity.PatientEntity
import com.xiaoyu.s35484632.medtrack.repository.PatientRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * ViewModel for managing patient-related data and UI operations.
 *
 * This class connects the UI layer with the PatientRepository.
 * The UI should not directly access the DAO or Room database.
 *
 * AndroidViewModel is used here because this app needs the application context
 * for Room database access, CSV seeding, and SharedPreferences session handling.
 *
 * @param application The application instance provided by Android.
 */
class PatientViewModel(application: Application) : AndroidViewModel(application) {

    /**
     * Repository instance for handling patient database operations.
     * The ViewModel only talks to the repository, not directly to the DAO.
     */
    private val patientRepository: PatientRepository =
        PatientRepository(application.applicationContext)

    /**
     * Flow of all patients in the database.
     * This can be used later for clinician dashboard statistics.
     */
    val allPatients: Flow<List<PatientEntity>> = patientRepository.allPatients

    /**
     * Inserts a new patient into the database.
     * This can be used when a new user signs up.
     *
     * @param patient The patient object to be inserted.
     */
    fun insertPatient(patient: PatientEntity) {
        viewModelScope.launch {
            patientRepository.insertPatient(patient)
        }
    }

    /**
     * Inserts multiple patients into the database.
     * This is mainly used when importing patients from CSV on first launch.
     *
     * @param patients A list of patient objects to be inserted.
     */
    fun insertAllPatients(patients: List<PatientEntity>) {
        viewModelScope.launch {
            patientRepository.insertAllPatients(patients)
        }
    }

    /**
     * Gets one patient by patient ID.
     *
     * @param patientId The patient ID used to search the database.
     * @param onResult Callback that returns the patient if found, otherwise null.
     */
    fun getPatientById(
        patientId: String,
        onResult: (PatientEntity?) -> Unit
    ) {
        viewModelScope.launch {
            val patient = patientRepository.getPatientById(patientId)
            onResult(patient)
        }
    }

    /**
     * Checks whether the entered patient ID and password match a database record.
     *
     * @param patientId The patient ID entered by the user.
     * @param password The password entered by the user.
     * @param onResult Callback that returns the matching patient if login succeeds.
     */
    fun login(
        patientId: String,
        password: String,
        onResult: (PatientEntity?) -> Unit
    ) {
        viewModelScope.launch {
            val patient = patientRepository.login(patientId, password)
            onResult(patient)
        }
    }

    /**
     * Finds a seeded patient for the account claiming process.
     * The patient must provide both patient ID and phone number.
     *
     * @param patientId The patient ID entered by the user.
     * @param phoneNumber The phone number entered by the user.
     * @param onResult Callback that returns the matching patient if found.
     */
    fun findPatientForClaim(
        patientId: String,
        phoneNumber: String,
        onResult: (PatientEntity?) -> Unit
    ) {
        viewModelScope.launch {
            val patient = patientRepository.findPatientForClaim(
                patientId = patientId,
                phoneNumber = phoneNumber
            )
            onResult(patient)
        }
    }

    /**
     * Updates the password for a patient after successful account claiming.
     *
     * @param patientId The ID of the patient.
     * @param password The new password to be saved.
     */
    fun updatePassword(
        patientId: String,
        password: String
    ) {
        viewModelScope.launch {
            patientRepository.updatePassword(
                patientId = patientId,
                password = password
            )
        }
    }

    /**
     * Generates the next patient ID based on the largest existing patient ID.
     * For example, if the largest ID is P1010, the next one will be P1011.
     */
    fun generateNextPatientId(onResult: (String) -> Unit) {
        viewModelScope.launch {
            val patientIds = patientRepository.getAllPatientIds()

            var maxNumber = 0

            for (id in patientIds) {
                if (id.startsWith("P")) {
                    val numberPart = id.substring(1).toIntOrNull() ?: 0

                    if (numberPart > maxNumber) {
                        maxNumber = numberPart
                    }
                }
            }

            val nextPatientId = "P${maxNumber + 1}"

            onResult(nextPatientId)
        }
    }
}