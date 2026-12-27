package com.example.a212466_drnorizal_project2

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class StudyBuddyViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StudyBuddyViewModel::class.java)) {
            val db = StudyBuddyDatabase.getDatabase(context.applicationContext)
            return StudyBuddyViewModel(
                examRepository = ExamRepository(db.examDao()),
                taskRepository = StudyTaskRepository(db.studyTaskDao()),
                lectureRepository = LectureSessionRepository(db.lectureSessionDao()),
                noteRepository = StudyNoteRepository(db.studyNoteDao())
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}