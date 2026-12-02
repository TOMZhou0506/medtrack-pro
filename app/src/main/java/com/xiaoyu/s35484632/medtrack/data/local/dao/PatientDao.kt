package com.xiaoyu.s35484632.medtrack.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.xiaoyu.s35484632.medtrack.data.local.entity.PatientEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PatientDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatient(patient: PatientEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllPatients(patients: List<PatientEntity>)

    @Query("SELECT * FROM patients")
    fun getAllPatients(): Flow<List<PatientEntity>>

    @Query("SELECT * FROM patients WHERE patientId = :patientId LIMIT 1")
    suspend fun getPatientById(patientId: String): PatientEntity?

    @Query("SELECT * FROM patients WHERE patientId = :patientId AND password = :password LIMIT 1")
    suspend fun login(
        patientId: String,
        password: String
    ): PatientEntity?

    @Query("SELECT * FROM patients WHERE patientId = :patientId AND phoneNumber = :phoneNumber LIMIT 1")
    suspend fun findPatientForClaim(
        patientId: String,
        phoneNumber: String
    ): PatientEntity?

    @Query("UPDATE patients SET password = :password WHERE patientId = :patientId")
    suspend fun updatePassword(
        patientId: String,
        password: String
    )

    @Query("SELECT patientId FROM patients")
    suspend fun getAllPatientIds(): List<String>

    @Query("SELECT COUNT(*) FROM patients")
    suspend fun getTotalPatients(): Int
}