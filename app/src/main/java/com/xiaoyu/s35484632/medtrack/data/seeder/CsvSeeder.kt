package com.xiaoyu.s35484632.medtrack.data.seeder
import android.content.Context
import com.xiaoyu.s35484632.medtrack.data.local.database.MedTrackDatabase
import com.xiaoyu.s35484632.medtrack.data.local.entity.MedicationEntity
import com.xiaoyu.s35484632.medtrack.data.local.entity.PatientEntity
import com.xiaoyu.s35484632.medtrack.data.local.entity.SymptomEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.util.Log

object CsvSeeder {
    private const val PREFS_NAME = "medtrack_prefs"
    private const val DB_SEEDED_KEY = "db_seeded"

    suspend fun seedDatabaseIfNeeded(context: Context) {
        withContext(Dispatchers.IO) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val alreadySeeded = prefs.getBoolean(DB_SEEDED_KEY, false)
            if (alreadySeeded) {
                Log.d("CsvSeeder", "Database already seeded")
                return@withContext
            }
            Log.d("CsvSeeder", "Seeding started")
            val database = MedTrackDatabase.getDatabase(context)
            val patients = readPatientsFromCsv(context)
            val medications = readMedicationsFromCsv(context)
            val symptoms = readSymptomsFromCsv(context)
            database.patientDao().insertAllPatients(patients)
            database.medicationDao().insertAllMedications(medications)
            database.symptomDao().insertAllSymptoms(symptoms)
            prefs.edit()
                .putBoolean(DB_SEEDED_KEY, true)
                .apply()
            Log.d("CsvSeeder", "Seeding finished")
        }

    }

    private fun readPatientsFromCsv(context: Context): List<PatientEntity> {
        val patients = mutableListOf<PatientEntity>()
        context.assets.open("patients.csv").bufferedReader().useLines { lines ->
            lines.drop(1).forEach { line ->
                val values = line.split(",")
                if (values.size >= 3) {
                    patients.add(
                        PatientEntity(
                            patientId = values[0].trim(),
                            phoneNumber = values[1].trim(),
                            name = values[2].trim(),
                            password = null
                        )
                    )
                }
            }
        }

        return patients
    }

    private fun readMedicationsFromCsv(context: Context): List<MedicationEntity> {
        val medications = mutableListOf<MedicationEntity>()
        context.assets.open("medications.csv").bufferedReader().useLines { lines ->
            lines.drop(1).forEach { line ->
                val values = line.split(",")
                if (values.size >= 7) {
                    medications.add(
                        MedicationEntity(
                            patientId = values[0].trim(),
                            medicationName = values[1].trim(),
                            dosage = values[2].trim(),
                            frequency = values[3].trim(),
                            scheduledTime = values[4].trim(),
                            medicationType = values[5].trim(),
                            notes = values[6].trim()
                        )
                    )
                }
            }
        }
        return medications
    }
    private fun readSymptomsFromCsv(context: Context): List<SymptomEntity> {
        val symptoms = mutableListOf<SymptomEntity>()
        context.assets.open("symptoms.csv").bufferedReader().useLines { lines ->
            lines.drop(1).forEach { line ->
                val values = line.split(",")
                if (values.size >= 5) {
                    symptoms.add(
                        SymptomEntity(
                            patientId = values[0].trim(),
                            category = values[1].trim(),
                            severity = values[2].trim().toIntOrNull() ?: 0,
                            notes = values[3].trim(),
                            dateTime = values[4].trim()
                        )
                    )
                }
            }
        }
        return symptoms
    }
}



