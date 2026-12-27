package com.example.a212466_drnorizal_project2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctAnswer: String
)

// ==========================================
// EXAMPLE QUESTIONS (3 for each activity)
// ==========================================

private val quizQuestions = listOf(
    QuizQuestion(
        question = "Which component is known as the brain of a computer?",
        options = listOf("RAM", "CPU", "Monitor", "Keyboard"),
        correctAnswer = "CPU"
    ),
    QuizQuestion(
        question = "Which language is commonly used for Android development?",
        options = listOf("Kotlin", "HTML", "SQL", "CSS"),
        correctAnswer = "Kotlin"
    ),
    QuizQuestion(
        question = "What does RAM stand for?",
        options = listOf(
            "Read Access Memory",
            "Random Access Memory",
            "Run Active Memory",
            "Rapid Application Memory"
        ),
        correctAnswer = "Random Access Memory"
    )
)

private val mockTestQuestions = listOf(
    QuizQuestion(
        question = "Which of the following is a database management system?",
        options = listOf("MySQL", "Microsoft Word", "PowerPoint", "Photoshop"),
        correctAnswer = "MySQL"
    ),
    QuizQuestion(
        question = "What does IP stand for in networking?",
        options = listOf(
            "Internet Protocol",
            "Internal Program",
            "Information Process",
            "Internet Program"
        ),
        correctAnswer = "Internet Protocol"
    ),
    QuizQuestion(
        question = "Which Android UI toolkit is built using @Composable functions?",
        options = listOf("Jetpack Compose", "XML Layouts", "Flutter", "SwiftUI"),
        correctAnswer = "Jetpack Compose"
    )
)

// ==========================================
// QUIZ (shows correct / wrong straight away)
// ==========================================

@Composable
fun QuizScreen(
    viewModel: StudyBuddyViewModel,
    onBack: () -> Unit
) {
    QuestionSessionScreen(
        title = "Computer Science Quiz",
        activityName = "Quiz",
        questions = quizQuestions,
        showInstantFeedback = true,
        viewModel = viewModel,
        onBack = onBack
    )
}

// ==========================================
// MOCK TEST (answers are shown only at the end)
// ==========================================

@Composable
fun MockTestScreen(
    viewModel: StudyBuddyViewModel,
    onBack: () -> Unit
) {
    QuestionSessionScreen(
        title = "Mock Test",
        activityName = "Mock Test",
        questions = mockTestQuestions,
        showInstantFeedback = false,
        viewModel = viewModel,
        onBack = onBack
    )
}

// ==========================================
// SHARED SCREEN FOR QUIZ AND MOCK TEST
// ==========================================

@Composable
fun QuestionSessionScreen(
    title: String,
    activityName: String,
    questions: List<QuizQuestion>,
    showInstantFeedback: Boolean,
    viewModel: StudyBuddyViewModel,
    onBack: () -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<String?>(null) }
    var finished by remember { mutableStateOf(false) }
    val answers = remember { mutableStateListOf<String>() }

    val currentQuestion = questions[currentIndex]
    val score = answers.indices.count { answers[it] == questions[it].correctAnswer }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.Start
    ) {
        PracticeHeader(title = title, onBack = onBack)

        Spacer(modifier = Modifier.height(24.dp))

        if (!finished) {

            val isAnswered = showInstantFeedback && selectedAnswer != null

            Text(
                text = "Question ${currentIndex + 1} of ${questions.size}",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = { (currentIndex + 1).toFloat() / questions.size },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = currentQuestion.question,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(20.dp))

            currentQuestion.options.forEach { option ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    onClick = {
                        // In Quiz the answer is locked once chosen
                        if (!isAnswered) selectedAnswer = option
                    },
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            isAnswered && option == currentQuestion.correctAnswer ->
                                Color(0xFFC8E6C9)
                            isAnswered && option == selectedAnswer ->
                                Color(0xFFFFCDD2)
                            selectedAnswer == option ->
                                MaterialTheme.colorScheme.primaryContainer
                            else ->
                                MaterialTheme.colorScheme.surface
                        }
                    )
                ) {
                    Text(
                        text = option,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            if (isAnswered) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (selectedAnswer == currentQuestion.correctAnswer)
                        "Correct!"
                    else
                        "Wrong. Correct answer: ${currentQuestion.correctAnswer}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selectedAnswer == currentQuestion.correctAnswer)
                        Color(0xFF2E7D32)
                    else
                        Color(0xFFC62828)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    selectedAnswer?.let { answers.add(it) }

                    if (currentIndex < questions.lastIndex) {
                        currentIndex++
                        selectedAnswer = null
                    } else {
                        val finalScore =
                            answers.indices.count { answers[it] == questions[it].correctAnswer }

                        // Save result for the Progress page
                        viewModel.addPracticeResult(activityName, finalScore, questions.size)

                        if (activityName == "Quiz") {
                            viewModel.addQuizScore(finalScore)
                        }

                        finished = true
                    }
                },
                enabled = selectedAnswer != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (currentIndex == questions.lastIndex) "Finish" else "Next Question"
                )
            }

        } else {

            Text(
                text = "$activityName Completed!",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Your Score: $score / ${questions.size}",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Mock Test: show the review at the end
            if (!showInstantFeedback) {
                Text(
                    text = "Review",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                questions.forEachIndexed { index, question ->
                    val yourAnswer = answers.getOrNull(index)
                    val isCorrect = yourAnswer == question.correctAnswer

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCorrect) Color(0xFFC8E6C9) else Color(0xFFFFCDD2)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${index + 1}. ${question.question}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text("Your answer: ${yourAnswer ?: "-"}")
                            if (!isCorrect) {
                                Text("Correct answer: ${question.correctAnswer}")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            Button(
                onClick = {
                    currentIndex = 0
                    selectedAnswer = null
                    answers.clear()
                    finished = false
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Try Again")
            }

            TextButton(onClick = onBack) {
                Text("Back to Practice")
            }
        }
    }
}
