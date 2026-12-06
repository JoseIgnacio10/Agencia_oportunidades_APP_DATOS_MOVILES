package com.example.agenciasoportunidades.model

data class PerfilUiState(
    val id: Int = 0,
    val nombre: String = "",
    val correo: String = "",
    val perfil: String = "",
    val nuevaClave: String = "",
    val confirmarClave: String = "",
    val mensajeError: String? = null,
    val errores: PerfilErrores = PerfilErrores()
)
