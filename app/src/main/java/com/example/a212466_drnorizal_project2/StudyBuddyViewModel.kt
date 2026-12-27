package com.example.a212466_drnorizal_project2

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PracticeResult(
    val activity: String,
    val score: Int,
    val total: Int,
    val date: String
)

class StudyBuddyViewModel(
    private val examRepository: ExamRepository,
    private val taskRepository: StudyTaskRepository,
    private val lectureRepository: LectureSessionRepository,
    private val noteRepository: StudyNoteRepository
) : ViewModel() {

    val studyMaterials = mutableStateListOf<StudyMaterial>()

    val exams: StateFlow<List<Exam>> = examRepository.allExams
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val studyTasks: StateFlow<List<StudyTask>> = taskRepository.allTasks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val lectureSessions: StateFlow<List<LectureSession>> = lectureRepository.allSessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val notes: StateFlow<List<StudyNote>> = noteRepository.allNotes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val practiceActivities = mutableStateListOf<PracticeActivity>()
    val quizScores = mutableStateListOf<Int>()
    val practiceResults = mutableStateListOf<PracticeResult>()

    fun addPracticeResult(activity: String, score: Int, total: Int) {
        practiceResults.add(
            PracticeResult(
                activity = activity,
                score = score,
                total = total,
                date = SimpleDateFormat("dd/MM/yyyy, hh:mm a", Locale.getDefault()).format(Date())
            )
        )
    }

    val folders = mutableStateListOf<String>()
    val materialFolders = mutableStateMapOf<Int, String>()

    fun addQuizScore(score: Int) {
        quizScores.add(score)
    }

    // ---------------- STUDY MATERIALS ----------------

    fun addStudyMaterial(material: StudyMaterial) {
        studyMaterials.add(material)
    }

    fun deleteStudyMaterial(material: StudyMaterial) {
        studyMaterials.removeAll { it.id == material.id }
        materialFolders.remove(material.id)
    }

    fun renameStudyMaterial(material: StudyMaterial, newName: String) {
        val index = studyMaterials.indexOfFirst { it.id == material.id }
        if (index != -1 && newName.isNotBlank()) {
            studyMaterials[index] = studyMaterials[index].copy(name = newName.trim())
        }
    }

    fun addFolderAndMove(folderName: String, materialId: Int) {
        val trimmed = folderName.trim()
        if (trimmed.isBlank()) return

        val existing = folders.firstOrNull { it.equals(trimmed, ignoreCase = true) }
        val finalName = existing ?: trimmed.also { folders.add(it) }
        materialFolders[materialId] = finalName
    }

    fun moveMaterialToFolder(materialId: Int, folderName: String) {
        materialFolders[materialId] = folderName
    }

    fun removeMaterialFromFolder(materialId: Int) {
        materialFolders.remove(materialId)
    }

    // ---------------- EXAMS (ROOM) ----------------

    fun addExam(exam: Exam) {
        viewModelScope.launch {
            examRepository.insert(exam)
        }
    }

    fun deleteExam(exam: Exam) {
        viewModelScope.launch {
            examRepository.delete(exam)
        }
    }

    // ---------------- STUDY TASKS (ROOM) ----------------

    fun addStudyTask(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            taskRepository.insert(StudyTask(title = title.trim()))
        }
    }

    fun toggleStudyTask(task: StudyTask) {
        viewModelScope.launch {
            taskRepository.update(task.copy(isDone = !task.isDone))
        }
    }

    fun deleteStudyTask(task: StudyTask) {
        viewModelScope.launch {
            taskRepository.delete(task)
        }
    }

    // ---------------- LECTURE RECORDING (ROOM + AUDIO FILE) ----------------

    private var activeSession: LectureSession? = null
    private var activeAudioFile: File? = null

    var recordingStartMillis by mutableLongStateOf(0L)
        private set

    var playingLectureId by mutableStateOf<Int?>(null)
        private set

    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null

    @Suppress("DEPRECATION")
    private fun createRecorder(context: Context): MediaRecorder {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            MediaRecorder()
        }
    }

    fun startLectureRecording(context: Context, title: String): Boolean {
        if (recorder != null) return false
        stopPlayback()

        val folder = File(context.filesDir, "lectures")
        folder.mkdirs()
        val tempId = System.currentTimeMillis()
        val file = File(folder, "lecture_$tempId.m4a")

        val newRecorder = createRecorder(context)
        return try {
            newRecorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            newRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            newRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            newRecorder.setAudioEncodingBitRate(128000)
            newRecorder.setAudioSamplingRate(44100)
            newRecorder.setOutputFile(file.absolutePath)
            newRecorder.prepare()
            newRecorder.start()

            val startMillis = System.currentTimeMillis()
            val formattedDate = SimpleDateFormat("dd/MM/yyyy, hh:mm a", Locale.getDefault())
                .format(Date(startMillis))

            val initialSession = LectureSession(
                title = title.trim(),
                date = formattedDate,
                isRecording = true,
                audioPath = file.absolutePath,
                durationMillis = null
            )

            recorder = newRecorder
            recordingStartMillis = startMillis
            activeAudioFile = file
            activeSession = initialSession

            viewModelScope.launch {
                val insertedId = lectureRepository.insert(initialSession).toInt()
                activeSession = initialSession.copy(id = insertedId)
            }
            true
        } catch (e: Exception) {
            try {
                newRecorder.release()
            } catch (ignored: Exception) {
            }
            file.delete()
            activeSession = null
            activeAudioFile = null
            false
        }
    }

    fun stopLectureRecording(session: LectureSession): Boolean {
        val activeRecorder = recorder ?: return false
        val duration = System.currentTimeMillis() - recordingStartMillis
        recorder = null

        val saved = try {
            activeRecorder.stop()
            true
        } catch (e: RuntimeException) {
            false
        }

        try {
            activeRecorder.release()
        } catch (ignored: Exception) {
        }

        val targetSession = if (session.id != 0) session else activeSession ?: session
        val audioFilePath = targetSession.audioPath ?: activeAudioFile?.absolutePath
        activeSession = null
        activeAudioFile = null

        if (!saved || duration < 500L) {
            audioFilePath?.let { File(it).delete() }
            viewModelScope.launch {
                lectureRepository.delete(targetSession)
            }
            return false
        }

        viewModelScope.launch {
            lectureRepository.update(
                targetSession.copy(
                    isRecording = false,
                    audioPath = audioFilePath,
                    durationMillis = duration
                )
            )
        }
        return true
    }

    fun renameLectureSession(session: LectureSession, newTitle: String) {
        if (newTitle.isBlank()) return
        viewModelScope.launch {
            lectureRepository.update(session.copy(title = newTitle.trim()))
        }
    }

    fun deleteLectureSession(session: LectureSession) {
        if (playingLectureId == session.id) {
            stopPlayback()
        }
        session.audioPath?.let { File(it).delete() }
        viewModelScope.launch {
            lectureRepository.delete(session)
        }
    }

    fun togglePlayback(session: LectureSession) {
        if (playingLectureId == session.id) {
            stopPlayback()
            return
        }
        stopPlayback()

        val path = session.audioPath ?: return
        if (!File(path).exists()) return

        val newPlayer = MediaPlayer()
        try {
            newPlayer.setDataSource(path)
            newPlayer.prepare()
            newPlayer.setOnCompletionListener { stopPlayback() }
            newPlayer.start()

            player = newPlayer
            playingLectureId = session.id
        } catch (e: Exception) {
            try {
                newPlayer.release()
            } catch (ignored: Exception) {
            }
            player = null
            playingLectureId = null
        }
    }

    fun stopPlayback() {
        try {
            player?.stop()
        } catch (ignored: Exception) {
        }
        player?.release()
        player = null
        playingLectureId = null
    }

    override fun onCleared() {
        super.onCleared()
        communityListener?.remove()
        communityListener = null
        stopPlayback()
        try {
            recorder?.stop()
        } catch (ignored: RuntimeException) {
        }
        recorder?.release()
        recorder = null
    }

    // ---------------- NOTES (ROOM) ----------------

    fun addNote(note: StudyNote) {
        viewModelScope.launch {
            noteRepository.insert(note.copy(id = 0))
        }
    }

    fun deleteNote(note: StudyNote) {
        viewModelScope.launch {
            noteRepository.delete(note)
        }
    }

    fun updateNote(updatedNote: StudyNote) {
        viewModelScope.launch {
            noteRepository.update(updatedNote)
        }
    }

    // ---------------- PRACTICE ----------------

    fun addPracticeActivity(activity: PracticeActivity) {
        practiceActivities.add(activity)
    }

    // ---------------- CLOUD: FIREBASE FIRESTORE ----------------

    private val communityRepository = CommunityRepository()
    private var communityListener: ListenerRegistration? = null

    private val _communityPosts = MutableStateFlow<List<CommunityPost>>(emptyList())
    val communityPosts: StateFlow<List<CommunityPost>> = _communityPosts.asStateFlow()

    private val _communityLoading = MutableStateFlow(true)
    val communityLoading: StateFlow<Boolean> = _communityLoading.asStateFlow()

    private val _communityError = MutableStateFlow<String?>(null)
    val communityError: StateFlow<String?> = _communityError.asStateFlow()

    init {
        startObservingCommunity()
    }

    fun startObservingCommunity() {
        _communityLoading.value = true
        _communityError.value = null
        communityListener?.remove()
        communityListener = communityRepository.observePosts(
            onUpdate = { posts ->
                _communityPosts.value = posts
                _communityLoading.value = false
                _communityError.value = null
            },
            onError = { message ->
                _communityError.value = message
                _communityLoading.value = false
            }
        )
    }

    fun shareToCommunity(
        title: String,
        content: String,
        author: String = "StudyBuddy User",
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        if (title.isBlank() || content.isBlank()) {
            onResult(false, "Please fill in both title and content")
            return
        }
        communityRepository.sharePost(title, content, author, onResult)
    }

    fun deleteCommunityPost(
        postId: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        communityRepository.deletePost(postId, onResult)
    }
}