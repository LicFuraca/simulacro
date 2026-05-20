package com.example.simulacro.data.repository

import com.example.simulacro.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Implementación de [AuthRepository] sobre Firebase Auth.
 *
 * Firebase devuelve `Task<T>` (una API de callbacks de Google Play Services).
 * `.await()` —de `kotlinx-coroutines-play-services`— convierte ese `Task` en
 * algo que una coroutine puede esperar con `suspend`, sin callbacks.
 *
 * El try/catch vive acá: el ViewModel sólo recibe un `Result`.
 */
class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<Unit> =
        try {
            auth.signInWithEmailAndPassword(email, password).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun register(email: String, password: String): Result<Unit> =
        try {
            auth.createUserWithEmailAndPassword(email, password).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }

    // No es suspend: leer el usuario actual es instantáneo, no toca la red.
    // Firebase guarda la sesión en disco, así que sobrevive a cerrar la app.
    override fun isLoggedIn(): Boolean = auth.currentUser != null

    // El `uid` lo genera Firebase al crear la cuenta y no cambia nunca.
    override fun currentUserId(): String? = auth.currentUser?.uid

    override fun logout() = auth.signOut()
}
