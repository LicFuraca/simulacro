package com.example.simulacro.ui.register

data class RegisterUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val registerSuccess: Boolean = false
) {
    /**
     * Validación mínima para habilitar el botón.
     * La confirmación de contraseña y el formato de email llegan en el Bloque 11.
     */
    val canSubmit: Boolean
        get() = email.isNotBlank() && password.length >= 6 && !isLoading
}
