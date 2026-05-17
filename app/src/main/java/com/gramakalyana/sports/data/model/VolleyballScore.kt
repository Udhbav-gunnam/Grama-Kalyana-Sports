package com.gramakalyana.sports.data.model

data class VolleyballScore(
    val matchId: String = "",
    val teamAScore: Int = 0,
    val teamBScore: Int = 0,
    val currentSet: Int = 1,
    val teamASetsWon: Int = 0,
    val teamBSetsWon: Int = 0,
    val teamATimeouts: Int = 2,
    val teamBTimeouts: Int = 2,
    val history: List<SetScore> = emptyList()
)

data class SetScore(
    val setNumber: Int = 0,
    val teamAScore: Int = 0,
    val teamBScore: Int = 0
)
