package com.gramakalyana.sports.data.model

data class CricketScore(
    val matchId: String = "",
    val innings: Int = 1,
    val runs: Int = 0,
    val wickets: Int = 0,
    val balls: Int = 0, // Store as total balls to calculate overs
    val wideBalls: Int = 0,
    val noBalls: Int = 0,
    val legByes: Int = 0,
    val byes: Int = 0,
    val currentStrikerId: String = "",
    val currentNonStrikerId: String = "",
    val currentBowlerId: String = "",
    val target: Int? = null,
    val isInningsComplete: Boolean = false
) {
    val overs: String
        get() = "${balls / 6}.${balls % 6}"
}
