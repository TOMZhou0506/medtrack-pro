package com.xiaoyu.s35484632.medtrack.data.viewmodel

import com.xiaoyu.s35484632.medtrack.data.repository.MedicationRepository



import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoyu.s35484632.medtrack.data.local.entity.MedicationEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import com.xiaoyu.s35484632.medtrack.data.viewmodel.MedicationViewModel

/**
 * ViewModel for managing medication-related data and UI operations.
 *
 * This class connects the UI layer with the MedicationRepository.
 * The UI should not directly access the DAO or Room database.
 *
 * @param application The application instance provided by Android.
 */
class MedicationViewModel(application: Application) : AndroidViewModel(application) {

    /**
     * Repository instance for handling medication database operations.
     */
    private val medicationRepository: MedicationRepository =
        MedicationRepository(application.applicationContext)

    /**
     * Gets all medications for one patient.
     *
     * @param patientId The ID of the logged-in patient.
     * @return A Flow emitting the patient's medication list.
     */

    fun getMedicationsByPatientId(patientId: String): Flow<List<MedicationEntity>> {
        return medicationRepository.getMedicationsByPatientId(patientId)
    }

    /**
     * Gets all medications in the database.
     * This can be used later for clinician dashboard statistics.
     *
     * @return A Flow emitting all medication records.
     */
    fun getAllMedications(): Flow<List<MedicationEntity>> {
        return medicationRepository.getAllMedications()
    }

    /**
     * Inserts one medication into the database.
     *
     * @param medication The medication object to be inserted.
     */
    fun insertMedication(medication: MedicationEntity) {
        viewModelScope.launch {
            medicationRepository.insertMedication(medication)
        }
    }

    /**
     * Inserts multiple medications into the database.
     * This is mainly used when importing medications from CSV on first launch.
     *
     * @param medications The list of medications to be inserted.
     */
    fun insertAllMedications(medications: List<MedicationEntity>) {
        viewModelScope.launch {
            medicationRepository.insertAllMedications(medications)
        }
    }

    /**
     * Deletes one medication by medication ID.
     *
     * @param medicationId The ID of the medication to be deleted.
     */
    fun deleteMedicationById(medicationId: Int) {
        viewModelScope.launch {
            medicationRepository.deleteMedicationById(medicationId)
        }
    }


    /**
     * Updates the taken status of one medication.
     */
    fun updateTakenStatus(
        medication: MedicationEntity,
        isTaken: Boolean
    ) {
        viewModelScope.launch {
            val today =
                java.time.LocalDate.now().toString()

            val updatedMedication =
                medication.copy(
                    isTaken = isTaken,
                    takenDate = if (isTaken) today else null
                )
            medicationRepository.updateMedication(updatedMedication)
        }
    }
}