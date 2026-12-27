package com.example.a212466_drnorizal_project2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

object StudyBuddyRoutes {
    const val HOME = "home"
    const val PLAN = "plan"
    const val LECTURE = "lecture"
    const val PRACTICE = "practice"
    const val NOTES = "notes"
    const val COMMUNITY = "community"
    const val DICTIONARY = "dictionary"
}

@Composable
fun StudyBuddyNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    viewModel: StudyBuddyViewModel,
    homeContent: @Composable () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = StudyBuddyRoutes.HOME,
        modifier = modifier
    ) {
        composable(StudyBuddyRoutes.HOME) {
            homeContent()
        }

        composable(StudyBuddyRoutes.PLAN) {
            PlanScreen(viewModel = viewModel)
        }

        composable(StudyBuddyRoutes.LECTURE) {
            LectureScreen(viewModel = viewModel)
        }

        composable(StudyBuddyRoutes.PRACTICE) {
            PracticeScreen(viewModel = viewModel)
        }

        composable(StudyBuddyRoutes.NOTES) {
            NotesScreen(viewModel = viewModel)
        }

        composable(StudyBuddyRoutes.COMMUNITY) {
            CommunityScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(StudyBuddyRoutes.DICTIONARY) {
            DictionaryScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "$title Page",
            style = MaterialTheme.typography.headlineMedium
        )
    }
}