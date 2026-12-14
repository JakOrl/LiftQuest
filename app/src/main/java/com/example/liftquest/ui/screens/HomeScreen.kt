package com.example.liftquest.ui.screens

import android.graphics.Typeface
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.liftquest.data.local.Workout
import com.example.liftquest.domain.Rank
import com.example.liftquest.ui.components.RankBadge
import com.example.liftquest.ui.components.RankUpCelebration
import com.example.liftquest.ui.theme.Gold80
import com.example.liftquest.viewmodel.HomeViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

//==========================================
// Title font
//==========================================
private val TitleFont = FontFamily(Typeface.create("sans-serif-condensed", Typeface.BOLD))

//==========================================
// Home screen
//==========================================
@Composable
fun HomeScreen(
    onStartWorkout: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsState()
    val rankUp by viewModel.rankUp.collectAsState()
    val info = state.levelInfo
    val progress by animateFloatAsState(
        targetValue = info.xpIntoLevel.toFloat() / info.xpForNextLevel,
        label = "xpProgress"
    )
    val xpColor = if (isSystemInDarkTheme()) Gold80 else Color(0xFFD99A00)
    val nextRank = Rank.entries.firstOrNull { it.minLevel > info.level }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "LIFTQUEST",
                fontFamily = TitleFont,
                fontSize = 38.sp,
                letterSpacing = 8.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 8.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "TRAIN  \u00B7  LEVEL UP  \u00B7  RANK UP",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 3.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RankBadge(rank = info.rank, size = 120.dp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = info.rank.displayName, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Level ${info.level}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = xpColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${info.xpIntoLevel} / ${info.xpForNextLevel} XP",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Total ${state.totalXp} XP",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                title = "Streak",
                value = "${state.streak}",
                caption = "workouts in a row",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Next rank",
                value = nextRank?.displayName ?: "Max",
                caption = nextRank?.let { "at level ${it.minLevel}" } ?: "Top rank reached",
                modifier = Modifier.weight(1f)
            )
        }

        Button(
            onClick = onStartWorkout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Start workout")
        }

        RecentWorkouts(workouts = state.recentWorkouts)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = { viewModel.addDemoXp(50) },
                modifier = Modifier.weight(1f)
            ) {
                Text("+50 XP")
            }
            OutlinedButton(
                onClick = { viewModel.addDemoXp(500) },
                modifier = Modifier.weight(1f)
            ) {
                Text("+500 XP")
            }
            OutlinedButton(
                onClick = { viewModel.addDemoXp(5000) },
                modifier = Modifier.weight(1f)
            ) {
                Text("+5000 XP")
            }
        }
        Text(
            text = "Demo buttons, removed once workouts earn XP.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    rankUp?.let { rank ->
        RankUpCelebration(rank = rank, onDismiss = viewModel::dismissRankUp)
    }
}

//==========================================
// Recent workouts
//==========================================
@Composable
private fun RecentWorkouts(workouts: List<Workout>) {
    val format = SimpleDateFormat("EEE d MMM, HH:mm", Locale.getDefault())
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Recent workouts", style = MaterialTheme.typography.titleMedium)
            if (workouts.isEmpty()) {
                Text(
                    text = "No workouts yet. Start one to earn XP.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            workouts.forEach { workout ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = format.format(Date(workout.dateMillis)),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${workout.durationSeconds / 60} min  \u00B7  +${workout.xpEarned} XP",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

//==========================================
// Stat card
//==========================================
@Composable
private fun StatCard(title: String, value: String, caption: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(text = value, style = MaterialTheme.typography.headlineSmall)
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
