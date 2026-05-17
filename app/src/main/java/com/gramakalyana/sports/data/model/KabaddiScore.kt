package com.gramakalyana.sports.data.model

data class KabaddiScore(
    val matchId: String = "",
    val teamAScore: Int = 0,
    val teamBScore: Int = 0,
    val raidPointsA: Int = 0,
    val raidPointsB: Int = 0,
    val tacklePointsA: Int = 0,
    val tacklePointsB: Int = 0,
    val allOutsA: Int = 0,
    val allOutsB: Int = 0,
    val bonusPointsA: Int = 0,
    val bonusPointsB: Int = 0,
    val superTacklesA: Int = 0,
    val superTacklesB: Int = 0,
    val timeRemainingMillis: Long = 1200000L, // 20 mins half
    val isFirstHalf: Boolean = true
)
