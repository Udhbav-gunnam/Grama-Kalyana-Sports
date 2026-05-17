package com.gramakalyana.sports.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.gramakalyana.sports.data.model.User
import com.gramakalyana.sports.data.model.UserRole
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    override val currentUser: Flow<User?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val firebaseUser = firebaseAuth.currentUser
            if (firebaseUser == null) {
                trySend(null)
            } else {
                // We fetch the role from Firestore
                firestore.collection("users").document(firebaseUser.uid)
                    .get()
                    .addOnSuccessListener { document ->
                        val role = document.getString("role")?.let { UserRole.valueOf(it) } ?: UserRole.FAN
                        trySend(User(uid = firebaseUser.uid, email = firebaseUser.email ?: "", role = role))
                    }
                    .addOnFailureListener {
                        trySend(User(uid = firebaseUser.uid, email = firebaseUser.email ?: "", role = UserRole.FAN))
                    }
            }
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override suspend fun login(email: String, pass: String): Result<Unit> {
        return try {
            auth.signInWithEmailAndPassword(email, pass).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout() {
        auth.signOut()
    }

    override suspend fun getCurrentUserRole(): UserRole {
        val uid = auth.currentUser?.uid ?: return UserRole.FAN
        return try {
            val document = firestore.collection("users").document(uid).get().await()
            document.getString("role")?.let { UserRole.valueOf(it) } ?: UserRole.FAN
        } catch (e: Exception) {
            UserRole.FAN
        }
    }
}
