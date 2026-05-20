package com.example.simulacro.domain.model

/**
 * Modelo de DOMINIO: la frase "limpia" que usan la UI y los ViewModels.
 *
 * No conoce a Retrofit (no tiene anotaciones de Moshi) ni a Room (no es una
 * `@Entity`). Es el lenguaje común de la app: las capas de datos traducen sus
 * modelos propios ([com.example.simulacro.data.remote.dto.QuoteDto],
 * [com.example.simulacro.data.local.entity.FavoriteQuoteEntity]) a este modelo
 * mediante mappers.
 */
data class Quote(
    val text: String,
    val author: String,
    val category: String
)
