package com.example.agenciasoportunidades.model

sealed class Rol(val nombre: String) {

    open fun puedeCrearOportunidades(): Boolean = false

    open fun puedeEditarOportunidades(): Boolean = false

    open fun puedeCambiarEstado(): Boolean = false

    open fun puedeRegistrarGestiones(): Boolean = false

    open fun puedeGestionarEventos(): Boolean = false

    open fun puedeGestionarActivaciones(): Boolean = false

    open fun soloVeConfirmadas(): Boolean = false

    object Ejecutivo : Rol("Ejecutivo comercial") {
        override fun puedeCrearOportunidades() = true
        override fun puedeEditarOportunidades() = true
        override fun puedeRegistrarGestiones() = true
    }

    object Supervisor : Rol("Supervisor comercial") {
        override fun puedeEditarOportunidades() = true
        override fun puedeCambiarEstado() = true
        override fun puedeRegistrarGestiones() = true
        override fun puedeGestionarEventos() = true
    }

    object Activaciones : Rol("Gestión de activaciones") {
        override fun puedeGestionarActivaciones() = true
        override fun soloVeConfirmadas() = true
    }

    object Administrador : Rol("Administrador") {
        override fun puedeCrearOportunidades() = true
        override fun puedeEditarOportunidades() = true
        override fun puedeCambiarEstado() = true
        override fun puedeRegistrarGestiones() = true
        override fun puedeGestionarEventos() = true
    }

    companion object {
        fun desdePerfil(perfil: String?): Rol? =
            listOf(Ejecutivo, Supervisor, Activaciones, Administrador).firstOrNull { it.nombre == perfil }
    }
}
