package com.gramakalyana.sports.data.model

data class Tournament(
    val tournamentId: String = "",
    val tournamentName: String = "",
    val sportType: SportType = SportType.CRICKET,
    val venue: String = "",
    val startDate: Long = 0L,
    val endDate: Long = 0L,
    val teamIds: List<String> = emptyList(),
    val matchIds: List<String> = emptyList(),
    val adminId: String = ""
)
