package com.example.agenciasoportunidades.model

data class RecuperarUiState(
    val correo: String = "",
    val nombre: String = "",
    val nuevaClave: String = "",
    val confirmarClave: String = "",
    val mensajeError: String? = null,
    val errores: RecuperarErrores = RecuperarErrores()
)
