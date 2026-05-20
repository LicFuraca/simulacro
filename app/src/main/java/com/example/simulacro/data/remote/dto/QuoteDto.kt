package com.example.simulacro.data.remote.dto

import com.squareup.moshi.JsonClass

/**
 * Modelo de RED: matchea exactamente el JSON que devuelve API Ninjas.
 *
 * Está separado del modelo de dominio [com.example.simulacro.domain.model.Quote]
 * a propósito: si mañana la API renombra "quote" a "text", sólo se toca este
 * archivo y el mapper, sin propagar el cambio a la UI.
 *
 * `@JsonClass(generateAdapter = true)` hace que Moshi genere el adapter en
 * tiempo de compilación (vía KSP), sin reflexión en runtime.
 */
@JsonClass(generateAdapter = true)
data class QuoteDto(
    val quote: String,
    val author: String,
    val category: String
)
