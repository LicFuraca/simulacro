package com.example.simulacro.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.simulacro.domain.model.Quote
import com.example.simulacro.domain.repository.QuotesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel de la pantalla de favoritas.
 *
 * Tras el refactor del Bloque 9 depende sólo del [QuotesRepository]: ya no
 * conoce el DAO de Room ni la entidad. Pide y recibe [Quote] de dominio.
 */
@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: QuotesRepository
) : ViewModel() {

    private val _favorites = MutableStateFlow<List<Quote>>(emptyList())
    val favorites: StateFlow<List<Quote>> = _favorites.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeFavorites().collect { favorites ->
                _favorites.value = favorites
            }
        }
    }

    /** Quita una frase de favoritas tocando el corazón en esta pantalla. */
    fun removeFavorite(quote: Quote) {
        viewModelScope.launch {
            repository.removeFavorite(quote)
        }
    }
}
