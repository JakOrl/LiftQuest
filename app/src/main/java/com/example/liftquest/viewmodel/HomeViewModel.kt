package com.example.liftquest.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.liftquest.LiftQuestApplication
import com.example.liftquest.data.LiftQuestRepository
import com.example.liftquest.data.local.UserProfile
import com.example.liftquest.data.local.Workout
import com.example.liftquest.domain.LevelInfo
import com.example.liftquest.domain.Rank
import com.example.liftquest.domain.XpEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

//==========================================
// Home UI state
//==========================================
data class HomeUiState(
    val levelInfo: LevelInfo,
    val totalXp: Int,
    val streak: Int,
    val recentWorkouts: List<Workout> = emptyList()
)

//==========================================
// Home ViewModel
//==========================================
class HomeViewModel(private val repository: LiftQuestRepository) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(repository.profile, repository.workouts) { profile, workouts ->
            val totalXp = profile?.totalXp ?: 0
            val daysSince = LocalDate.now().toEpochDay() - (profile?.lastWorkoutDay ?: 0L)
            val streak = if (daysSince > 1) 0 else (profile?.currentStreak ?: 0)
            HomeUiState(
                levelInfo = XpEngine.levelInfo(totalXp),
                totalXp = totalXp,
                streak = streak,
                recentWorkouts = workouts.take(5)
            )
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            HomeUiState(XpEngine.levelInfo(0), 0, 0)
        )

    private val _rankUp = MutableStateFlow<Rank?>(null)
    val rankUp: StateFlow<Rank?> = _rankUp.asStateFlow()

    fun addDemoXp(amount: Int) {
        viewModelScope.launch {
            val profile = repository.getProfileOnce() ?: UserProfile()
            val newTotal = profile.totalXp + amount
            val before = XpEngine.levelInfo(profile.totalXp).rank
            val after = XpEngine.levelInfo(newTotal).rank
            repository.updateProfile(profile.copy(totalXp = newTotal))
            if (after.ordinal > before.ordinal) _rankUp.value = after
        }
    }

    fun dismissRankUp() {
        _rankUp.value = null
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as LiftQuestApplication
                HomeViewModel(app.repository)
            }
        }
    }
}
