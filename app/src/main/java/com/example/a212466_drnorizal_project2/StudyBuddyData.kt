package com.example.a212466_drnorizal_project2

import androidx.room.Entity
import androidx.room.PrimaryKey

// To define the table structure and columns in SQLite
// autoGenerate = true Room will automatically create
// and increment the ID every time a new row is inserted
@Entity(tableName = "exams")
data class Exam(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val date: String,
    val time: String
)

@Entity(tableName = "study_tasks")
data class StudyTask(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val isDone: Boolean = false
)

@Entity(tableName = "lecture_sessions")
data class LectureSession(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val date: String,
    val isRecording: Boolean,
    val audioPath: String? = null,
    val durationMillis: Long? = null
)

@Entity(tableName = "study_notes")
data class StudyNote(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val content: String
)

data class StudyMaterial(
    val id: Int,
    val name: String,
    val type: String,
    val source: String
)

data class PracticeActivity(
    val id: Int,
    val title: String,
    val type: String
)