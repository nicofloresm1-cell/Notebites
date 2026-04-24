package com.blockdenotas.notebites

// TranscriptionJob.kt (Respuesta inicial al POST)
data class TranscriptionJob(
    val id: String,
    val status: String, // "queued", "processing", "completed"
    val error: String? = null
)