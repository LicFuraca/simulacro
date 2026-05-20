package com.example.simulacro.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Tabla SQLite de frases favoritas.
 *
 * `@Entity` convierte esta `data class` en una tabla: cada propiedad es una
 * columna y cada instancia, una fila. Room genera el `CREATE TABLE` por nosotros.
 *
 * - `@PrimaryKey(autoGenerate = true)`: SQLite asigna el `id` solo (1, 2, 3...).
 *   Por eso arranca en `0`: ese valor es un placeholder hasta que se inserta.
 * - `userId`: el UID de Firebase del dueño de la favorita. Sin esta columna la
 *   tabla era global: todas las cuentas compartían las mismas favoritas, así
 *   que un usuario veía (y pisaba) las del otro. Con `userId` cada fila sabe a
 *   quién pertenece y el DAO filtra por él en cada query.
 * - `indices = [Index(..., unique = true)]`: índice único sobre
 *   (userId, quote, author). Evita que un MISMO usuario guarde dos veces la
 *   misma frase, pero permite que dos usuarios distintos la tengan cada uno
 *   como favorita. El índice anterior, sólo (quote, author), lo impedía.
 * - `savedAt`: timestamp para poder ordenar "más recientes primero".
 */
@Entity(
    tableName = "favorite_quotes",
    indices = [Index(value = ["userId", "quote", "author"], unique = true)]
)
data class FavoriteQuoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val quote: String,
    val author: String,
    val category: String,
    val savedAt: Long = System.currentTimeMillis()
)
