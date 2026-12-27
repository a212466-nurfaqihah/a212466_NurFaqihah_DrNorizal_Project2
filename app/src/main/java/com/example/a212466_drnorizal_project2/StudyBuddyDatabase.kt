package com.example.a212466_drnorizal_project2

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Holds the database instance
// Registers entities
// Exposes DOAs
@Database(
    entities = [
        Exam::class,
        StudyTask::class,
        LectureSession::class,
        StudyNote::class
    ],
    version = 2,
    exportSchema = false
)
abstract class StudyBuddyDatabase : RoomDatabase() {

    abstract fun examDao(): ExamDao
    abstract fun studyTaskDao(): StudyTaskDao
    abstract fun lectureSessionDao(): LectureSessionDao
    abstract fun studyNoteDao(): StudyNoteDao

    companion object {
        @Volatile
        private var Instance: StudyBuddyDatabase? = null

        fun getDatabase(context: Context): StudyBuddyDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    StudyBuddyDatabase::class.java,
                    "studybuddy_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { Instance = it }
            }
        }
    }
}