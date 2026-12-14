package com.example.liftquest.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.liftquest.LiftQuestApplication
import com.example.liftquest.data.LiftQuestRepository
import com.example.liftquest.data.local.Exercise
import com.example.liftquest.data.local.UserProfile
import com.example.liftquest.data.local.Workout
import com.example.liftquest.data.local.WorkoutSet
import com.example.liftquest.domain.Rank
import com.example.liftquest.domain.XpEngine
import com.example.liftquest.domain.achievementsSatisfied
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

//==========================================
// Workout models
//==========================================
data class LoggedSet(
    val exerciseId: Int,
    val exerciseName: String,
    val reps: Int,
    val weightKg: Double
)

data class WorkoutSummary(
    val totalXp: Int,
    val setXp: Int,
    val prBonus: Int,
    val workoutBonus: Int,
    val streakBonus: Int,
    val setCount: Int,
    val prCount: Int,
    val streak: Int,
    val levelBefore: Int,
    val levelAfter: Int,
    val rankUp: Rank?,
    val newAchievements: List<String> = emptyList()
)

data class WorkoutUiState(
    val selectedExercise: Exercise? = null,
    val repsText: String = "",
    val weightText: String = "",
    val sets: List<LoggedSet> = emptyList(),
    val error: String? = null,
    val saving: Boolean = false,
    val summary: WorkoutSummary? = null
)

//==========================================
// Streak rule
//==========================================
fun nextStreak(lastDay: Long, current: Int, today: Long): Int = when {
    lastDay == 0L -> 1
    today == lastDay -> current.coerceAtLeast(1)
    today - lastDay == 1L -> current + 1
    else -> 1
}

//==========================================
// Workout ViewModel
//==========================================
class WorkoutViewModel(private val repository: LiftQuestRepository) : ViewModel() {

    val exercises: StateFlow<List<Exercise>> = repository.exercises
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _state = MutableStateFlow(WorkoutUiState())
    val state: StateFlow<WorkoutUiState> = _state.asStateFlow()

    private val startMillis = System.currentTimeMillis()

    fun selectExercise(exercise: Exercise) {
        _state.update { it.copy(selectedExercise = exercise, error = null) }
    }

    fun setReps(text: String) {
        _state.update { it.copy(repsText = text.filter { c -> c.isDigit() }.take(3), error = null) }
    }

    fun setWeight(text: String) {
        _state.update {
            it.copy(weightText = text.filter { c -> c.isDigit() || c == '.' }.take(6), error = null)
        }
    }

    fun addSet() {
        val current = _state.value
        val exercise = current.selectedExercise
        if (exercise == null) {
            _state.update { it.copy(error = "Pick an exercise first") }
            return
        }
        val reps = current.repsText.toIntOrNull()
        if (reps == null || reps <= 0) {
            _state.update { it.copy(error = "Enter the number of reps") }
            return
        }
        val weight = if (current.weightText.isBlank()) 0.0 else current.weightText.toDoubleOrNull()
        if (weight == null) {
            _state.update { it.copy(error = "Weight is not a valid number") }
            return
        }
        val logged = LoggedSet(exercise.id, exercise.name, reps, weight)
        _state.update { it.copy(sets = it.sets + logged, error = null) }
    }

    fun removeSet(index: Int) {
        _state.update { state ->
            state.copy(sets = state.sets.filterIndexed { i, _ -> i != index })
        }
    }

    fun finish() {
        val current = _state.value
        if (current.sets.isEmpty() || current.saving) return
        _state.update { it.copy(saving = true) }

        viewModelScope.launch {
            val profile = repository.getProfileOnce() ?: UserProfile()
            val today = LocalDate.now().toEpochDay()
            val newStreak = nextStreak(profile.lastWorkoutDay, profile.currentStreak, today)

            val baselines = mutableMapOf<Int, Double?>()
            val bests = mutableMapOf<Int, Double?>()
            val entities = mutableListOf<WorkoutSet>()
            var setXpTotal = 0
            var prCount = 0

            for (logged in current.sets) {
                val id = logged.exerciseId
                if (!baselines.containsKey(id)) {
                    baselines[id] = XpEngine.baselineWeight(repository.getRecentWeights(id))
                }
                if (!bests.containsKey(id)) {
                    bests[id] = repository.getBestWeight(id)
                }
                val best = bests[id]
                val isPr = best != null && logged.weightKg > best
                if (isPr) {
                    bests[id] = logged.weightKg
                    prCount++
                }
                val xp = XpEngine.setXp(logged.reps, logged.weightKg, baselines[id])
                setXpTotal += xp
                entities.add(
                    WorkoutSet(
                        workoutId = 0,
                        exerciseId = id,
                        reps = logged.reps,
                        weightKg = logged.weightKg,
                        xpEarned = xp,
                        isPersonalRecord = isPr
                    )
                )
            }

            val prBonus = prCount * XpEngine.PR_BONUS
            val workoutBonus = XpEngine.WORKOUT_BONUS
            val streakBonus = XpEngine.streakBonus(newStreak)
            val totalXp = setXpTotal + prBonus + workoutBonus + streakBonus
            val now = System.currentTimeMillis()
            val durationSeconds = ((now - startMillis) / 1000).toInt()

            repository.saveWorkout(
                Workout(dateMillis = now, durationSeconds = durationSeconds, xpEarned = totalXp),
                entities
            )

            val newTotalXp = profile.totalXp + totalXp
            repository.updateProfile(
                profile.copy(totalXp = newTotalXp, currentStreak = newStreak, lastWorkoutDay = today)
            )

            val before = XpEngine.levelInfo(profile.totalXp)
            val after = XpEngine.levelInfo(newTotalXp)

            val satisfied = achievementsSatisfied(
                workoutCount = repository.getWorkoutCount(),
                hasPersonalRecord = prCount > 0,
                streak = newStreak,
                rank = after.rank
            )
            val unlockedTitles = mutableListOf<String>()
            for (achievement in repository.getAchievementsOnce()) {
                if (!achievement.isUnlocked && achievement.id in satisfied) {
                    repository.updateAchievement(
                        achievement.copy(isUnlocked = true, unlockedAtMillis = now)
                    )
                    unlockedTitles.add(achievement.title)
                }
            }

            val summary = WorkoutSummary(
                totalXp = totalXp,
                setXp = setXpTotal,
                prBonus = prBonus,
                workoutBonus = workoutBonus,
                streakBonus = streakBonus,
                setCount = entities.size,
                prCount = prCount,
                streak = newStreak,
                levelBefore = before.level,
                levelAfter = after.level,
                rankUp = if (after.rank.ordinal > before.rank.ordinal) after.rank else null,
                newAchievements = unlockedTitles
            )
            _state.update { it.copy(saving = false, summary = summary) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as LiftQuestApplication
                WorkoutViewModel(app.repository)
            }
        }
    }
}
