package com.example.simulacro.di

import android.content.Context
import androidx.room.Room
import com.example.simulacro.data.local.QuotesDatabase
import com.example.simulacro.data.local.dao.FavoriteQuoteDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo Hilt que provee la capa de persistencia.
 *
 * Igual que [NetworkModule], usa `@Provides` porque `QuotesDatabase` se
 * construye con un builder (`Room.databaseBuilder`), no con un constructor
 * que podamos anotar con `@Inject`.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideQuotesDatabase(
        @ApplicationContext context: Context
    ): QuotesDatabase =
        Room.databaseBuilder(
            context,
            QuotesDatabase::class.java,
            "quotes.db"
        )
            // Si cambia el esquema sin migración escrita, Room recrea la base
            // desde cero (se pierden los datos). Aceptable mientras aprendemos;
            // en producción se escribe una `Migration` para no perder nada.
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    /**
     * El DAO sale de la base. No necesita `@Singleton`: Room ya cachea y
     * devuelve siempre la misma instancia del DAO.
     */
    @Provides
    fun provideFavoriteQuoteDao(database: QuotesDatabase): FavoriteQuoteDao =
        database.favoriteQuoteDao()
}
