package com.xiaoyu.s35484632.medtrack

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.xiaoyu.s35484632.medtrack.data.local.database.MedTrackDatabase
import com.xiaoyu.s35484632.medtrack.data.local.entity.*
import com.xiaoyu.s35484632.medtrack.data.repository.MedicationRepository
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class DailySummaryTest {
    @Test fun summaryFollowsMarksAndSurvivesReopening() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = "summary-test-" + UUID.randomUUID()
        fun open() = Room.databaseBuilder(context, MedTrackDatabase::class.java, file).build()
        var db = open()
        val date = LocalDate.now().toString()
        try {
            db.patientDao().insertPatient(PatientEntity("demo", "0", "Demo"))
            val repo = MedicationRepository(db)
            val med = MedicationEntity(1, "demo", "Sample", "1", "Daily", "08:00", "Tablet", "")
            repo.insertMedication(med)
            assertNull(db.medicationRecordDao().getRecordByDate("demo", date))
            repo.markTaken(med, true)
            assertEquals("Completed", db.medicationRecordDao().getRecordByDate("demo", date)?.status)
            repo.insertMedication(med.copy(medicationId = 2))
            assertEquals("Partial", db.medicationRecordDao().getRecordByDate("demo", date)?.status)
            repo.markTaken(med, false)
            db.close()
            db = open()
            val record = db.medicationRecordDao().getRecordsByPatientId("demo").first().single()
            assertEquals(0, record.takenMedications)
            assertEquals(2, record.totalMedications)
            assertEquals("Missed", record.status)
            assertFalse(db.medicationDao().getMedicationsByPatientId("demo").first().any { it.isTaken })
        } finally {
            db.close()
            context.deleteDatabase(file)
        }
    }
}
