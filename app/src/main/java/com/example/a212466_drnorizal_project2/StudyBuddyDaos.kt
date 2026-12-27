package com.example.a212466_drnorizal_project2

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// To defines the sql queries and the database operations
@Dao
interface ExamDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(exam: Exam)

    @Query("SELECT * FROM exams ORDER BY date ASC")
    fun getAll(): Flow<List<Exam>>

    @Delete
    suspend fun delete(exam: Exam)
}

@Dao
interface StudyTaskDao {

    @Query("SELECT * FROM study_tasks ORDER BY id ASC")
    fun getAllTasks(): Flow<List<StudyTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: StudyTask)

    @Update
    suspend fun update(task: StudyTask)

    @Delete
    suspend fun delete(task: StudyTask)
}

@Dao
interface LectureSessionDao {

    @Query("SELECT * FROM lecture_sessions ORDER BY id DESC")
    fun getAllSessions(): Flow<List<LectureSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: LectureSession): Long

    @Update
    suspend fun update(session: LectureSession)

    @Delete
    suspend fun delete(session: LectureSession)
}

@Dao
interface StudyNoteDao {

    @Query("SELECT * FROM study_notes ORDER BY id DESC")
    fun getAllNotes(): Flow<List<StudyNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: StudyNote)

    @Update
    suspend fun update(note: StudyNote)

    @Delete
    suspend fun delete(note: StudyNote)
}