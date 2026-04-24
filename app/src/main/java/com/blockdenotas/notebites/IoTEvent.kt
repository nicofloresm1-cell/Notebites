package com.blockdenotas.notebites

data class IoTEvent(
    val tipo: String = "",
    val descripcion: String = "",
    val timestamp: Long = System.currentTimeMillis()
)