package com.example.agenciasoportunidades.viewmodel

import android.app.Application
import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.agenciasoportunidades.model.PerfilErrores
import com.example.agenciasoportunidades.model.PerfilUiState
import com.example.agenciasoportunidades.model.RecuperarErrores
import com.example.agenciasoportunidades.model.RecuperarUiState
import com.example.agenciasoportunidades.model.RegistroErrores
import com.example.agenciasoportunidades.model.RegistroUiState
import com.example.agenciasoportunidades.model.data.local.AppDatabase
import com.example.agenciasoportunidades.model.data.local.UsuarioEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UsuarioViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.getDatabase(app).usuarioDao()

    private val formatoCorreo = Regex("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")

    private val _registro = MutableStateFlow(RegistroUiState())

    val registro: StateFlow<RegistroUiState> = _registro

    private val _recuperar = MutableStateFlow(RecuperarUiState())

    val recuperar: StateFlow<RecuperarUiState> = _recuperar

    private val _perfil = MutableStateFlow(PerfilUiState())

    val perfil: StateFlow<PerfilUiState> = _perfil

    fun nuevoRegistro() {
        _registro.value = RegistroUiState()
    }

    fun onRegistroNombreChange(valor: String) {
        _registro.update { it.copy(nombre = valor, mensajeError = null, errores = it.errores.copy(nombre = null)) }
    }

    fun onRegistroCorreoChange(valor: String) {
        _registro.update { it.copy(correo = valor, mensajeError = null, errores = it.errores.copy(correo = null)) }
    }

    fun onRegistroClaveChange(valor: String) {
        _registro.update { it.copy(clave = valor, errores = it.errores.copy(clave = null)) }
    }

    fun onRegistroConfirmarChange(valor: String) {
        _registro.update { it.copy(confirmarClave = valor, errores = it.errores.copy(confirmarClave = null)) }
    }

    fun onRegistroPerfilChange(valor: String) {
        _registro.update { it.copy(perfil = valor) }
    }

    fun validarRegistro(): Boolean {
        val estadoActual = _registro.value

        val errores = RegistroErrores(
            nombre = if (estadoActual.nombre.isBlank()) "El nombre es obligatorio" else null,
            correo = when {
                estadoActual.correo.isBlank() -> "El correo es obligatorio"
                !formatoCorreo.matches(estadoActual.correo.trim()) -> "Ingresa un correo válido (ej: nombre@empresa.cl)"
                else -> null
            },
            clave = when {
                estadoActual.clave.isBlank() -> "La clave es obligatoria"
                estadoActual.clave.length < 6 -> "La clave debe tener al menos 6 caracteres"
                else -> null
            },
            confirmarClave = when {
                estadoActual.confirmarClave.isBlank() -> "Confirma la clave"
                estadoActual.confirmarClave != estadoActual.clave -> "Las claves no coinciden"
                else -> null
            }
        )

        val hayErrores = listOfNotNull(
            errores.nombre,
            errores.correo,
            errores.clave,
            errores.confirmarClave
        ).isNotEmpty()

        _registro.update { it.copy(errores = errores) }

        return !hayErrores
    }

    fun registrar(onListo: () -> Unit) {
        val a = _registro.value
        viewModelScope.launch {
            try {
                dao.insertarUsuario(
                    UsuarioEntity(
                        nombre = a.nombre.trim(),
                        correo = a.correo.trim().lowercase(),
                        clave = a.clave,
                        perfil = a.perfil
                    )
                )
                _registro.value = RegistroUiState()
                onListo()
            } catch (e: SQLiteConstraintException) {
                _registro.update { it.copy(mensajeError = "Ya existe una cuenta con ese correo") }
            } catch (e: Exception) {
                _registro.update { it.copy(mensajeError = "No se pudo crear la cuenta, intenta de nuevo") }
            }
        }
    }

    fun nuevaRecuperacion() {
        _recuperar.value = RecuperarUiState()
    }

    fun onRecuperarCorreoChange(valor: String) {
        _recuperar.update { it.copy(correo = valor, mensajeError = null, errores = it.errores.copy(correo = null)) }
    }

    fun onRecuperarNombreChange(valor: String) {
        _recuperar.update { it.copy(nombre = valor, mensajeError = null, errores = it.errores.copy(nombre = null)) }
    }

    fun onRecuperarClaveChange(valor: String) {
        _recuperar.update { it.copy(nuevaClave = valor, errores = it.errores.copy(nuevaClave = null)) }
    }

    fun onRecuperarConfirmarChange(valor: String) {
        _recuperar.update { it.copy(confirmarClave = valor, errores = it.errores.copy(confirmarClave = null)) }
    }

    fun validarRecuperacion(): Boolean {
        val estadoActual = _recuperar.value

        val errores = RecuperarErrores(
            correo = when {
                estadoActual.correo.isBlank() -> "El correo es obligatorio"
                !formatoCorreo.matches(estadoActual.correo.trim()) -> "Ingresa un correo válido (ej: nombre@empresa.cl)"
                else -> null
            },
            nombre = if (estadoActual.nombre.isBlank()) "Ingresa el nombre registrado en la cuenta" else null,
            nuevaClave = when {
                estadoActual.nuevaClave.isBlank() -> "La nueva clave es obligatoria"
                estadoActual.nuevaClave.length < 6 -> "La clave debe tener al menos 6 caracteres"
                else -> null
            },
            confirmarClave = when {
                estadoActual.confirmarClave.isBlank() -> "Confirma la nueva clave"
                estadoActual.confirmarClave != estadoActual.nuevaClave -> "Las claves no coinciden"
                else -> null
            }
        )

        val hayErrores = listOfNotNull(
            errores.correo,
            errores.nombre,
            errores.nuevaClave,
            errores.confirmarClave
        ).isNotEmpty()

        _recuperar.update { it.copy(errores = errores) }

        return !hayErrores
    }

    fun restablecerClave(onListo: () -> Unit) {
        val a = _recuperar.value
        viewModelScope.launch {
            try {
                val usuario = dao.buscarPorCorreo(a.correo.trim().lowercase())
                when {
                    usuario == null ->
                        _recuperar.update { it.copy(mensajeError = "No existe una cuenta con ese correo") }
                    !usuario.nombre.equals(a.nombre.trim(), ignoreCase = true) ->
                        _recuperar.update { it.copy(mensajeError = "El nombre no coincide con la cuenta") }
                    else -> {
                        dao.actualizarClave(usuario.id, a.nuevaClave)
                        _recuperar.value = RecuperarUiState()
                        onListo()
                    }
                }
            } catch (e: Exception) {
                _recuperar.update { it.copy(mensajeError = "No se pudo cambiar la clave, intenta de nuevo") }
            }
        }
    }

    fun cargarPerfil(correo: String) {
        viewModelScope.launch {
            val usuario = dao.buscarPorCorreo(correo.trim().lowercase())
            _perfil.value = if (usuario != null) {
                PerfilUiState(
                    id = usuario.id,
                    nombre = usuario.nombre,
                    correo = usuario.correo,
                    perfil = usuario.perfil
                )
            } else {
                PerfilUiState(mensajeError = "No se encontró el usuario")
            }
        }
    }

    fun onPerfilNombreChange(valor: String) {
        _perfil.update { it.copy(nombre = valor, mensajeError = null, errores = it.errores.copy(nombre = null)) }
    }

    fun onPerfilClaveChange(valor: String) {
        _perfil.update { it.copy(nuevaClave = valor, errores = it.errores.copy(nuevaClave = null)) }
    }

    fun onPerfilConfirmarChange(valor: String) {
        _perfil.update { it.copy(confirmarClave = valor, errores = it.errores.copy(confirmarClave = null)) }
    }

    fun validarPerfil(): Boolean {
        val estadoActual = _perfil.value

        val errores = PerfilErrores(
            nombre = if (estadoActual.nombre.isBlank()) "El nombre es obligatorio" else null,
            nuevaClave = if (estadoActual.nuevaClave.isNotEmpty() && estadoActual.nuevaClave.length < 6)
                "La clave debe tener al menos 6 caracteres"
            else null,
            confirmarClave = if (estadoActual.nuevaClave.isNotEmpty() && estadoActual.confirmarClave != estadoActual.nuevaClave)
                "Las claves no coinciden"
            else null
        )

        val hayErrores = listOfNotNull(
            errores.nombre,
            errores.nuevaClave,
            errores.confirmarClave
        ).isNotEmpty()

        _perfil.update { it.copy(errores = errores) }

        return !hayErrores
    }

    fun guardarPerfil(onListo: (String) -> Unit) {
        val a = _perfil.value
        viewModelScope.launch {
            try {
                val usuario = dao.buscarPorCorreo(a.correo)
                if (usuario == null) {
                    _perfil.update { it.copy(mensajeError = "No se encontró el usuario") }
                } else {
                    dao.actualizarUsuario(
                        usuario.copy(
                            nombre = a.nombre.trim(),
                            clave = a.nuevaClave.ifEmpty { usuario.clave }
                        )
                    )
                    _perfil.update { it.copy(nuevaClave = "", confirmarClave = "") }
                    onListo(a.nombre.trim())
                }
            } catch (e: Exception) {
                _perfil.update { it.copy(mensajeError = "No se pudo guardar el perfil, intenta de nuevo") }
            }
        }
    }
}
