package com.example.liftquest.domain

import kotlin.math.roundToInt

//==========================================
// Level info
//==========================================
data class LevelInfo(
    val level: Int,
    val xpIntoLevel: Int,
    val xpForNextLevel: Int,
    val rank: Rank
)

//==========================================
// XP engine
//==========================================
object XpEngine {

    const val BASE_SET_XP = 10
    const val MAX_SET_XP = 30
    const val PR_BONUS = 50
    const val WORKOUT_BONUS = 100
    const val STREAK_STEP_XP = 10
    const val MAX_STREAK_BONUS = 50
    const val LEVEL_XP_STEP = 100

    const val MIN_BASELINE_SETS = 6
    const val NEUTRAL_BAND = 0.10
    const val MAX_WEIGHT_MULTIPLIER = 1.5
    const val MIN_WEIGHT_MULTIPLIER = 0.7

    //==========================================
    // Set XP
    //==========================================
    fun baselineWeight(recentWeights: List<Double>): Double? =
        if (recentWeights.size < MIN_BASELINE_SETS) null else recentWeights.average()

    fun weightMultiplier(weightKg: Double, baselineKg: Double?): Double {
        if (baselineKg == null || baselineKg <= 0.0) return 1.0
        val ratio = weightKg / baselineKg
        return when {
            ratio > 1 + NEUTRAL_BAND ->
                (1.0 + (ratio - 1 - NEUTRAL_BAND)).coerceAtMost(MAX_WEIGHT_MULTIPLIER)
            ratio < 1 - NEUTRAL_BAND ->
                (1.0 - ((1 - NEUTRAL_BAND) - ratio)).coerceAtLeast(MIN_WEIGHT_MULTIPLIER)
            else -> 1.0
        }
    }

    fun setXp(reps: Int, weightKg: Double, baselineKg: Double?): Int {
        if (reps <= 0) return 0
        val base = (BASE_SET_XP + reps).coerceIn(BASE_SET_XP, MAX_SET_XP)
        return (base * weightMultiplier(weightKg, baselineKg)).roundToInt()
    }

    //==========================================
    // Streak bonus
    //==========================================
    fun streakBonus(streak: Int): Int =
        (streak * STREAK_STEP_XP).coerceIn(0, MAX_STREAK_BONUS)

    //==========================================
    // Levels
    //==========================================
    fun xpToNextLevel(level: Int): Int = LEVEL_XP_STEP * level

    fun levelInfo(totalXp: Int): LevelInfo {
        var level = 1
        var remaining = totalXp.coerceAtLeast(0)
        while (remaining >= xpToNextLevel(level)) {
            remaining -= xpToNextLevel(level)
            level++
        }
        return LevelInfo(level, remaining, xpToNextLevel(level), Rank.forLevel(level))
    }
}
