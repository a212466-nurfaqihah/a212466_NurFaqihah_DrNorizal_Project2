package com.example.a212466_drnorizal_project2

import kotlinx.coroutines.flow.Flow

// Sit between viewModel and DAO
// So the viewModel can calls clean repository methods
// instead of talking directly to the database
class ExamRepository(private val examDao: ExamDao) {

    val allExams: Flow<List<Exam>> = examDao.getAll()

    suspend fun insert(exam: Exam) {
        examDao.insert(exam)
    }

    suspend fun delete(exam: Exam) {
        examDao.delete(exam)
    }
}

class StudyTaskRepository(private val dao: StudyTaskDao) {

    val allTasks: Flow<List<StudyTask>> = dao.getAllTasks()

    suspend fun insert(task: StudyTask) {
        dao.insert(task)
    }

    suspend fun update(task: StudyTask) {
        dao.update(task)
    }

    suspend fun delete(task: StudyTask) {
        dao.delete(task)
    }
}

class LectureSessionRepository(private val dao: LectureSessionDao) {

    val allSessions: Flow<List<LectureSession>> = dao.getAllSessions()

    suspend fun insert(session: LectureSession): Long {
        return dao.insert(session)
    }

    suspend fun update(session: LectureSession) {
        dao.update(session)
    }

    suspend fun delete(session: LectureSession) {
        dao.delete(session)
    }
}

class StudyNoteRepository(private val dao: StudyNoteDao) {

    val allNotes: Flow<List<StudyNote>> = dao.getAllNotes()

    suspend fun insert(note: StudyNote) {
        dao.insert(note)
    }

    suspend fun update(note: StudyNote) {
        dao.update(note)
    }

    suspend fun delete(note: StudyNote) {
        dao.delete(note)
    }
}