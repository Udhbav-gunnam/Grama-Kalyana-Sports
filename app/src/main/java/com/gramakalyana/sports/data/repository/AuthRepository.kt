package com.gramakalyana.sports.data.repository

import com.gramakalyana.sports.data.model.User
import com.gramakalyana.sports.data.model.UserRole
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<User?>
    suspend fun login(email: String, pass: String): Result<Unit>
    suspend fun logout()
    suspend fun getCurrentUserRole(): UserRole
}
