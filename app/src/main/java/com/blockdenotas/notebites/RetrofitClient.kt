package com.blockdenotas.notebites


import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


object RetrofitClient {

    // URL Base para la API de Transcripción (ej. AssemblyAI o HappyScribe)
    // Se mantiene esta URL base para no romper el código de Recetas/Importación.
    private const val BASE_URL = "https://api.assemblyai.com/"
    // NOTA: Si usaste HappyScribe, esta URL era: "https://api.happyscribe.com/v1/"

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val recipeService: RecipeApiService by lazy {
        retrofit.create(RecipeApiService::class.java)
    }
}