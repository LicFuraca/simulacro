package com.example.simulacro.di

import com.example.simulacro.data.repository.AuthRepositoryImpl
import com.example.simulacro.data.repository.QuotesRepositoryImpl
import com.example.simulacro.domain.repository.AuthRepository
import com.example.simulacro.domain.repository.QuotesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo Hilt que ata cada interfaz de repositorio con su implementación.
 *
 * `@Binds` le dice a Hilt: "cuando alguien pida un [QuotesRepository], dale un
 * [QuotesRepositoryImpl]". No escribimos el cuerpo de la función —Hilt lo
 * genera—, por eso el módulo y los métodos son `abstract`.
 *
 * Es más eficiente que `@Provides`: no genera una fábrica con código nuestro,
 * sólo registra la equivalencia interfaz -> implementación.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindQuotesRepository(
        impl: QuotesRepositoryImpl
    ): QuotesRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository
}
