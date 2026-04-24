// QuoteRetrofitClient.kt

package com.blockdenotas.notebites

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object QuoteRetrofitClient {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://zenquotes.io/api/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val quoteService: QuoteService by lazy {
        retrofit.create(QuoteService::class.java)
    }
}

