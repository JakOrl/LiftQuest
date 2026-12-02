package com.example.liftquest.domain

import java.time.DayOfWeek
import java.time.LocalDate

//==========================================
// Streak state
//==========================================
data class StreakState(
    val streak: Int = 0,
    val graceDays: Int = 0,
    val settledThrough: LocalDate? = null
)

//==========================================
// Streak engine
//==========================================
object StreakEngine {

    const val MAX_GRACE_DAYS = 1

    //==========================================
    // Settle missed days
    //==========================================
    fun settleMissedDays(
        state: StreakState,
        schedule: Set<DayOfWeek>,
        until: LocalDate
    ): StreakState {
        val settled = state.settledThrough ?: return state
        var streak = state.streak
        var grace = state.graceDays
        var day = settled.plusDays(1)
        while (day.isBefore(until)) {
            if (day.dayOfWeek in schedule) {
                if (grace > 0) grace-- else streak = 0
            }
            day = day.plusDays(1)
        }
        val yesterday = until.minusDays(1)
        val newSettled = if (yesterday.isAfter(settled)) yesterday else settled
        return StreakState(streak, grace, newSettled)
    }

    //==========================================
    // Record a workout
    //==========================================
    fun recordWorkout(
        state: StreakState,
        schedule: Set<DayOfWeek>,
        day: LocalDate
    ): StreakState {
        val last = state.settledThrough
        if (last != null && !day.isAfter(last)) return state
        val settled = settleMissedDays(state, schedule, day)
        return if (day.dayOfWeek in schedule) {
            StreakState(settled.streak + 1, settled.graceDays, day)
        } else {
            StreakState(
                settled.streak,
                (settled.graceDays + 1).coerceAtMost(MAX_GRACE_DAYS),
                day
            )
        }
    }
}
