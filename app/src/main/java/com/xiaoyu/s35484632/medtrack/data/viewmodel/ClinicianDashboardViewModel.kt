package com.xiaoyu.s35484632.medtrack.data.viewmodel
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoyu.s35484632.medtrack.data.local.model.ClinicianStats
import com.xiaoyu.s35484632.medtrack.data.repository.MedicationRepository

import com.xiaoyu.s35484632.medtrack.data.repository.SymptomRepository

import com.xiaoyu.s35484632.medtrack.repository.PatientRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

import com.google.ai.client.generativeai.GenerativeModel
import com.xiaoyu.s35484632.medtrack.BuildConfig
import com.xiaoyu.s35484632.medtrack.data.local.model.ClinicianInsightsState

class ClinicianDashboardViewModel(
    application: Application
) : AndroidViewModel(application) {
    private val patientRepository = PatientRepository(application)

    private val medicationRepository = MedicationRepository(application)

    private val symptomRepository = SymptomRepository(application)

    private val generativeModel =
        GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = BuildConfig.GEMINI_API_KEY
        )

    private val _stats =
        MutableStateFlow(ClinicianStats())
    val stats: StateFlow<ClinicianStats> = _stats

    private val _insightState =
        MutableStateFlow(ClinicianInsightsState())
    val insightState: StateFlow<ClinicianInsightsState> = _insightState

    fun loadStats() {
        viewModelScope.launch {

            val totalPatients =
                patientRepository.getTotalPatients()

            val averageMedications =
                medicationRepository.getAverageMedicationsPerPatient()

            val mostCommonCategory =
                symptomRepository.getMostCommonSymptomCategory()
                    ?: "Not available"

            val averageSeverity =
                symptomRepository.getAverageSymptomSeverity()
                    ?: 0.0

            _stats.value =
                ClinicianStats(
                    totalPatients = totalPatients,
                    averageMedicationsPerPatient = averageMedications,
                    mostCommonSymptomCategory = mostCommonCategory,
                    averageSymptomSeverity = averageSeverity
                )
        }
    }

    fun generateInsights() {

        viewModelScope.launch {

            try {

                _insightState.value =
                    ClinicianInsightsState(
                        isLoading = true
                    )

                val currentStats = _stats.value

                val prompt = """
                You are a healthcare data assistant.

                Based on the following aggregated patient statistics,
                generate exactly 3 short clinical observations.

                Statistics:
                Total patients: ${currentStats.totalPatients}

                Average medications per patient:
                ${currentStats.averageMedicationsPerPatient}

                Most common symptom category:
                ${currentStats.mostCommonSymptomCategory}

                Average symptom severity:
                ${currentStats.averageSymptomSeverity}

                Rules:
                - Return exactly 3 bullet points
                - Keep each insight short
                - Use simple language
                - Do not use markdown
            """.trimIndent()

                val response =
                    generativeModel.generateContent(prompt)

                val text =
                    response.text ?: "No insights generated"

                val insights =
                    text.lines()
                        .filter {
                            it.isNotBlank()
                        }

                _insightState.value =
                    ClinicianInsightsState(
                        insights = insights,
                        isLoading = false
                    )

            } catch (e: Exception) {

                _insightState.value =
                    ClinicianInsightsState(
                        errorMessage = e.message
                            ?: "Unknown error",
                        isLoading = false
                    )
            }
        }
    }
}

