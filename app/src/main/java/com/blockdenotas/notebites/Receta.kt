package com.blockdenotas.notebites


data class Receta(
    // ID único de Firebase (clave para el CRUD)
    val id: String = "",

    val titulo: String = "",
    val descripcion: String = "",
    val activa: Boolean? = true,
    // ID del usuario que creó la receta (seguridad y filtro)
    val userId: String = ""

)