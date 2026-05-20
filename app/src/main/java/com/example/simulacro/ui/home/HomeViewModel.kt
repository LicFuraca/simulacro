package com.example.simulacro.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.simulacro.domain.model.Quote
import com.example.simulacro.domain.repository.AuthRepository
import com.example.simulacro.domain.repository.QuotesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel de la pantalla principal.
 *
 * Depende de dos abstracciones de dominio:
 * - [QuotesRepository]: cargar frases y manejar favoritas.
 * - [AuthRepository]: sólo para cerrar sesión desde el botón de logout.
 *
 * Ninguna lo ata a Retrofit, Room o Firebase: ese es el punto de los
 * repositorios (Bloques 9 y 10).
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: QuotesRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        // Carga una primera frase al abrir la pantalla.
        loadNewQuote()
        // Empieza a escuchar las favoritas guardadas.
        observeFavorites()
    }

    /** Pide una frase nueva al repositorio y la agrega arriba de la lista. */
    fun loadNewQuote() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            // El repositorio devuelve un Result: éxito o fallo, sin try/catch acá.
            repository.fetchRandomQuotes()
                .onSuccess { newQuotes ->
                    _uiState.update { current ->
                        current.copy(
                            quotes = newQuotes + current.quotes,
                            isLoading = false
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "No se pudo cargar la frase: " +
                                (e.message ?: e.javaClass.simpleName)
                        )
                    }
                }
        }
    }

    /**
     * Observa las favoritas. El repositorio expone un `Flow` que re-emite ante
     * cada cambio; acá lo traducimos al `Set<String>` que la UI usa para el
     * corazón. Por eso [toggleFavorite] no toca `_uiState`.
     */
    private fun observeFavorites() {
        viewModelScope.launch {
            repository.observeFavorites().collect { favorites ->
                _uiState.update { current ->
                    current.copy(favoriteIds = favorites.map { it.text }.toSet())
                }
            }
        }
    }

    /** Marca o desmarca una frase como favorita a través del repositorio. */
    fun toggleFavorite(quote: Quote) {
        viewModelScope.launch {
            if (quote.text in _uiState.value.favoriteIds) {
                repository.removeFavorite(quote)
            } else {
                repository.addFavorite(quote)
            }
        }
    }

    /** Cierra la sesión de Firebase. La navegación a Login la maneja la UI. */
    fun logout() {
        authRepository.logout()
    }
}
