package com.example.simulacro.di

import com.google.firebase.auth.FirebaseAuth
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo Hilt que provee la capa de Firebase.
 *
 * `FirebaseAuth.getInstance()` es una clase de librería externa: no podemos
 * anotar su constructor con `@Inject`, así que la entregamos vía `@Provides`,
 * igual que [NetworkModule] con Retrofit o [DatabaseModule] con Room.
 */
@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()
}
