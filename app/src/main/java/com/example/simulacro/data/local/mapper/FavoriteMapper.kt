package com.example.simulacro.data.local.mapper

import com.example.simulacro.data.local.entity.FavoriteQuoteEntity
import com.example.simulacro.domain.model.Quote

/**
 * Mapper DOMINIO -> PERSISTENCIA: prepara una frase para guardarla en Room.
 *
 * Necesita el `userId` del dueño porque [Quote] es un modelo de dominio puro y
 * no lo conoce: la pertenencia es un detalle de persistencia. El repositorio lo
 * obtiene de la sesión actual y lo pasa acá.
 *
 * El `id` y el `savedAt` quedan con sus valores por defecto: Room asigna el
 * `id` al insertar y `savedAt` se completa con la hora actual.
 */
fun Quote.toEntity(userId: String): FavoriteQuoteEntity =
    FavoriteQuoteEntity(userId = userId, quote = text, author = author, category = category)

/** Mapper PERSISTENCIA -> DOMINIO: traduce una fila de Room a la frase limpia. */
fun FavoriteQuoteEntity.toDomain(): Quote =
    Quote(text = quote, author = author, category = category)
