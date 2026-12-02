package com.xiaoyu.s35484632.medtrack.data.viewmodel


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope

import com.xiaoyu.s35484632.medtrack.data.local.entity.MedCoachTipEntity
import com.xiaoyu.s35484632.medtrack.data.repository.MedCoachTipRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

import com.google.ai.client.generativeai.GenerativeModel
import com.xiaoyu.s35484632.medtrack.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.xiaoyu.s35484632.medtrack.data.repository.MedicationRepository
import com.xiaoyu.s35484632.medtrack.data.repository.SymptomRepository
import kotlinx.coroutines.flow.first
/**
 * ViewModel for managing MedCoach AI tip history.
 *
 * This class connects the UI layer with the MedCoachTipRepository.
 * The UI should not directly access the DAO or Room database.
 *
 * @param application The application instance provided by Android.
 */
class MedCoachViewModel(application: Application) : AndroidViewModel(application) {

    private val medicationRepository =
        MedicationRepository(application.applicationContext)

    private val symptomRepository =
        SymptomRepository(application.applicationContext)
    /**
     * Repository instance for handling AI tip database operations.
     */
    private val medCoachTipRepository: MedCoachTipRepository =
        MedCoachTipRepository(application.applicationContext)

    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    private val _latestTip = MutableStateFlow<String?>(null)
    val latestTip: StateFlow<String?> = _latestTip
    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating
    private val _errorMessage = MutableStateFlow<String?>(null)


    val errorMessage: StateFlow<String?> = _errorMessage
    /**
     * Gets all AI-generated tips for one patient.
     *
     * @param patientId The ID of the logged-in patient.
     * @return A Flow emitting the patient's AI tip history.
     */
    fun getTipsByPatientId(patientId: String): Flow<List<MedCoachTipEntity>> {
        return medCoachTipRepository.getTipsByPatientId(patientId)
    }

    /**
     * Gets all AI-generated tips in the database.
     * This can be used later for clinician dashboard statistics or analysis.
     */
    fun getAllTips(): Flow<List<MedCoachTipEntity>> {
        return medCoachTipRepository.getAllTips()
    }

    /**
     * Inserts one AI-generated tip into the database.
     *
     * @param tip The AI tip object to be inserted.
     */
    fun insertTip(tip: MedCoachTipEntity) {
        viewModelScope.launch {
            medCoachTipRepository.insertTip(tip)
        }
    }

    /**
     * Inserts multiple AI-generated tips into the database.
     *
     * @param tips The list of AI tips to be inserted.
     */
    fun insertAllTips(tips: List<MedCoachTipEntity>) {
        viewModelScope.launch {
            medCoachTipRepository.insertAllTips(tips)
        }
    }

    /**
     * Deletes one AI-generated tip by tip ID.
     *
     * @param tipId The ID of the tip to be deleted.
     */
    fun deleteTipById(tipId: Int) {
        viewModelScope.launch {
            medCoachTipRepository.deleteTipById(tipId)
        }
    }

    /**
     * Generates a medication tip for a patient.
     *
     * @param patientId The ID of the logged-in patient.
     */
    fun generateMedicationTip(patientId: String) {
        viewModelScope.launch {
            _isGenerating.value = true
            _errorMessage.value = null
            try {
                val medications = medicationRepository
                    .getMedicationsByPatientId(patientId)
                    .first()

                val symptoms = symptomRepository
                    .getSymptomsByPatientId(patientId)
                    .first()

                val medicationText =
                    if (medications.isNotEmpty()) {
                        medications.joinToString { it.medicationName }
                    } else {
                        "No medications recorded"
                    }

                val symptomText =
                    if (symptoms.isNotEmpty()) {
                        symptoms.takeLast(3).joinToString {
                            "${it.category} (severity ${it.severity})"
                        }
                    } else {
                        "No recent symptoms recorded"
                    }
                val prompt = """
                You are a supportive medical adherence assistant.

                The patient is currently taking:
                $medicationText

                Recent symptom history:
                $symptomText

                Generate a short personalised medication adherence tip.
                Keep it supportive, practical, and under 80 words.
                """.trimIndent()
                val response = generativeModel.generateContent(prompt)

                val tipText = response.text ?: "No tip generated."

                _latestTip.value = tipText
                val tip = MedCoachTipEntity(
                    patientId = patientId,
                    tipText = tipText,
                    timestamp = System.currentTimeMillis().toString()
                )

                medCoachTipRepository.insertTip(tip)

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message ?: "Unknown error"

            } finally {

                _isGenerating.value = false
            }
        }
    }
}