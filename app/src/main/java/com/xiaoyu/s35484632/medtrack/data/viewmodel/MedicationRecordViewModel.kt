package com.xiaoyu.s35484632.medtrack.data.viewmodel
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoyu.s35484632.medtrack.data.local.entity.MedicationRecordEntity
import com.xiaoyu.s35484632.medtrack.data.repository.MedicationRecordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MedicationRecordViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository =
        MedicationRecordRepository(application)

    private val _records =
        MutableStateFlow<List<MedicationRecordEntity>>(emptyList())

    val records: StateFlow<List<MedicationRecordEntity>> =
        _records

    private val _message =
        MutableStateFlow("")

    val message: StateFlow<String> =
        _message

    /**
     * Loads all medication records for the current patient.
     */
    fun loadRecords(patientId: String) {
        viewModelScope.launch {
            repository.getRecordsByPatient(patientId)
                .collect { recordList ->
                    _records.value = recordList
                }
        }
    }

    /**
     * Saves today's medication record.
     *
     * totalMedications = how many medications the patient has today
     * takenMedications = how many medications were marked as taken
     */
    fun saveTodayRecord(
        patientId: String,
        totalMedications: Int,
        takenMedications: Int
    ) {
        viewModelScope.launch {

            if (totalMedications == 0) {
                _message.value =
                    "No medications to record today"
                return@launch
            }

            val today =
                SimpleDateFormat(
                    "yyyy-MM-dd",
                    Locale.getDefault()
                ).format(Date())


            val status =
                when {
                    takenMedications == totalMedications ->
                        "Completed"

                    takenMedications > 0 ->
                        "Partial"

                    else ->
                        "Missed"
                }

            val existingRecord =
                repository.getRecordByDate(
                    patientId = patientId,
                    date = today
                )

            val record =
                if (existingRecord != null) {
                    existingRecord.copy(
                        totalMedications = totalMedications,
                        takenMedications = takenMedications,
                        status = status
                    )
                } else {
                    MedicationRecordEntity(
                        patientId = patientId,
                        date = today,
                        totalMedications = totalMedications,
                        takenMedications = takenMedications,
                        status = status
                    )
                }

            repository.insertRecord(record)

            _message.value =
                "Today's medication record saved"
        }
    }

    /**
     * Clears the message after displaying it on the screen.
     */
    fun clearMessage() {
        _message.value = ""
    }
}