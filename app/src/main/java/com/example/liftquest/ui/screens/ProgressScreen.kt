package com.example.liftquest.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.liftquest.data.local.Achievement
import com.example.liftquest.ui.components.WeightChart
import com.example.liftquest.viewmodel.ChartPoint
import com.example.liftquest.viewmodel.ProgressViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

//==========================================
// Progress screen
//==========================================
@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel = viewModel(factory = ProgressViewModel.Factory)
) {
    val achievements by viewModel.achievements.collectAsState()
    val chart by viewModel.chart.collectAsState()
    val unlockedCount = achievements.count { it.isUnlocked }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(text = "Progress", style = MaterialTheme.typography.headlineMedium)
        }
        item {
            Text(text = "Weight over time", style = MaterialTheme.typography.titleMedium)
        }
        if (chart.exercises.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(chart.exercises, key = { it.id }) { exercise ->
                        FilterChip(
                            selected = chart.selectedId == exercise.id,
                            onClick = { viewModel.selectExercise(exercise.id) },
                            label = { Text(exercise.name) }
                        )
                    }
                }
            }
        }
        item {
            ChartCard(points = chart.points)
        }
        item {
            Text(
                text = "Achievements  $unlockedCount / ${achievements.size}",
                style = MaterialTheme.typography.titleMedium
            )
        }
        items(achievements, key = { it.id }) { achievement ->
            AchievementCard(achievement)
        }
    }
}

//==========================================
// Chart card
//==========================================
@Composable
private fun ChartCard(points: List<ChartPoint>) {
    val format = SimpleDateFormat("d MMM", Locale.getDefault())
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (points.isEmpty()) {
                Text(
                    text = "No data yet. Log a workout to see your progress here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "Best weight per workout: ${formatKg(points.minOf { it.weightKg })} to ${formatKg(points.maxOf { it.weightKg })} kg",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                WeightChart(points = points)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = format.format(Date(points.first().dateMillis)),
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = "${points.size} workouts",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = format.format(Date(points.last().dateMillis)),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

//==========================================
// Achievement card
//==========================================
@Composable
private fun AchievementCard(achievement: Achievement) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (achievement.isUnlocked) 1f else 0.5f)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (achievement.isUnlocked) achievement.title else "${achievement.title}  (locked)",
                style = MaterialTheme.typography.titleMedium,
                color = if (achievement.isUnlocked) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            Text(
                text = achievement.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

//==========================================
// Weight formatting
//==========================================
private fun formatKg(weightKg: Double): String =
    if (weightKg % 1.0 == 0.0) weightKg.toInt().toString() else weightKg.toString()
