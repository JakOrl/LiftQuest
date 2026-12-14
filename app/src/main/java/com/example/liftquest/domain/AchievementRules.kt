package com.example.liftquest.domain

//==========================================
// Achievement rules
//==========================================
fun achievementsSatisfied(
    workoutCount: Int,
    hasPersonalRecord: Boolean,
    streak: Int,
    rank: Rank
): Set<String> {
    val ids = mutableSetOf<String>()
    if (workoutCount >= 1) ids.add("first_workout")
    if (workoutCount >= 10) ids.add("ten_workouts")
    if (hasPersonalRecord) ids.add("first_pr")
    if (streak >= 7) ids.add("streak_7")
    if (rank.ordinal >= Rank.SILVER.ordinal) ids.add("silver_rank")
    return ids
}
