package com.example.liftquest.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.liftquest.LiftQuestApplication
import com.example.liftquest.data.LiftQuestRepository
import com.example.liftquest.data.local.Exercise
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

//==========================================
// Exercise stats
//==========================================
data class ExerciseStats(
    val bestWeightKg: Double?,
    val totalSets: Int,
    val totalReps: Int,
    val prCount: Int,
    val lastDateMillis: Long?
)

//==========================================
// Exercise detail ViewModel
//==========================================
class ExerciseDetailViewModel(
    private val repository: LiftQuestRepository,
    private val exerciseId: Int
) : ViewModel() {

    val exercise: StateFlow<Exercise?> = repository.exercises
        .map { list -> list.firstOrNull { it.id == exerciseId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val stats: StateFlow<ExerciseStats> = combine(
        repository.allSets,
        repository.workouts
    ) { sets, workouts ->
        val mine = sets.filter { it.exerciseId == exerciseId }
        val dates = workouts.associate { it.id to it.dateMillis }
        ExerciseStats(
            bestWeightKg = mine.maxOfOrNull { it.weightKg },
            totalSets = mine.size,
            totalReps = mine.sumOf { it.reps },
            prCount = mine.count { it.isPersonalRecord },
            lastDateMillis = mine.mapNotNull { dates[it.workoutId] }.maxOrNull()
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ExerciseStats(null, 0, 0, 0, null)
    )

    fun delete(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.getExercise(exerciseId)?.let { repository.deleteExercise(it) }
            onDone()
        }
    }

    companion object {
        fun factory(exerciseId: Int) = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as LiftQuestApplication
                ExerciseDetailViewModel(app.repository, exerciseId)
            }
        }
    }
}
