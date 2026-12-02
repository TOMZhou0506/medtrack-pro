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

    fun recordsFor(patientId: String) = repository.getRecordsByPatient(patientId)
}
