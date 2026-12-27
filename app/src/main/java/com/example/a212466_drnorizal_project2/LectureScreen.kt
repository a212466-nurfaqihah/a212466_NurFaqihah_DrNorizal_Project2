package com.example.a212466_drnorizal_project2

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

fun formatDuration(milliseconds: Long): String {
    val totalSeconds = milliseconds / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60

    return if (hours > 0) {
        String.format(Locale.ENGLISH, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.ENGLISH, "%02d:%02d", minutes, seconds)
    }
}

@Composable
fun LectureScreen(viewModel: StudyBuddyViewModel) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val lectureSessions by viewModel.lectureSessions.collectAsState()

    fun showMessage(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    var searchText by remember { mutableStateOf("") }
    var showStartDialog by remember { mutableStateOf(false) }
    var lectureTitle by remember { mutableStateOf("") }

    var pendingTitle by remember { mutableStateOf("") }
    var showPermissionDialog by remember { mutableStateOf(false) }

    var renameTarget by remember { mutableStateOf<LectureSession?>(null) }
    var renameInput by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<LectureSession?>(null) }

    val activeSessions = lectureSessions.filter {
        it.isRecording
    }

    val savedSessions = lectureSessions.filter {
        !it.isRecording &&
                it.title.contains(searchText, ignoreCase = true)
    }

    val hasActiveSession = activeSessions.isNotEmpty()

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(hasActiveSession) {
        if (hasActiveSession) {
            while (true) {
                nowMillis = System.currentTimeMillis()
                delay(500)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.stopPlayback() }
    }

    fun startRecording(title: String) {
        val started = viewModel.startLectureRecording(context.applicationContext, title)

        if (started) {
            showMessage("Recording started")
        } else {
            showMessage("Could not start recording. Please try again.")
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startRecording(pendingTitle)
        } else {
            showPermissionDialog = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Lecture",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Record and organise your lecture sessions.",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                label = { Text("Search lecture recordings") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (hasActiveSession) {

                Text(
                    text = "Active Sessions",
                    style = MaterialTheme.typography.titleLarge
                )

                activeSessions.forEach { session ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = session.title,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text("Started: ${session.date}")

                            Text(
                                text = "\u25CF Recording...",
                                color = Color(0xFFD32F2F),
                                style = MaterialTheme.typography.titleSmall
                            )

                            Text(
                                text = formatDuration(
                                    (nowMillis - viewModel.recordingStartMillis).coerceAtLeast(0L)
                                ),
                                style = MaterialTheme.typography.headlineMedium
                            )

                            Button(
                                onClick = {
                                    val saved = viewModel.stopLectureRecording(session)

                                    if (saved) {
                                        showMessage("Recording saved")
                                    } else {
                                        showMessage("Recording too short, so it was discarded")
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Stop Recording")
                            }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Start a New Lecture",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "Record your lecture using the microphone and listen to it again later."
                    )

                    Button(
                        onClick = { showStartDialog = true },
                        enabled = !hasActiveSession,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (hasActiveSession) "Recording in progress..."
                            else "Start a Recording"
                        )
                    }
                }
            }

            Text(
                text = "Lecture Recordings",
                style = MaterialTheme.typography.titleLarge
            )

            if (savedSessions.isEmpty()) {

                if (searchText.isBlank() && !hasActiveSession) {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "No lecture recordings yet.",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = "Start a recording and it will be saved here.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                } else if (searchText.isNotBlank()) {
                    Text("No matching lecture recordings found.")
                }

            } else {

                savedSessions.forEach { session ->

                    val isPlaying = viewModel.playingLectureId == session.id
                    val duration = session.durationMillis
                    val hasAudio = session.audioPath != null && File(session.audioPath).exists()

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = session.title,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = session.date,
                                style = MaterialTheme.typography.bodySmall
                            )

                            Text(
                                text = if (duration != null) {
                                    "Duration: ${formatDuration(duration)}"
                                } else {
                                    "Session completed"
                                },
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.togglePlayback(session) },
                                    enabled = hasAudio,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (isPlaying) "Stop" else "Play",
                                        maxLines = 1,
                                        fontSize = 14.sp
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        renameInput = session.title
                                        renameTarget = session
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "Rename",
                                        maxLines = 1,
                                        fontSize = 14.sp
                                    )
                                }

                                TextButton(
                                    onClick = { deleteTarget = session },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "Delete",
                                        maxLines = 1,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

    if (showStartDialog) {

        AlertDialog(
            onDismissRequest = { showStartDialog = false },
            title = { Text("New Lecture Recording") },
            text = {
                OutlinedTextField(
                    value = lectureTitle,
                    onValueChange = { lectureTitle = it },
                    label = { Text("Lecture Title") },
                    placeholder = { Text("e.g. Computer Networks") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (lectureTitle.isNotBlank()) {
                            val title = lectureTitle
                            lectureTitle = ""
                            showStartDialog = false

                            val hasPermission = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED

                            if (hasPermission) {
                                startRecording(title)
                            } else {
                                pendingTitle = title
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    }
                ) {
                    Text("Start")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showPermissionDialog) {

        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text("Microphone permission needed") },
            text = {
                Text(
                    "StudyBuddy needs access to the microphone to record your lectures. " +
                            "Please allow the Microphone permission in the app settings."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionDialog = false

                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        )
                        context.startActivity(intent)
                    }
                ) {
                    Text("Open Settings")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    renameTarget?.let { session ->

        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename recording") },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    label = { Text("New title") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (renameInput.isNotBlank()) {
                            viewModel.renameLectureSession(session, renameInput)
                            renameTarget = null
                            showMessage("Recording renamed")
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    deleteTarget?.let { session ->

        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete recording") },
            text = {
                Text("Are you sure you want to delete \"${session.title}\"? The audio file will also be deleted.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteLectureSession(session)
                        deleteTarget = null
                        showMessage("Recording deleted")
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}