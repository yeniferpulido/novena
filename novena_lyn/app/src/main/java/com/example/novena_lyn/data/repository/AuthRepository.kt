package com.example.novena_lyn.data.repository

import com.example.novena_lyn.data.model.User
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val _currentUser = MutableStateFlow<User?>(
        User(
            id = "demo_user_1",
            name = "Familia Pérez",
            email = "familia@navidad.com",
            avatarId = "gorro_santa",
            points = 250,
            novenaDayProgress = 1
        )
    )
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val firebaseAuth: FirebaseAuth? = try {
        FirebaseAuth.getInstance()
    } catch (_: Exception) {
        null
    }

    suspend fun signIn(email: String, pass: String): Result<User> {
        return try {
            if (firebaseAuth != null) {
                val result = firebaseAuth.signInWithEmailAndPassword(email, pass).await()
                val fbUser = result.user
                val user = User(
                    id = fbUser?.uid ?: "usr_${System.currentTimeMillis()}",
                    name = fbUser?.displayName ?: email.substringBefore("@").replaceFirstChar { it.uppercase() },
                    email = email,
                    avatarId = "gorro_santa",
                    points = 200
                )
                _currentUser.value = user
                Result.success(user)
            } else {
                // Modo sin conexión / local
                val user = User(
                    id = "local_${System.currentTimeMillis()}",
                    name = email.substringBefore("@").replaceFirstChar { it.uppercase() },
                    email = email,
                    points = 200
                )
                _currentUser.value = user
                Result.success(user)
            }
        } catch (e: Exception) {
            // Si falla Firebase (por red o credenciales), permitimos fallback informativo
            Result.failure(e)
        }
    }

    suspend fun register(name: String, email: String, pass: String, avatarId: String): Result<User> {
        return try {
            if (firebaseAuth != null) {
                val result = firebaseAuth.createUserWithEmailAndPassword(email, pass).await()
                val fbUser = result.user
                val user = User(
                    id = fbUser?.uid ?: "usr_${System.currentTimeMillis()}",
                    name = name.ifBlank { "Navideño Alegre" },
                    email = email,
                    avatarId = avatarId,
                    points = 300
                )
                _currentUser.value = user
                Result.success(user)
            } else {
                val user = User(
                    id = "local_${System.currentTimeMillis()}",
                    name = name.ifBlank { "Navideño Alegre" },
                    email = email,
                    avatarId = avatarId,
                    points = 300
                )
                _currentUser.value = user
                Result.success(user)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun loginAsGuest(name: String, avatarId: String): User {
        val guest = User(
            id = "guest_${System.currentTimeMillis().toString().takeLast(5)}",
            name = name.ifBlank { "Parrandero Navideño" },
            email = "invitado@novenafest.app",
            avatarId = avatarId,
            points = 150,
            isAnonymous = true
        )
        _currentUser.value = guest
        return guest
    }

    fun signOut() {
        try {
            firebaseAuth?.signOut()
        } catch (_: Exception) {}
        _currentUser.value = null
    }

    fun updatePoints(additionalPoints: Int) {
        val current = _currentUser.value ?: return
        val newPoints = (current.points + additionalPoints).coerceAtLeast(0)
        _currentUser.value = current.copy(points = newPoints)
    }

    fun updateProfile(name: String, avatarId: String) {
        val current = _currentUser.value ?: return
        _currentUser.value = current.copy(name = name, avatarId = avatarId)
    }
}
