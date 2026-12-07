package com.example.liftquest.domain

import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

//==========================================
// Streak engine tests
//==========================================
class StreakEngineTest {

    private val schedule = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)
    private val mon = LocalDate.of(2026, 11, 23)
    private val tue = LocalDate.of(2026, 11, 24)
    private val wed = LocalDate.of(2026, 11, 25)
    private val thu = LocalDate.of(2026, 11, 26)
    private val fri = LocalDate.of(2026, 11, 27)

    @Test
    fun scheduledWorkouts_buildTheStreak() {
        var state = StreakEngine.recordWorkout(StreakState(), schedule, mon)
        state = StreakEngine.recordWorkout(state, schedule, wed)
        assertEquals(2, state.streak)
    }

    @Test
    fun missingAScheduledDay_resetsTheStreak() {
        var state = StreakEngine.recordWorkout(StreakState(), schedule, mon)
        state = StreakEngine.recordWorkout(state, schedule, fri)
        assertEquals(1, state.streak)
    }

    @Test
    fun nonScheduledWorkout_earnsAGraceDay() {
        val state = StreakEngine.recordWorkout(
            StreakEngine.recordWorkout(StreakState(), schedule, mon),
            schedule,
            tue
        )
        assertEquals(1, state.streak)
        assertEquals(1, state.graceDays)
    }

    @Test
    fun graceDay_coversASkippedScheduledDay() {
        var state = StreakEngine.recordWorkout(StreakState(), schedule, mon)
        state = StreakEngine.recordWorkout(state, schedule, tue)
        state = StreakEngine.recordWorkout(state, schedule, fri)
        assertEquals(2, state.streak)
        assertEquals(0, state.graceDays)
    }

    @Test
    fun graceDays_areCappedAtOne() {
        var state = StreakEngine.recordWorkout(StreakState(), schedule, mon)
        state = StreakEngine.recordWorkout(state, schedule, tue)
        state = StreakEngine.recordWorkout(state, schedule, thu)
        assertEquals(1, state.graceDays)
    }

    @Test
    fun secondWorkoutSameDay_doesNotCountTwice() {
        var state = StreakEngine.recordWorkout(StreakState(), schedule, mon)
        state = StreakEngine.recordWorkout(state, schedule, mon)
        assertEquals(1, state.streak)
    }

    @Test
    fun settlingMissedDays_resetsOnceOnly() {
        val start = StreakEngine.recordWorkout(StreakState(), schedule, mon)
        val first = StreakEngine.settleMissedDays(start, schedule, thu)
        val second = StreakEngine.settleMissedDays(first, schedule, thu)
        assertEquals(0, first.streak)
        assertEquals(first, second)
    }
}
