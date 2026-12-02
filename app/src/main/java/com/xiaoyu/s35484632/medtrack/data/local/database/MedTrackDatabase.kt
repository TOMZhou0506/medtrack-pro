package com.xiaoyu.s35484632.medtrack.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.xiaoyu.s35484632.medtrack.data.local.dao.*
import com.xiaoyu.s35484632.medtrack.data.local.entity.*

/**
 * Main Room database class for the MedTrack application.
 *
 * This class provides access to all DAOs in the app.
 * Room automatically generates the implementation at compile time.
 */
@Database(
    entities = [
        PatientEntity::class,
        MedicationEntity::class,
        SymptomEntity::class,
        MedCoachTipEntity::class,
        MedicationRecordEntity::class // HD I
    ],
    version = 2,
    exportSchema = false
)
abstract class MedTrackDatabase : RoomDatabase() {

    /**
     * Provides access to PatientDao.
     */
    abstract fun patientDao(): PatientDao

    /**
     * Provides access to MedicationDao.
     */
    abstract fun medicationDao(): MedicationDao

    /**
     * Provides access to SymptomDao.
     */
    abstract fun symptomDao(): SymptomDao

    /**
     * Provides access to MedCoachTipDao.
     */
    abstract fun medCoachTipDao(): MedCoachTipDao

    /**
     * Provides access to MedicationRecordDao.
     */
    abstract fun medicationRecordDao(): MedicationRecordDao

    companion object {

        /**
         * Singleton instance of the Room database.
         * Using @Volatile ensures visibility across threads.
         */
        @Volatile
        private var INSTANCE: MedTrackDatabase? = null

        /**
         * Returns the single database instance.
         * If the database does not exist, create it.
         */
        fun getDatabase(context: Context): MedTrackDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MedTrackDatabase::class.java,
                    "medtrack_database"
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }
}