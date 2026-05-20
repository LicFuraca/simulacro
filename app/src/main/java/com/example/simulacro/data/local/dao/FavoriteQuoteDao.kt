package com.example.simulacro.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.simulacro.data.local.entity.FavoriteQuoteEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object): la interfaz con las operaciones sobre la tabla.
 * Room genera la implementación real en tiempo de compilación (vía KSP).
 *
 * Patrón clave:
 * - **Lecturas como `Flow`**: `observeByUser()` no es `suspend`. Room emite la lista
 *   actual y, cada vez que la tabla cambia, vuelve a emitir sola. La UI se
 *   actualiza sin que nadie tenga que "avisar".
 * - **Escrituras como `suspend`**: `insert` y `delete` tocan disco, así que
 *   deben correr en una coroutine (fuera del hilo principal).
 */
@Dao
interface FavoriteQuoteDao {

    /**
     * Observa las favoritas de UN usuario, las más recientes primero.
     *
     * El filtro `WHERE userId = :userId` es lo que evita que una cuenta vea las
     * favoritas de otra: cada quien observa sólo sus propias filas.
     */
    @Query("SELECT * FROM favorite_quotes WHERE userId = :userId ORDER BY savedAt DESC")
    fun observeByUser(userId: String): Flow<List<FavoriteQuoteEntity>>

    /**
     * Inserta una favorita.
     *
     * `OnConflictStrategy.IGNORE`: si ya existe una fila que viola el índice
     * único (mismo userId + quote + author), Room descarta la inserción en vez
     * de crashear. Que un usuario marque dos veces la misma frase es una
     * no-operación.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(favorite: FavoriteQuoteEntity)

    /**
     * Borra una favorita de un usuario, identificándola por su contenido.
     *
     * El `userId` en el `WHERE` garantiza que un usuario sólo pueda borrar sus
     * propias favoritas, nunca las de otra cuenta.
     */
    @Query("DELETE FROM favorite_quotes WHERE userId = :userId AND quote = :quote AND author = :author")
    suspend fun deleteByContent(userId: String, quote: String, author: String)
}
