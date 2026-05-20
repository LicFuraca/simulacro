package com.example.simulacro.domain.repository

/**
 * Contrato de autenticación.
 *
 * Igual que [QuotesRepository], vive en `domain/` y no sabe que detrás hay
 * Firebase: los ViewModels dependen de esta interfaz. Mañana se podría cambiar
 * Firebase por otro backend de auth tocando sólo la implementación.
 */
interface AuthRepository {

    /** Inicia sesión con email/contraseña. `Result` encapsula éxito o error. */
    suspend fun login(email: String, password: String): Result<Unit>

    /** Crea una cuenta nueva con email/contraseña. */
    suspend fun register(email: String, password: String): Result<Unit>

    /** `true` si ya hay un usuario con sesión iniciada (sesión persistente). */
    fun isLoggedIn(): Boolean

    /**
     * UID del usuario logueado, o `null` si no hay sesión.
     *
     * Es el identificador estable de la cuenta: lo usan las capas de datos
     * (ej. Room) para separar los datos locales de cada usuario.
     */
    fun currentUserId(): String?

    /** Cierra la sesión actual. */
    fun logout()
}
