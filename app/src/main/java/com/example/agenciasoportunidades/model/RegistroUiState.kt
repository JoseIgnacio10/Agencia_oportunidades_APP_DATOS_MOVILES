package com.example.agenciasoportunidades.model

data class RegistroUiState(
    val nombre: String = "",
    val correo: String = "",
    val clave: String = "",
    val confirmarClave: String = "",
    val perfil: String = "Ejecutivo comercial",
    val mensajeError: String? = null,
    val errores: RegistroErrores = RegistroErrores()
)
