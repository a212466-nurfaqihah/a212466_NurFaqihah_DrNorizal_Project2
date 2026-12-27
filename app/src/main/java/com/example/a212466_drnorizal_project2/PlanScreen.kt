package com.example.a212466_drnorizal_project2

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// ==========================================
// HELPER FUNCTIONS
// ==========================================

fun getFileName(context: Context, uri: Uri): String {
    var name: String? = null

    try {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0 && cursor.moveToFirst()) {
                name = cursor.getString(index)
            }
        }
    } catch (e: Exception) {
        // ignore, use fallback name below
    }

    return name ?: uri.lastPathSegment ?: "Selected file"
}

fun openMaterial(context: Context, material: StudyMaterial): Boolean {
    return try {
        val intent = Intent(Intent.ACTION_VIEW)

        if (material.type == "File") {
            val uri = Uri.parse(material.source)
            intent.setDataAndType(uri, context.contentResolver.getType(uri) ?: "*/*")
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } else {
            val link = if (material.source.startsWith("http")) {
                material.source
            } else {
                "https://${material.source}"
            }
            intent.data = Uri.parse(link)
        }

        context.startActivity(intent)
        true
    } catch (e: Exception) {
        false
    }
}

fun formatUtcDate(utcMillis: Long): String {
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
    format.timeZone = TimeZone.getTimeZone("UTC")
    return format.format(Date(utcMillis))
}

fun startOfTodayUtcMillis(): Long {
    val local = Calendar.getInstance()
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    utc.clear()
    utc.set(
        local.get(Calendar.YEAR),
        local.get(Calendar.MONTH),
        local.get(Calendar.DAY_OF_MONTH)
    )
    return utc.timeInMillis
}

fun formatTime(hour: Int, minute: Int): String {
    val amPm = if (hour < 12) "AM" else "PM"
    val hour12 = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return String.format(Locale.ENGLISH, "%d:%02d %s", hour12, minute, amPm)
}

// ==========================================
// ONE MATERIAL ROW WITH OPTIONS MENU
// ==========================================

@Composable
fun MaterialItem(
    material: StudyMaterial,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onMove: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { menuExpanded = true }
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "• ${material.name}",
                modifier = Modifier.weight(1f)
            )

            Text(
                text = material.type,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Open") },
                onClick = {
                    menuExpanded = false
                    onOpen()
                }
            )
            DropdownMenuItem(
                text = { Text("Rename") },
                onClick = {
                    menuExpanded = false
                    onRename()
                }
            )
            DropdownMenuItem(
                text = { Text("Move") },
                onClick = {
                    menuExpanded = false
                    onMove()
                }
            )
            DropdownMenuItem(
                text = { Text("Delete") },
                onClick = {
                    menuExpanded = false
                    onDelete()
                }
            )
        }
    }
}

// ==========================================
// PLAN SCREEN
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanScreen(viewModel: StudyBuddyViewModel) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val exams by viewModel.exams.collectAsState()
    val studyTasks by viewModel.studyTasks.collectAsState()

    fun showMessage(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    var showExamDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var examName by remember { mutableStateOf("") }
    var examDate by remember { mutableStateOf("") }
    var examTime by remember { mutableStateOf("") }

    var showLinkDialog by remember { mutableStateOf(false) }
    var linkText by remember { mutableStateOf("") }

    var renameTarget by remember { mutableStateOf<StudyMaterial?>(null) }
    var renameInput by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<StudyMaterial?>(null) }

    var moveTarget by remember { mutableStateOf<StudyMaterial?>(null) }
    var moveStep by remember { mutableIntStateOf(0) }
    var newFolderName by remember { mutableStateOf("") }

    var newTaskText by remember { mutableStateOf("") }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
                // some providers do not allow persistable permission
            }

            val fileName = getFileName(context, it)

            viewModel.addStudyMaterial(
                StudyMaterial(
                    id = System.currentTimeMillis().toInt(),
                    name = fileName,
                    type = "File",
                    source = it.toString()
                )
            )

            showMessage("\"$fileName\" uploaded successfully")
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
                text = "Study Plan",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Organise your study materials and exam schedule.",
                style = MaterialTheme.typography.bodyMedium
            )

            // ==========================================
            // UPLOAD MATERIAL
            // ==========================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Upload Study Material",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text("Add files or YouTube links to your study resources.")

                    Button(
                        onClick = {
                            filePicker.launch(
                                arrayOf(
                                    "application/pdf",
                                    "application/msword",
                                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                    "application/vnd.ms-powerpoint",
                                    "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                                    "audio/*",
                                    "video/*"
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Upload File (PDF, Docs, Slides, Audio, Video)")
                    }

                    OutlinedButton(
                        onClick = {
                            linkText = ""
                            showLinkDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add YouTube Link")
                    }
                }
            }

            // ==========================================
            // MY MATERIALS
            // ==========================================
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "My Materials",
                        style = MaterialTheme.typography.titleLarge
                    )

                    if (viewModel.studyMaterials.isEmpty()) {
                        Text("No study materials added yet.")
                    } else {
                        Text(
                            text = "Tap a material for options.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        val unfiled = viewModel.studyMaterials.filter {
                            viewModel.materialFolders[it.id] == null
                        }

                        unfiled.forEach { material ->
                            MaterialItem(
                                material = material,
                                onOpen = {
                                    if (!openMaterial(context, material)) {
                                        showMessage("Cannot open this material")
                                    }
                                },
                                onRename = {
                                    renameInput = material.name
                                    renameTarget = material
                                },
                                onMove = {
                                    moveTarget = material
                                    moveStep = 1
                                },
                                onDelete = { deleteTarget = material }
                            )
                        }

                        viewModel.folders.forEach { folder ->
                            val inFolder = viewModel.studyMaterials.filter {
                                viewModel.materialFolders[it.id] == folder
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "\uD83D\uDCC1 $folder (${inFolder.size})",
                                style = MaterialTheme.typography.titleMedium
                            )

                            if (inFolder.isEmpty()) {
                                Text(
                                    text = "Empty folder",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            inFolder.forEach { material ->
                                MaterialItem(
                                    material = material,
                                    onOpen = {
                                        if (!openMaterial(context, material)) {
                                            showMessage("Cannot open this material")
                                        }
                                    },
                                    onRename = {
                                        renameInput = material.name
                                        renameTarget = material
                                    },
                                    onMove = {
                                        moveTarget = material
                                        moveStep = 1
                                    },
                                    onDelete = { deleteTarget = material }
                                )
                            }
                        }
                    }
                }
            }

            // ==========================================
            // STUDY TASKS (TO-DO LIST)
            // ==========================================
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val doneCount = studyTasks.count { it.isDone }

                    Text(
                        text = "Study Tasks",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = if (studyTasks.isEmpty()) {
                            "Add tasks you need to finish."
                        } else {
                            "$doneCount of ${studyTasks.size} tasks completed"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newTaskText,
                            onValueChange = { newTaskText = it },
                            label = { Text("New task") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )

                        Button(
                            onClick = {
                                if (newTaskText.isNotBlank()) {
                                    viewModel.addStudyTask(newTaskText)
                                    newTaskText = ""
                                }
                            }
                        ) {
                            Text("Add")
                        }
                    }

                    studyTasks.forEach { task ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = task.isDone,
                                onCheckedChange = { viewModel.toggleStudyTask(task) }
                            )

                            Text(
                                text = task.title,
                                modifier = Modifier.weight(1f),
                                textDecoration = if (task.isDone) {
                                    TextDecoration.LineThrough
                                } else {
                                    TextDecoration.None
                                },
                                color = if (task.isDone) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )

                            TextButton(onClick = { viewModel.deleteStudyTask(task) }) {
                                Text("Delete")
                            }
                        }
                    }
                }
            }

            // ==========================================
            // EXAM DATES
            // ==========================================
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Exam Dates",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text("Keep track of your upcoming examinations.")

                    Button(
                        onClick = { showExamDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add Exam")
                    }

                    if (exams.isEmpty()) {
                        Text("No exams added yet.")
                    } else {
                        exams.forEach { exam ->
                            val daysLeft = calculateDaysLeft(exam.date)

                            val daysText = when {
                                daysLeft == null -> ""
                                daysLeft > 1 -> " • $daysLeft days remaining"
                                daysLeft == 1 -> " • 1 day remaining"
                                daysLeft == 0 -> " • Exam is today!"
                                else -> " • Exam has passed"
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = exam.name,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "${exam.date}, ${exam.time}$daysText",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                TextButton(onClick = { viewModel.deleteExam(exam) }) {
                                    Text("Delete")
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

    // ==========================================
    // ADD EXAM DIALOG (calendar + clock)
    // ==========================================
    if (showExamDialog) {
        AlertDialog(
            onDismissRequest = { showExamDialog = false },
            title = { Text("Add Exam") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = examName,
                        onValueChange = { examName = it },
                        label = { Text("Exam Name") },
                        singleLine = true
                    )

                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (examDate.isBlank()) "Select exam date"
                            else "Date: $examDate"
                        )
                    }

                    OutlinedButton(
                        onClick = { showTimePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (examTime.isBlank()) "Select exam time"
                            else "Time: $examTime"
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (examName.isBlank() || examDate.isBlank() || examTime.isBlank()) {
                            showMessage("Please fill in the exam name, date and time")
                        } else {
                            viewModel.addExam(
                                Exam(
                                    name = examName.trim(),
                                    date = examDate,
                                    time = examTime
                                )
                            )

                            examName = ""
                            examDate = ""
                            examTime = ""
                            showExamDialog = false
                            showMessage("Exam added")
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        examName = ""
                        examDate = ""
                        examTime = ""
                        showExamDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis >= startOfTodayUtcMillis()
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            examDate = formatUtcDate(it)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = 9,
            initialMinute = 0,
            is24Hour = false
        )

        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select exam time") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        examTime = formatTime(
                            timePickerState.hour,
                            timePickerState.minute
                        )
                        showTimePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // ==========================================
    // YOUTUBE LINK DIALOG
    // ==========================================
    if (showLinkDialog) {
        AlertDialog(
            onDismissRequest = { showLinkDialog = false },
            title = { Text("Add YouTube Link") },
            text = {
                OutlinedTextField(
                    value = linkText,
                    onValueChange = { linkText = it },
                    label = { Text("Paste link here") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (linkText.isNotBlank()) {
                            viewModel.addStudyMaterial(
                                StudyMaterial(
                                    id = System.currentTimeMillis().toInt(),
                                    name = "YouTube link",
                                    type = "YouTube",
                                    source = linkText.trim()
                                )
                            )
                            showLinkDialog = false
                            linkText = ""
                            showMessage("YouTube link added successfully")
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLinkDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // ==========================================
    // RENAME MATERIAL DIALOG
    // ==========================================
    renameTarget?.let { material ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename material") },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    label = { Text("New name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (renameInput.isNotBlank()) {
                            viewModel.renameStudyMaterial(material, renameInput)
                            renameTarget = null
                            showMessage("Material renamed")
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

    // ==========================================
    // DELETE MATERIAL DIALOG
    // ==========================================
    deleteTarget?.let { material ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete material") },
            text = { Text("Are you sure you want to delete \"${material.name}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteStudyMaterial(material)
                        deleteTarget = null
                        showMessage("Material deleted")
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

    // ==========================================
    // MOVE MATERIAL TO FOLDER
    // ==========================================
    moveTarget?.let { material ->

        if (moveStep == 1) {
            AlertDialog(
                onDismissRequest = {
                    moveTarget = null
                    moveStep = 0
                },
                title = { Text("Move \"${material.name}\"") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                newFolderName = ""
                                moveStep = 2
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Add new folder")
                        }

                        OutlinedButton(
                            onClick = { moveStep = 3 },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Add to existing folder")
                        }

                        if (viewModel.materialFolders[material.id] != null) {
                            TextButton(
                                onClick = {
                                    viewModel.removeMaterialFromFolder(material.id)
                                    moveTarget = null
                                    moveStep = 0
                                    showMessage("Removed from folder")
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Remove from folder")
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(
                        onClick = {
                            moveTarget = null
                            moveStep = 0
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (moveStep == 2) {
            AlertDialog(
                onDismissRequest = { moveStep = 1 },
                title = { Text("Add new folder") },
                text = {
                    OutlinedTextField(
                        value = newFolderName,
                        onValueChange = { newFolderName = it },
                        label = { Text("Folder name") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (newFolderName.isNotBlank()) {
                                viewModel.addFolderAndMove(newFolderName, material.id)
                                showMessage("Moved to folder \"${newFolderName.trim()}\"")
                                newFolderName = ""
                                moveTarget = null
                                moveStep = 0
                            }
                        }
                    ) {
                        Text("Create & Move")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { moveStep = 1 }) {
                        Text("Back")
                    }
                }
            )
        }

        if (moveStep == 3) {
            AlertDialog(
                onDismissRequest = { moveStep = 1 },
                title = { Text("Select folder") },
                text = {
                    if (viewModel.folders.isEmpty()) {
                        Text("No folders yet. Use \"Add new folder\" to create one.")
                    } else {
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            viewModel.folders.forEach { folder ->
                                TextButton(
                                    onClick = {
                                        viewModel.moveMaterialToFolder(material.id, folder)
                                        showMessage("Moved to folder \"$folder\"")
                                        moveTarget = null
                                        moveStep = 0
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("\uD83D\uDCC1 $folder")
                                }
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { moveStep = 1 }) {
                        Text("Back")
                    }
                }
            )
        }
    }
}