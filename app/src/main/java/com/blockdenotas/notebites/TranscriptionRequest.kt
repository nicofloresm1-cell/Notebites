package com.blockdenotas.notebites

data class TranscriptionRequest(
    val audio_url: String // Clave esperada por AssemblyAI para la URL del video/audio
)