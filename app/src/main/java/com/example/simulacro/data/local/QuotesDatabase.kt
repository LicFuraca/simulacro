package com.example.simulacro.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.simulacro.data.local.dao.FavoriteQuoteDao
import com.example.simulacro.data.local.entity.FavoriteQuoteEntity

/**
 * La base de datos: el punto de unión entre entidades y DAOs.
 *
 * - `entities`: las tablas que viven en esta base.
 * - `version`: número de esquema. Si cambiás una `@Entity` (agregás una columna,
 *   etc.) tenés que subir este número, o la app crashea al abrir una base vieja.
 *   Pasó a `2` al sumar la columna `userId` a `FavoriteQuoteEntity`.
 * - `exportSchema = false`: no exportamos el esquema a JSON. En una app de
 *   producción con migraciones reales conviene `true`; para aprender, `false`
 *   evita un warning de compilación.
 *
 * Es `abstract`: Room genera la subclase concreta (`QuotesDatabase_Impl`).
 */
@Database(
    entities = [FavoriteQuoteEntity::class],
    version = 2,
    exportSchema = false
)
abstract class QuotesDatabase : RoomDatabase() {
    abstract fun favoriteQuoteDao(): FavoriteQuoteDao
}
