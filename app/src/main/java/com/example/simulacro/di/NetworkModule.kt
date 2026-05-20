package com.example.simulacro.di

import com.example.simulacro.BuildConfig
import com.example.simulacro.data.remote.QuotesApi
import com.squareup.moshi.Moshi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Singleton

/**
 * Módulo Hilt que provee la capa de red.
 *
 * Usa `@Provides` (no `@Inject constructor`) porque Retrofit, OkHttp y Moshi
 * son clases de librerías externas: no podemos abrir su código para anotarlas.
 * `@InstallIn(SingletonComponent::class)` + `@Singleton` => una sola instancia
 * de cada una para toda la app.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val BASE_URL = "https://api.api-ninjas.com/"

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            // Interceptor que agrega el header X-Api-Key a TODAS las requests.
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("X-Api-Key", BuildConfig.API_NINJAS_KEY)
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideMoshi(): Moshi = Moshi.Builder().build()

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, moshi: Moshi): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

    @Provides
    @Singleton
    fun provideQuotesApi(retrofit: Retrofit): QuotesApi =
        retrofit.create(QuotesApi::class.java)
}
