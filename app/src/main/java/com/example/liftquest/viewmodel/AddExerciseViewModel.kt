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
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

//==========================================
// Add exercise state
//==========================================
data class AddExerciseUiState(
    val name: String = "",
    val group: String? = null,
    val description: String = "",
    val error: String? = null
)

//==========================================
// Add exercise ViewModel
//==========================================
class AddExerciseViewModel(private val repository: LiftQuestRepository) : ViewModel() {

    private val _state = MutableStateFlow(AddExerciseUiState())
    val state: StateFlow<AddExerciseUiState> = _state.asStateFlow()

    fun setName(text: String) {
        _state.update { it.copy(name = text.take(40), error = null) }
    }

    fun setGroup(group: String) {
        _state.update { it.copy(group = group, error = null) }
    }

    fun setDescription(text: String) {
        _state.update { it.copy(description = text.take(200), error = null) }
    }

    fun save(onSaved: () -> Unit) {
        val current = _state.value
        val name = current.name.trim()
        if (name.length < 2) {
            _state.update { it.copy(error = "Name must be at least 2 characters") }
            return
        }
        val group = current.group
        if (group == null) {
            _state.update { it.copy(error = "Pick a muscle group") }
            return
        }
        viewModelScope.launch {
            val exists = repository.exercises.first().any { it.name.equals(name, ignoreCase = true) }
            if (exists) {
                _state.update { it.copy(error = "That exercise already exists") }
                return@launch
            }
            repository.addExercise(
                Exercise(
                    name = name,
                    muscleGroup = group,
                    description = current.description.trim(),
                    isCustom = true
                )
            )
            onSaved()
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as LiftQuestApplication
                AddExerciseViewModel(app.repository)
            }
        }
    }
}
