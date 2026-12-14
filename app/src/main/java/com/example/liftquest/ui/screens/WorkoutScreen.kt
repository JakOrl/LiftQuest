package com.example.liftquest.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.liftquest.data.local.Exercise
import com.example.liftquest.domain.Rank
import com.example.liftquest.ui.components.RankUpCelebration
import com.example.liftquest.viewmodel.WorkoutSummary
import com.example.liftquest.viewmodel.WorkoutUiState
import com.example.liftquest.viewmodel.WorkoutViewModel

//==========================================
// Workout screen
//==========================================
@Composable
fun WorkoutScreen(
    onClose: () -> Unit,
    viewModel: WorkoutViewModel = viewModel(factory = WorkoutViewModel.Factory)
) {
    val state by viewModel.state.collectAsState()
    val exercises by viewModel.exercises.collectAsState()
    val summary = state.summary
    var celebration by remember { mutableStateOf<Rank?>(null) }

    LaunchedEffect(summary) {
        celebration = summary?.rankUp
    }

    if (summary != null) {
        WorkoutSummaryView(summary = summary, onDone = onClose)
    } else {
        WorkoutForm(
            state = state,
            exercises = exercises,
            viewModel = viewModel,
            onCancel = onClose
        )
    }

    celebration?.let { rank ->
        RankUpCelebration(rank = rank, onDismiss = { celebration = null })
    }
}

//==========================================
// Workout form
//==========================================
@Composable
private fun WorkoutForm(
    state: WorkoutUiState,
    exercises: List<Exercise>,
    viewModel: WorkoutViewModel,
    onCancel: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Workout", style = MaterialTheme.typography.headlineMedium)

        Box {
            OutlinedButton(
                onClick = { menuOpen = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(state.selectedExercise?.name ?: "Choose exercise")
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                exercises.forEach { exercise ->
                    DropdownMenuItem(
                        text = { Text("${exercise.name}  (${exercise.muscleGroup})") },
                        onClick = {
                            viewModel.selectExercise(exercise)
                            menuOpen = false
                        }
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = state.repsText,
                onValueChange = viewModel::setReps,
                label = { Text("Reps") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = state.weightText,
                onValueChange = viewModel::setWeight,
                label = { Text("Weight (kg)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
        }

        state.error?.let { message ->
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(onClick = viewModel::addSet, modifier = Modifier.fillMaxWidth()) {
            Text("Add set")
        }

        Text(
            text = "Sets logged: ${state.sets.size}",
            style = MaterialTheme.typography.titleMedium
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(state.sets) { index, set ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = set.exerciseName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${set.reps} reps x ${formatWeight(set.weightKg)} kg",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { viewModel.removeSet(index) }) {
                            Text("Remove")
                        }
                    }
                }
            }
        }

        Button(
            onClick = viewModel::finish,
            enabled = state.sets.isNotEmpty() && !state.saving,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (state.saving) "Saving..." else "Finish workout")
        }
        TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
            Text("Cancel")
        }
    }
}

//==========================================
// Workout summary
//==========================================
@Composable
private fun WorkoutSummaryView(summary: WorkoutSummary, onDone: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Workout complete", style = MaterialTheme.typography.headlineMedium)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "+${summary.totalXp} XP",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                SummaryRow("Sets (${summary.setCount})", summary.setXp)
                if (summary.prCount > 0) {
                    SummaryRow("Personal records (${summary.prCount})", summary.prBonus)
                }
                SummaryRow("Workout bonus", summary.workoutBonus)
                if (summary.streakBonus > 0) {
                    SummaryRow("Streak bonus (${summary.streak} in a row)", summary.streakBonus)
                }
            }
        }

        Text(
            text = if (summary.levelAfter > summary.levelBefore) {
                "Level up! ${summary.levelBefore} to ${summary.levelAfter}"
            } else {
                "Level ${summary.levelAfter}"
            },
            style = MaterialTheme.typography.titleMedium
        )

        summary.newAchievements.forEach { title ->
            Text(
                text = "Achievement unlocked: $title",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
            Text("Done")
        }
    }
}

//==========================================
// Summary row
//==========================================
@Composable
private fun SummaryRow(label: String, xp: Int) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(text = "+$xp XP", style = MaterialTheme.typography.bodyMedium)
    }
}

//==========================================
// Weight formatting
//==========================================
private fun formatWeight(weightKg: Double): String =
    if (weightKg % 1.0 == 0.0) weightKg.toInt().toString() else weightKg.toString()
