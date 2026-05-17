package com.gramakalyana.sports.data.model

data class User(
    val uid: String = "",
    val email: String = "",
    val role: UserRole = UserRole.FAN
)

enum class UserRole {
    ADMIN, SCORER, FAN
}
