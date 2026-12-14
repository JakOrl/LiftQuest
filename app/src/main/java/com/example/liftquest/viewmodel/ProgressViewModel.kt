package com.example.liftquest.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.liftquest.LiftQuestApplication
import com.example.liftquest.data.LiftQuestRepository
import com.example.liftquest.data.local.Achievement
import com.example.liftquest.data.local.Exercise
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

//==========================================
// Chart models
//==========================================
data class ChartPoint(val dateMillis: Long, val weightKg: Double)

data class ProgressUiState(
    val exercises: List<Exercise> = emptyList(),
    val selectedId: Int? = null,
    val points: List<ChartPoint> = emptyList()
)

//==========================================
// Progress ViewModel
//==========================================
class ProgressViewModel(repository: LiftQuestRepository) : ViewModel() {

    val achievements: StateFlow<List<Achievement>> = repository.achievements
        .map { list -> list.sortedByDescending { it.isUnlocked } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val selected = MutableStateFlow<Int?>(null)

    val chart: StateFlow<ProgressUiState> = combine(
        repository.exercises,
        repository.workouts,
        repository.allSets,
        selected
    ) { exercises, workouts, sets, selectedId ->
        val withData = exercises.filter { exercise -> sets.any { it.exerciseId == exercise.id } }
        val activeId = selectedId?.takeIf { id -> withData.any { it.id == id } }
            ?: withData.firstOrNull()?.id
        val dateByWorkout = workouts.associate { it.id to it.dateMillis }
        val points = sets
            .filter { it.exerciseId == activeId }
            .groupBy { it.workoutId }
            .mapNotNull { (workoutId, group) ->
                val date = dateByWorkout[workoutId] ?: return@mapNotNull null
                ChartPoint(date, group.maxOf { it.weightKg })
            }
            .sortedBy { it.dateMillis }
        ProgressUiState(withData, activeId, points)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProgressUiState())

    fun selectExercise(id: Int) {
        selected.value = id
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as LiftQuestApplication
                ProgressViewModel(app.repository)
            }
        }
    }
}
