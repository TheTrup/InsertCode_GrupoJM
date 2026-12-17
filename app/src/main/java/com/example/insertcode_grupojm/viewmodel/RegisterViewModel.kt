package com.example.insertcode_grupojm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.insertcode_grupojm.model.Usuario
import com.example.insertcode_grupojm.model.comoAppException
import com.example.insertcode_grupojm.repository.AuthRepository
import com.example.insertcode_grupojm.util.Validadores
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// El registro pide SOLO correo y contraseña escrita dos veces.
data class RegisterUiState(
    val correo: String = "",
    val clave: String = "",
    val confirmarClave: String = "",
    val errorCorreo: String? = null,
    val errorClave: String? = null,
    val errorConfirmar: String? = null,
    val cargando: Boolean = false,
    val mensaje: String? = null
)

class RegisterViewModel(private val auth: AuthRepository) : ViewModel() {

    private val _estado = MutableStateFlow(RegisterUiState())
    val estado: StateFlow<RegisterUiState> = _estado.asStateFlow()

    fun onCorreoChange(v: String) = _estado.update { it.copy(correo = v, errorCorreo = null, mensaje = null) }
    fun onClaveChange(v: String) = _estado.update { it.copy(clave = v, errorClave = null, mensaje = null) }
    fun onConfirmarChange(v: String) = _estado.update { it.copy(confirmarClave = v, errorConfirmar = null, mensaje = null) }

    fun registrar(onExito: (Usuario) -> Unit) {
        val e = _estado.value
        val errorCorreo = Validadores.correo(e.correo)
        val errorClave = Validadores.clave(e.clave)
        val errorConfirmar = Validadores.confirmarClave(e.clave, e.confirmarClave)
        if (errorCorreo != null || errorClave != null || errorConfirmar != null) {
            _estado.update { it.copy(errorCorreo = errorCorreo, errorClave = errorClave, errorConfirmar = errorConfirmar) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensaje = null) }
            try {
                val usuario = auth.registrar(e.correo, e.clave, e.confirmarClave)
                _estado.value = RegisterUiState()
                onExito(usuario)
            } catch (ex: Exception) {
                _estado.update { it.copy(cargando = false, mensaje = ex.comoAppException().message) }
            }
        }
    }
}
