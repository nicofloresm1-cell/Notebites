package com.blockdenotas.notebites

data class RecipeScrapeResponse(
    // El nombre de las variables debe coincidir con las claves del JSON de la API
    val title: String,
    val ingredients: List<String>,
    val instructions: List<String>
)