package com.xiaoyu.s35484632.medtrack.data.repository



import android.content.Context
import com.xiaoyu.s35484632.medtrack.data.local.database.MedTrackDatabase
import com.xiaoyu.s35484632.medtrack.data.local.entity.SymptomEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repository class for managing symptom data.
 *
 * This class acts as the middle layer between the ViewModel
 * and the SymptomDao.
 *
 * @param context The application context used to access the Room database.
 */
class SymptomRepository(context: Context) {

    /**
     * Symptom DAO used for database operations.
     */
    private val symptomDao = MedTrackDatabase
        .getDatabase(context)
        .symptomDao()

    /**
     * Inserts one symptom record into the database.
     */
    suspend fun insertSymptom(symptom: SymptomEntity) {
        symptomDao.insertSymptom(symptom)
    }

    /**
     * Inserts multiple symptom records into the database.
     * This is mainly used during CSV seeding.
     */
    suspend fun insertAllSymptoms(symptoms: List<SymptomEntity>) {
        symptomDao.insertAllSymptoms(symptoms)
    }

    /**
     * Gets all symptoms for one patient.
     */
    fun getSymptomsByPatientId(
        patientId: String
    ): Flow<List<SymptomEntity>> {
        return symptomDao.getSymptomsByPatientId(patientId)
    }

    /**
     * Gets all symptom records in the database.
     * This can later be used for clinician statistics.
     */
    fun getAllSymptoms(): Flow<List<SymptomEntity>> {
        return symptomDao.getAllSymptoms()
    }

    /**
     * Deletes one symptom record using its symptom ID.
     */
    suspend fun deleteSymptomById(symptomId: Int) {
        symptomDao.deleteSymptomById(symptomId)
    }

    /**
     * Gets the most common symptom category.
     */
    suspend fun getMostCommonSymptomCategory(): String? {
        return symptomDao.getMostCommonSymptomCategory()
    }

    /**
     * Gets the average symptom severity.
     */
    suspend fun getAverageSymptomSeverity(): Double? {
        return symptomDao.getAverageSymptomSeverity()
    }
}
