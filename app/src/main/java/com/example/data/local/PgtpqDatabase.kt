package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.*

@Database(
    entities = [
        Student::class,
        Grade::class,
        Attendance::class,
        Alumni::class,
        GuestInquiry::class,
        AppSetting::class,
        AcademicSchedule::class,
        Lecturer::class,
        NewsItem::class,
        BannerItem::class,
        CurriculumItem::class
    ],
    version = 8,
    exportSchema = false
)
abstract class PgtpqDatabase : RoomDatabase() {

    abstract fun pgtpqDao(): PgtpqDao

    companion object {
        @Volatile
        private var INSTANCE: PgtpqDatabase? = null

        fun getDatabase(context: Context): PgtpqDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PgtpqDatabase::class.java,
                    "pgtpq_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
