package com.example.simulacro.data.remote.mapper

import com.example.simulacro.data.remote.dto.QuoteDto
import com.example.simulacro.domain.model.Quote

/**
 * Mapper RED -> DOMINIO.
 *
 * Aísla al resto de la app del JSON de API Ninjas: si mañana la API renombra
 * el campo "quote" a "text", sólo se toca [QuoteDto] y este archivo.
 *
 * Antes esta conversión vivía como función privada en `HomeViewModel`; el
 * Bloque 9 la extrae acá para que sea reutilizable y testeable.
 */
fun QuoteDto.toDomain(): Quote =
    Quote(text = quote, author = author, category = category)
