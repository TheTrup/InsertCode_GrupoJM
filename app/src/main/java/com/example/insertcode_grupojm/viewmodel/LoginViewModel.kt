package com.example.insertcode_grupojm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.insertcode_grupojm.data.remote.ServidorConfig
import com.example.insertcode_grupojm.model.Usuario
import com.example.insertcode_grupojm.model.comoAppException
import com.example.insertcode_grupojm.repository.AjustesRepository
import com.example.insertcode_grupojm.repository.AuthRepository
import com.example.insertcode_grupojm.util.Validadores
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val correo: String = "",
    val clave: String = "",
    val errorCorreo: String? = null,
    val errorClave: String? = null,
    val cargando: Boolean = false,
    val mensaje: String? = null,
    val usuario: Usuario? = null,
    val host: String = ServidorConfig.HOST_EMULADOR
)

class LoginViewModel(
    private val auth: AuthRepository,
    private val ajustes: AjustesRepository,
    private val alCerrarSesion: suspend () -> Unit = {}
) : ViewModel() {

    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            val host = ajustes.host.first()
            ServidorConfig.host = host
            _estado.update { it.copy(host = host) }
        }
    }

    fun onCorreoChange(valor: String) = _estado.update { it.copy(correo = valor, errorCorreo = null, mensaje = null) }
    fun onClaveChange(valor: String) = _estado.update { it.copy(clave = valor, errorClave = null, mensaje = null) }
    fun consumirMensaje() = _estado.update { it.copy(mensaje = null) }

    fun iniciarSesion(onExito: (Usuario) -> Unit) {
        val actual = _estado.value
        val errorCorreo = Validadores.correo(actual.correo)
        val errorClave = Validadores.clave(actual.clave)
        if (errorCorreo != null || errorClave != null) {
            _estado.update { it.copy(errorCorreo = errorCorreo, errorClave = errorClave) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensaje = null) }
            try {
                val usuario = auth.login(actual.correo, actual.clave)
                _estado.update { it.copy(cargando = false, usuario = usuario, clave = "") }
                onExito(usuario)
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, mensaje = e.comoAppException().message) }
            }
        }
    }

    // Acceso con Google: llega el correo verificado por Google (o el elegido en el selector de cuentas).
    fun iniciarConGoogle(correo: String, nombre: String, onExito: (Usuario) -> Unit) {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensaje = null) }
            try {
                val usuario = auth.loginGoogle(correo, nombre)
                _estado.update { it.copy(cargando = false, usuario = usuario, clave = "") }
                onExito(usuario)
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, mensaje = e.comoAppException().message) }
            }
        }
    }

    fun mostrarMensaje(texto: String) = _estado.update { it.copy(mensaje = texto) }

    fun actualizarUsuario(usuario: Usuario) = _estado.update { it.copy(usuario = usuario) }

    // Cierra sesión y BORRA todo: correo, clave, token, usuario y copia local de pedidos.
    fun cerrarSesion() {
        auth.cerrarSesion()
        _estado.value = LoginUiState(host = _estado.value.host)
        viewModelScope.launch { alCerrarSesion() }
    }

    fun guardarHost(host: String) {
        val error = Validadores.host(host)
        if (error != null) {
            _estado.update { it.copy(mensaje = error) }
            return
        }
        val limpio = host.trim()
        ServidorConfig.host = limpio
        _estado.update { it.copy(host = limpio, mensaje = "Servidor configurado: $limpio") }
        viewModelScope.launch { ajustes.guardarHost(limpio) }
    }
}
