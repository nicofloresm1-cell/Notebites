package com.blockdenotas.notebites


import retrofit2.http.GET



interface QuoteService {
    @GET("random")
    suspend fun getRandomQuote(): List<QuoteResponse>
}