package com.example.liftquest.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.liftquest.ui.screens.AddExerciseScreen
import com.example.liftquest.ui.screens.ExerciseDetailScreen
import com.example.liftquest.ui.screens.ExercisesScreen
import com.example.liftquest.ui.screens.HomeScreen
import com.example.liftquest.ui.screens.ProgressScreen
import com.example.liftquest.ui.screens.SettingsScreen
import com.example.liftquest.ui.screens.WorkoutScreen

//==========================================
// Navigation graph
//==========================================
@Composable
fun AppNavigation(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(onStartWorkout = { navController.navigate(Screen.Workout.route) })
        }
        composable(Screen.Exercises.route) {
            ExercisesScreen(
                onAddExercise = { navController.navigate(Screen.AddExercise.route) },
                onExerciseClick = { id -> navController.navigate(Screen.ExerciseDetail.createRoute(id)) }
            )
        }
        composable(
            route = Screen.ExerciseDetail.route,
            arguments = listOf(navArgument("exerciseId") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("exerciseId") ?: 0
            ExerciseDetailScreen(exerciseId = id, onBack = { navController.popBackStack() })
        }
        composable(Screen.AddExercise.route) {
            AddExerciseScreen(onDone = { navController.popBackStack() })
        }
        composable(Screen.Progress.route) { ProgressScreen() }
        composable(Screen.Settings.route) { SettingsScreen() }
        composable(Screen.Workout.route) {
            WorkoutScreen(onClose = { navController.popBackStack() })
        }
    }
}