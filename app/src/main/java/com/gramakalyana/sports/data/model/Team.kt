package com.gramakalyana.sports.data.model

data class Team(
    val teamId: String = "",
    val teamName: String = "",
    val logoUrl: String = "",
    val playerIds: List<String> = emptyList()
)
