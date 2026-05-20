package com.example.simulacro.domain.repository

import com.example.simulacro.domain.model.Quote
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de acceso a frases.
 *
 * Vive en `domain/` y NO sabe de dónde salen los datos: hoy es Retrofit + Room,
 * mañana podría ser otra API, o un objeto falso en un test. Los ViewModels
 * dependen de esta interfaz, nunca de la implementación concreta
 * (inversión de dependencias). Hilt decide qué implementación inyectar
 * mediante `@Binds` en `RepositoryModule`.
 */
interface QuotesRepository {

    /**
     * Trae frases nuevas de la API.
     *
     * Devuelve `Result`: el éxito trae la lista; el fallo, la excepción. Así el
     * try/catch vive acá (en la capa de datos) y el ViewModel sólo decide qué
     * mostrar, sin saber que detrás hay red.
     */
    suspend fun fetchRandomQuotes(): Result<List<Quote>>

    /** Observa las frases favoritas guardadas. Re-emite ante cada cambio. */
    fun observeFavorites(): Flow<List<Quote>>

    /** Guarda una frase como favorita. */
    suspend fun addFavorite(quote: Quote)

    /** Quita una frase de favoritas. */
    suspend fun removeFavorite(quote: Quote)
}
