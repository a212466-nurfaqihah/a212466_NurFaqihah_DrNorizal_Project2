package com.example.a212466_drnorizal_project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.a212466_drnorizal_project2.ui.theme.AppTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Search

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AppTheme(darkTheme = false) {
                StudyBuddyHomeScreen()
            }
        }
    }
}

// ==========================================
// DATE HELPERS
// ==========================================

fun getTodayText(): String {
    return SimpleDateFormat("MMM d, yyyy", Locale.ENGLISH).format(Date())
}

fun getGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good morning,"
        hour < 18 -> "Good afternoon,"
        else -> "Good evening,"
    }
}

fun calculateDaysLeft(dateString: String): Int? {
    return try {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
        format.isLenient = false
        val examDate = format.parse(dateString) ?: return null

        fun startOfDay(date: Date): Long {
            val cal = Calendar.getInstance()
            cal.time = date
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        }

        val diff = startOfDay(examDate) - startOfDay(Date())
        Math.round(diff / (24.0 * 60 * 60 * 1000)).toInt()
    } catch (e: Exception) {
        null
    }
}

@Composable
fun StudyBuddyHomeScreen() {

    val context = LocalContext.current

    val navController = rememberNavController()
    val studyBuddyViewModel: StudyBuddyViewModel = viewModel(
        factory = StudyBuddyViewModelFactory(context.applicationContext)
    )
    val exams by studyBuddyViewModel.exams.collectAsState()
    val studyTasks by studyBuddyViewModel.studyTasks.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val navigateTo: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    var userName by remember { mutableStateOf("User") }
    var isEditing by remember { mutableStateOf(false) }
    var tempNameInput by remember { mutableStateOf(userName) }

    var isGoalExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 28.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Row(verticalAlignment = Alignment.CenterVertically) {

                        Image(
                            painter = painterResource(
                                android.R.drawable.ic_menu_agenda
                            ),
                            contentDescription = "StudyBuddy Icon",
                            modifier = Modifier.size(32.dp)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "StudyBuddy",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = { navigateTo(StudyBuddyRoutes.PLAN) },
                        shape = RoundedCornerShape(24.dp),
                        contentPadding = PaddingValues(
                            horizontal = 14.dp,
                            vertical = 8.dp
                        )
                    ) {
                        Text("+ Add Material")
                    }
                }
            }
        },

        bottomBar = {
            StudyBuddyBottomNavigation(
                currentRoute = currentRoute,
                onNavigate = navigateTo
            )
        }
    ) { innerPadding ->

        StudyBuddyNavHost(
            navController = navController,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            viewModel = studyBuddyViewModel,
            homeContent = {

                val todayText = getTodayText()
                val totalTasks = studyTasks.size
                val doneTasks = studyTasks.count { it.isDone }
                val goalProgress = if (totalTasks == 0) 0f else doneTasks / totalTasks.toFloat()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                        .padding(top = 16.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {

                    // ==========================================
                    // 1. USER PROFILE
                    // ==========================================

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Box(
                                modifier = Modifier
                                    .size(65.dp)
                                    .clip(CircleShape)
                                    .background(
                                        MaterialTheme.colorScheme.primaryContainer
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(
                                        R.drawable.mainpage_removebg_preview
                                    ),
                                    contentDescription = "Profile Picture",
                                    modifier = Modifier.size(48.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {

                                Text(
                                    text = getGreeting(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 16.sp
                                )

                                if (isEditing) {

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {

                                        OutlinedTextField(
                                            value = tempNameInput,
                                            onValueChange = {
                                                tempNameInput = it
                                            },
                                            singleLine = true,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(58.dp)
                                        )

                                        TextButton(
                                            onClick = {
                                                if (tempNameInput.isNotBlank()) {
                                                    userName = tempNameInput
                                                }
                                                isEditing = false
                                            }
                                        ) {
                                            Text("Save")
                                        }
                                    }

                                } else {

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {

                                        Text(
                                            text = userName,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 26.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Image(
                                            painter = painterResource(
                                                android.R.drawable.ic_menu_edit
                                            ),
                                            contentDescription = "Edit Name",
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clickable {
                                                    tempNameInput = userName
                                                    isEditing = true
                                                }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // ==========================================
                    // 2. DAILY STUDY GOAL
                    // ==========================================

                    ElevatedCard(
                        onClick = { isGoalExpanded = !isGoalExpanded },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 5.dp)
                    ) {

                        Column(
                            modifier = Modifier
                                .animateContentSize()
                                .padding(20.dp)
                        ) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Text(
                                    text = "Daily Study Goal",
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "$doneTasks / $totalTasks Done",
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            LinearProgressIndicator(
                                progress = { goalProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = when {
                                    totalTasks == 0 -> "No study tasks yet. Add tasks in the Plan page."
                                    doneTasks == totalTasks -> "Great job! You completed all your study tasks!"
                                    else -> "Complete your study tasks to reach your goal!"
                                },
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 14.sp
                            )

                            if (isGoalExpanded) {

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(8.dp))

                                if (studyTasks.isEmpty()) {

                                    Button(
                                        onClick = { navigateTo(StudyBuddyRoutes.PLAN) },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("+ Add study task")
                                    }

                                } else {

                                    studyTasks.forEach { task ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = task.isDone,
                                                onCheckedChange = {
                                                    studyBuddyViewModel.toggleStudyTask(task)
                                                }
                                            )

                                            Text(
                                                text = task.title,
                                                textDecoration = if (task.isDone)
                                                    TextDecoration.LineThrough
                                                else
                                                    TextDecoration.None,
                                                color = if (task.isDone)
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                else
                                                    MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ==========================================
                    // 3. MASCOT AND WELCOME MESSAGE
                    // ==========================================

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {

                            Image(
                                painter = painterResource(
                                    R.drawable.mainpage_removebg_preview
                                ),
                                contentDescription = "StudyBuddy Mascot",
                                modifier = Modifier.size(75.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Ready to start studying?",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Add course materials to generate custom sets.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }

                    // ==========================================
                    // 4. UPLOAD STUDY MATERIAL
                    // ==========================================

                    OutlinedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { navigateTo(StudyBuddyRoutes.PLAN) },
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Image(
                                painter = painterResource(
                                    android.R.drawable.ic_menu_upload
                                ),
                                contentDescription = "Upload",
                                modifier = Modifier.size(25.dp)
                            )

                            Spacer(modifier = Modifier.width(14.dp))

                            Column {
                                Text(
                                    text = "Upload study material",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Text(
                                    text = "Upload your notes and study resources",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // ==========================================
                    // 4B. EXPLORE FEATURES (CLOUD & WEB API)
                    // ==========================================

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedCard(
                            onClick = { navigateTo(StudyBuddyRoutes.COMMUNITY) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(
                                            MaterialTheme.colorScheme.primaryContainer,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Forum,
                                        contentDescription = "Community Hub",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Text(
                                    text = "Community",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Text(
                                    text = "Share study tips",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        OutlinedCard(
                            onClick = { navigateTo(StudyBuddyRoutes.DICTIONARY) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(
                                            MaterialTheme.colorScheme.primaryContainer,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Smart Dictionary",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Text(
                                    text = "Dictionary",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Text(
                                    text = "Lookup any term",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // ==========================================
                    // 4C. EYE-CARE LIGHT MONITOR (SENSOR)
                    // ==========================================

                    EyeCareLightCard()

                    // ==========================================
                    // 5. UPCOMING EXAMS
                    // ==========================================

                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.elevatedCardElevation(5.dp)
                    ) {

                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Row(verticalAlignment = Alignment.CenterVertically) {

                                    Image(
                                        painter = painterResource(
                                            android.R.drawable.ic_menu_my_calendar
                                        ),
                                        contentDescription = "Calendar",
                                        modifier = Modifier.size(25.dp)
                                    )

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Text(
                                        text = "Upcoming",
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = todayText,
                                        modifier = Modifier.padding(
                                            horizontal = 12.dp,
                                            vertical = 7.dp
                                        ),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Column {
                                Text(
                                    text = "Exams (${exams.size})",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                HorizontalDivider(
                                    modifier = Modifier.width(75.dp),
                                    thickness = 3.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant
                            )

                            if (exams.isNotEmpty()) {

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp)
                                ) {

                                    exams.forEach { exam ->

                                        val daysLeft = calculateDaysLeft(exam.date)

                                        val daysText = when {
                                            daysLeft == null -> ""
                                            daysLeft > 1 -> "$daysLeft days remaining"
                                            daysLeft == 1 -> "1 day remaining"
                                            daysLeft == 0 -> "Exam is today!"
                                            else -> "Exam has passed"
                                        }

                                        val isUrgent = daysLeft != null && daysLeft in 0..3

                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 6.dp),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                                            )
                                        ) {

                                            Column(
                                                modifier = Modifier.padding(16.dp)
                                            ) {

                                                Text(
                                                    text = exam.name,
                                                    fontSize = 17.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )

                                                Spacer(modifier = Modifier.height(8.dp))

                                                Text(
                                                    text = "Date: ${exam.date}",
                                                    fontSize = 14.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )

                                                Text(
                                                    text = "Time: ${exam.time}",
                                                    fontSize = 14.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )

                                                if (daysText.isNotEmpty()) {

                                                    Spacer(modifier = Modifier.height(10.dp))

                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = if (isUrgent)
                                                            MaterialTheme.colorScheme.errorContainer
                                                        else
                                                            MaterialTheme.colorScheme.primaryContainer
                                                    ) {
                                                        Text(
                                                            text = daysText,
                                                            modifier = Modifier.padding(
                                                                horizontal = 10.dp,
                                                                vertical = 4.dp
                                                            ),
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isUrgent)
                                                                MaterialTheme.colorScheme.onErrorContainer
                                                            else
                                                                MaterialTheme.colorScheme.onPrimaryContainer
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                            } else {

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {

                                    Box(
                                        modifier = Modifier
                                            .size(90.dp)
                                            .background(
                                                MaterialTheme.colorScheme.primaryContainer,
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {

                                        Image(
                                            painter = painterResource(
                                                R.drawable.mainpage_removebg_preview
                                            ),
                                            contentDescription = "Empty Schedule",
                                            modifier = Modifier.size(65.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Text(
                                        text = "No upcoming exams",
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = "Your exam schedule is currently empty.",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 14.sp,
                                        textAlign = TextAlign.Center
                                    )

                                    Spacer(modifier = Modifier.height(18.dp))

                                    Button(
                                        onClick = { navigateTo(StudyBuddyRoutes.PLAN) },
                                        shape = RoundedCornerShape(24.dp),
                                        contentPadding = PaddingValues(
                                            horizontal = 24.dp,
                                            vertical = 12.dp
                                        )
                                    ) {
                                        Text(
                                            text = "+ Add exam",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}

// ==========================================
// BOTTOM NAVIGATION
// ==========================================

@Composable
fun StudyBuddyBottomNavigation(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavigationItem(
                icon = android.R.drawable.ic_menu_compass,
                label = "Home",
                selected = currentRoute == StudyBuddyRoutes.HOME,
                onClick = { onNavigate(StudyBuddyRoutes.HOME) }
            )

            BottomNavigationItem(
                icon = android.R.drawable.ic_menu_sort_by_size,
                label = "Plan",
                selected = currentRoute == StudyBuddyRoutes.PLAN,
                onClick = { onNavigate(StudyBuddyRoutes.PLAN) }
            )

            BottomNavigationItem(
                icon = android.R.drawable.ic_menu_send,
                label = "Lecture",
                selected = currentRoute == StudyBuddyRoutes.LECTURE,
                onClick = { onNavigate(StudyBuddyRoutes.LECTURE) }
            )

            BottomNavigationItem(
                icon = android.R.drawable.ic_menu_agenda,
                label = "Practice",
                selected = currentRoute == StudyBuddyRoutes.PRACTICE,
                onClick = { onNavigate(StudyBuddyRoutes.PRACTICE) }
            )

            BottomNavigationItem(
                icon = android.R.drawable.ic_menu_edit,
                label = "Notes",
                selected = currentRoute == StudyBuddyRoutes.NOTES,
                onClick = { onNavigate(StudyBuddyRoutes.NOTES) }
            )
        }
    }
}

@Composable
fun BottomNavigationItem(
    icon: Int,
    label: String,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    val backgroundColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surface
    }

    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = Modifier.clickable {
            onClick()
        },
        shape = RoundedCornerShape(20.dp),
        color = backgroundColor
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = if (selected) 12.dp else 6.dp,
                vertical = 8.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(icon),
                contentDescription = label,
                modifier = Modifier.size(22.dp)
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = label,
                color = contentColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}