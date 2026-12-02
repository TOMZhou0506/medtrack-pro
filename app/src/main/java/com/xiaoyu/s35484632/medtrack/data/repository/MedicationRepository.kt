package com.xiaoyu.s35484632.medtrack.data.repository

import android.content.Context
import androidx.room.withTransaction
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import com.xiaoyu.s35484632.medtrack.data.local.entity.MedicationRecordEntity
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
class MedicationRepository internal constructor(private val db: MedTrackDatabase) {
    constructor(context: Context) : this(MedTrackDatabase.getDatabase(context))

    /**
     * Medication DAO used for database operations.
     */
    private val medicationDao = db.medicationDao()

    suspend fun markTaken(medication: MedicationEntity, taken: Boolean) = db.withTransaction {
        val date = LocalDate.now().toString()
        if (medicationDao.mark(medication.patientId, medication.medicationId, taken, date.takeIf { taken }) > 0) {
            refreshSummary(medication.patientId, date)
        }
    }

    private suspend fun refreshSummary(patient: String, date: String) {
        val list = medicationDao.getMedicationsByPatientId(patient).first()
        val taken = list.count { it.isTaken && it.takenDate == date }
        val previous = db.medicationRecordDao().getRecordByDate(patient, date)
        val status = when (taken) {
            0 -> "Missed"
            list.size -> "Completed"
            else -> "Partial"
        }
        db.medicationRecordDao().insertRecord(MedicationRecordEntity(
            recordId = previous?.recordId ?: 0, patientId = patient, date = date,
            totalMedications = list.size, takenMedications = taken, status = status
        ))
    }

    /**
     * Inserts one medication into the database.
     */
    suspend fun insertMedication(medication: MedicationEntity) {
        db.withTransaction {
            medicationDao.insertMedication(medication)
            val date = LocalDate.now().toString()
            if (db.medicationRecordDao().getRecordByDate(medication.patientId, date) != null) {
                refreshSummary(medication.patientId, date)
            }
        }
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
