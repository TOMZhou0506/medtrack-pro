package com.xiaoyu.s35484632.medtrack.data.viewmodel


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoyu.s35484632.medtrack.data.local.entity.SymptomEntity
import com.xiaoyu.s35484632.medtrack.data.repository.SymptomRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * ViewModel for managing symptom-related data and UI operations.
 *
 * This class connects the UI layer with the SymptomRepository.
 * The UI should not directly access the DAO or Room database.
 *
 * @param application The application instance provided by Android.
 */
class SymptomViewModel(application: Application) : AndroidViewModel(application) {

    /**
     * Repository instance for handling symptom database operations.
     */
    private val symptomRepository: SymptomRepository =
        SymptomRepository(application.applicationContext)

    /**
     * Gets all symptoms for one patient.
     *
     * @param patientId The ID of the logged-in patient.
     * @return A Flow emitting the patient's symptom history.
     */
    fun getSymptomsByPatientId(patientId: String): Flow<List<SymptomEntity>> {
        return symptomRepository.getSymptomsByPatientId(patientId)
    }

    /**
     * Gets all symptom records in the database.
     * This can be used later for clinician dashboard statistics.
     */
    fun getAllSymptoms(): Flow<List<SymptomEntity>> {
        return symptomRepository.getAllSymptoms()
    }

    /**
     * Inserts one symptom record into the database.
     *
     * @param symptom The symptom object to be inserted.
     */
    fun insertSymptom(symptom: SymptomEntity) {
        viewModelScope.launch {
            symptomRepository.insertSymptom(symptom)
        }
    }

    /**
     * Inserts multiple symptom records into the database.
     * This is mainly used when importing symptoms from CSV on first launch.
     *
     * @param symptoms The list of symptoms to be inserted.
     */
    fun insertAllSymptoms(symptoms: List<SymptomEntity>) {
        viewModelScope.launch {
            symptomRepository.insertAllSymptoms(symptoms)
        }
    }

    /**
     * Deletes one symptom record by symptom ID.
     *
     * @param symptomId The ID of the symptom record to be deleted.
     */
    fun deleteSymptomById(symptomId: Int) {
        viewModelScope.launch {
            symptomRepository.deleteSymptomById(symptomId)
        }
    }
}