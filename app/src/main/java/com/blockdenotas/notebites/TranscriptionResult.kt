package com.blockdenotas.notebites

data class TranscriptionResult(
    val id: String,
    val status: String,
    val text: String? = null // El texto transcrito
)