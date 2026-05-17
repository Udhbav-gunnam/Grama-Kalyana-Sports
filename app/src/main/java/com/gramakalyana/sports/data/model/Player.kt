package com.gramakalyana.sports.data.model

data class Player(
    val playerId: String = "",
    val playerName: String = "",
    val jerseyNumber: Int = 0,
    val role: String = "",
    val matchesPlayed: Int = 0,
    val totalPoints: Int = 0,
    val totalRuns: Int = 0,
    val totalWickets: Int = 0,
    val raidsWon: Int = 0,
    val blocks: Int = 0,
    val manOfTheMatchAwards: Int = 0,
    val teamId: String = ""
)
