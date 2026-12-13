package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        User::class,
        Beneficiary::class,
        LegalAidCase::class,
        CaseDocument::class,
        Appointment::class,
        ActivityLog::class,
        OrgProfile::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun beneficiaryDao(): BeneficiaryDao
    abstract fun caseDao(): CaseDao
    abstract fun documentDao(): DocumentDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun activityLogDao(): ActivityLogDao
    abstract fun orgProfileDao(): OrgProfileDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "legal_aid_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
