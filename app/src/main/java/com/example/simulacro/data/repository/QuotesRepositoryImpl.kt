package com.example.simulacro.data.repository

import com.example.simulacro.data.local.dao.FavoriteQuoteDao
import com.example.simulacro.data.local.mapper.toDomain
import com.example.simulacro.data.local.mapper.toEntity
import com.example.simulacro.data.remote.QuotesApi
import com.example.simulacro.data.remote.mapper.toDomain
import com.example.simulacro.domain.model.Quote
import com.example.simulacro.domain.repository.AuthRepository
import com.example.simulacro.domain.repository.QuotesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Implementación del repositorio: combina la fuente remota (Retrofit) y la
 * local (Room) detrás de la interfaz [QuotesRepository].
 *
 * Acá adentro viven los mappers, el try/catch de red y las llamadas al DAO.
 * El ViewModel que recibe un [QuotesRepository] ya no sabe que existe una API
 * ni una base de datos: sólo pide y recibe modelos de dominio ([Quote]).
 *
 * Nota: se importan dos extensiones llamadas `toDomain` (una para `QuoteDto`,
 * otra para `FavoriteQuoteEntity`). Kotlin las distingue por el tipo receptor.
 */
class QuotesRepositoryImpl @Inject constructor(
    private val quotesApi: QuotesApi,
    private val favoriteQuoteDao: FavoriteQuoteDao,
    private val authRepository: AuthRepository
) : QuotesRepository {

    override suspend fun fetchRandomQuotes(): Result<List<Quote>> =
        try {
            Result.success(quotesApi.getRandomQuote().map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }

    /**
     * Las favoritas se filtran por el usuario logueado: cada cuenta ve sólo las
     * suyas. El `userId` se lee al pedir el `Flow`; como el ViewModel se crea de
     * nuevo en cada login, siempre arranca con el usuario correcto. Sin sesión
     * (caso defensivo) se devuelve una lista vacía.
     */
    override fun observeFavorites(): Flow<List<Quote>> {
        val userId = authRepository.currentUserId() ?: return flowOf(emptyList())
        return favoriteQuoteDao.observeByUser(userId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun addFavorite(quote: Quote) {
        val userId = authRepository.currentUserId() ?: return
        favoriteQuoteDao.insert(quote.toEntity(userId))
    }

    override suspend fun removeFavorite(quote: Quote) {
        val userId = authRepository.currentUserId() ?: return
        favoriteQuoteDao.deleteByContent(userId, quote.text, quote.author)
    }
}
