package com.example.a212466_drnorizal_project2

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

// ==========================================
// PRACTICE MAIN SCREEN
// ==========================================

@Composable
fun PracticeScreen(
    viewModel: StudyBuddyViewModel
) {
    var selectedActivity by rememberSaveable { mutableStateOf("") }

    // Show the chosen activity. Empty = show the menu.
    when (selectedActivity) {
        "Quiz" -> QuizScreen(
            viewModel = viewModel,
            onBack = { selectedActivity = "" }
        )

        "Flashcards" -> FlashcardsScreen(
            viewModel = viewModel,
            onBack = { selectedActivity = "" }
        )

        "Mock Test" -> MockTestScreen(
            viewModel = viewModel,
            onBack = { selectedActivity = "" }
        )

        "Progress" -> ProgressScreen(
            viewModel = viewModel,
            onBack = { selectedActivity = "" }
        )

        else -> PracticeMenu(
            onSelect = { selectedActivity = it }
        )
    }
}

@Composable
fun PracticeMenu(onSelect: (String) -> Unit) {

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7FB))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Practice",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Improve your knowledge with interactive activities.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }

        item {
            Text(
                text = "Choose an Activity",
                style = MaterialTheme.typography.titleLarge
            )
        }

        item {
            PracticeCard(
                title = "Quiz",
                description = "3 questions with instant feedback.",
                icon = Icons.Default.Quiz,
                color = Color(0xFFE8F0FE),
                onClick = { onSelect("Quiz") }
            )
        }

        item {
            PracticeCard(
                title = "Flashcards",
                description = "3 cards to review important terms.",
                icon = Icons.Default.Layers,
                color = Color(0xFFE8F5E9),
                onClick = { onSelect("Flashcards") }
            )
        }

        item {
            PracticeCard(
                title = "Mock Test",
                description = "3 questions. Answers are shown at the end.",
                icon = Icons.Default.Description,
                color = Color(0xFFFFF3E0),
                onClick = { onSelect("Mock Test") }
            )
        }

        item {
            PracticeCard(
                title = "Progress",
                description = "Review your practice results.",
                icon = Icons.Default.BarChart,
                color = Color(0xFFF3E5F5),
                onClick = { onSelect("Progress") }
            )
        }
    }
}

@Composable
fun PracticeCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(55.dp)
                    .background(color, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color(0xFF2563EB),
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
    }
}

// Header with back button, used by every practice activity
@Composable
fun PracticeHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onBack) {
            Text("← Back")
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge
        )
    }
}

// ==========================================
// FLASHCARDS (3 example cards)
// ==========================================

data class Flashcard(
    val term: String,
    val definition: String
)

private val flashcards = listOf(
    Flashcard(
        term = "CPU",
        definition = "Central Processing Unit. The part of the computer that runs instructions and processes data."
    ),
    Flashcard(
        term = "ViewModel",
        definition = "Stores and manages UI data so it survives configuration changes such as screen rotation."
    ),
    Flashcard(
        term = "Composable function",
        definition = "A Kotlin function marked with @Composable that describes a part of the UI in Jetpack Compose."
    )
)

@Composable
fun FlashcardsScreen(
    viewModel: StudyBuddyViewModel,
    onBack: () -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }
    var knownCount by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    val card = flashcards[currentIndex]

    // Go to next card, or finish and save result
    fun nextCard(known: Boolean) {
        val newKnown = if (known) knownCount + 1 else knownCount
        knownCount = newKnown

        if (currentIndex < flashcards.lastIndex) {
            currentIndex++
            isFlipped = false
        } else {
            viewModel.addPracticeResult("Flashcards", newKnown, flashcards.size)
            finished = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        PracticeHeader(title = "Flashcards", onBack = onBack)

        Spacer(modifier = Modifier.height(24.dp))

        if (!finished) {

            Text(
                text = "Card ${currentIndex + 1} of ${flashcards.size}",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = { (currentIndex + 1).toFloat() / flashcards.size },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                onClick = { isFlipped = !isFlipped },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isFlipped)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isFlipped) card.definition else card.term,
                        style = if (isFlipped)
                            MaterialTheme.typography.bodyLarge
                        else
                            MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (isFlipped) "Did you know this?" else "Tap the card to see the answer",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )

            if (isFlipped) {
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { nextCard(false) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Still learning")
                    }

                    Button(
                        onClick = { nextCard(true) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("I know this")
                    }
                }
            }

        } else {

            Text(
                text = "Flashcards Completed!",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "You knew $knownCount / ${flashcards.size} cards",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    currentIndex = 0
                    isFlipped = false
                    knownCount = 0
                    finished = false
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Review Again")
            }

            TextButton(onClick = onBack) {
                Text("Back to Practice")
            }
        }
    }
}

// ==========================================
// PROGRESS (based on activities completed)
// ==========================================

@Composable
fun ProgressScreen(
    viewModel: StudyBuddyViewModel,
    onBack: () -> Unit
) {
    val results = viewModel.practiceResults

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PracticeHeader(title = "Progress", onBack = onBack)

        if (results.isEmpty()) {

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No progress yet",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Complete a Quiz, Flashcards or Mock Test and your results will appear here.",
                        textAlign = TextAlign.Center,
                        color = Color.Gray
                    )
                }
            }

        } else {

            val averagePercent = results.sumOf { it.score * 100 / it.total } / results.size

            // Overall summary
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${results.size}",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text("Activities done", style = MaterialTheme.typography.bodySmall)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$averagePercent%",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text("Average score", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // Progress for each activity
            Text(
                text = "By Activity",
                style = MaterialTheme.typography.titleLarge
            )

            listOf("Quiz", "Flashcards", "Mock Test").forEach { name ->

                val activityResults = results.filter { it.activity == name }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = "${activityResults.size} attempt(s)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }

                        if (activityResults.isEmpty()) {
                            Text(
                                text = "Not attempted yet",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        } else {
                            val average = activityResults.sumOf { it.score * 100 / it.total } /
                                    activityResults.size
                            val best = activityResults.maxOf { it.score * 100 / it.total }

                            LinearProgressIndicator(
                                progress = { average / 100f },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                text = "Average: $average%   |   Best: $best%",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            // Latest results
            Text(
                text = "Recent Activity",
                style = MaterialTheme.typography.titleLarge
            )

            results.takeLast(5).reversed().forEach { result ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = result.activity,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = result.date,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }

                        Text(
                            text = "${result.score} / ${result.total}",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}
