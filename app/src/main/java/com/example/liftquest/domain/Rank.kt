package com.example.liftquest.domain

//==========================================
// Rank tiers
//==========================================
enum class Rank(val displayName: String, val minLevel: Int) {
    BRONZE("Bronze", 1),
    SILVER("Silver", 10),
    GOLD("Gold", 20),
    PLATINUM("Platinum", 30),
    DIAMOND("Diamond", 40);

    companion object {
        fun forLevel(level: Int): Rank =
            entries.lastOrNull { level >= it.minLevel } ?: BRONZE
    }
}
