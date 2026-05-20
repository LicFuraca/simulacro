package com.example.simulacro.data.remote

import com.example.simulacro.data.remote.dto.QuoteDto
import retrofit2.http.GET

/**
 * Interfaz Retrofit de API Ninjas.
 *
 * La función es `suspend`: la llama una coroutine y devuelve el resultado
 * directo (`List<QuoteDto>`) en vez de un `Call<T>`. Retrofit suspende la
 * coroutine mientras dura la request y la reanuda con la respuesta.
 */
interface QuotesApi {

    @GET("v1/quotes")
    suspend fun getRandomQuote(): List<QuoteDto>
}
