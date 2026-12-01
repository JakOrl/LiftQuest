package com.example.liftquest.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.liftquest.LiftQuestApplication
import com.example.liftquest.data.LiftQuestRepository
import com.example.liftquest.data.local.Exercise
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

//==========================================
// Exercises ViewModel
//==========================================
class ExercisesViewModel(repository: LiftQuestRepository) : ViewModel() {

    private val _selectedGroup = MutableStateFlow<String?>(null)
    val selectedGroup: StateFlow<String?> = _selectedGroup.asStateFlow()

    val exercises: StateFlow<List<Exercise>> =
        combine(repository.exercises, _selectedGroup) { list, group ->
            if (group == null) list else list.filter { it.muscleGroup == group }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectGroup(group: String?) {
        _selectedGroup.value = group
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as LiftQuestApplication
                ExercisesViewModel(app.repository)
            }
        }
    }
}
