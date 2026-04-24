package com.blockdenotas.notebites

// RecipeApiService.kt

// RecipeApiService.kt

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface RecipeApiService {

    // 1. POST para iniciar la transcripción
    // El endpoint real y el Body dependen de la API de HappyScribe
    @POST("v1/transcription")
    suspend fun createTranscriptionJob(
        @Header("Authorization") apiKey: String, // Usar 'Bearer TU_CLAVE'
        @Body request: TranscriptionRequest
    ): TranscriptionJob

    // 2. GET para consultar el estado del trabajo
    @GET("v1/transcription/{jobId}")
    suspend fun getTranscriptionResult(
        @Header("Authorization") apiKey: String,
        @Path("jobId") jobId: String
    ): TranscriptionResult
}