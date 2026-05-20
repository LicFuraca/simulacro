package com.example.simulacro.ui.login

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loginSuccess: Boolean = false
) {
    /**
     * Validación mínima: el botón se habilita sólo con datos plausibles.
     * Es una propiedad calculada (no se guarda): se recalcula sola al cambiar
     * `email`, `password` o `isLoading`.
     */
    val canSubmit: Boolean
        get() = email.isNotBlank() && password.length >= 6 && !isLoading
}
