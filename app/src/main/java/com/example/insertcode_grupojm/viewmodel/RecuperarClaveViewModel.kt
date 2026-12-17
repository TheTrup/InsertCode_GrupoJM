package com.example.insertcode_grupojm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.insertcode_grupojm.model.comoAppException
import com.example.insertcode_grupojm.repository.AuthRepository
import com.example.insertcode_grupojm.util.Validadores
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PasoRecuperacion { CORREO, CODIGO, LISTO }

data class RecuperarUiState(
    val paso: PasoRecuperacion = PasoRecuperacion.CORREO,
    val correo: String = "",
    val codigoDemo: String = "",
    val codigo: String = "",
    val nueva: String = "",
    val confirmar: String = "",
    val errorCorreo: String? = null,
    val errorCodigo: String? = null,
    val errorNueva: String? = null,
    val errorConfirmar: String? = null,
    val cargando: Boolean = false,
    val mensaje: String? = null
)

class RecuperarClaveViewModel(private val auth: AuthRepository) : ViewModel() {

    private val _estado = MutableStateFlow(RecuperarUiState())
    val estado: StateFlow<RecuperarUiState> = _estado.asStateFlow()

    fun onCorreoChange(v: String) = _estado.update { it.copy(correo = v, errorCorreo = null, mensaje = null) }
    fun onCodigoChange(v: String) = _estado.update { it.copy(codigo = v.filter(Char::isDigit).take(6), errorCodigo = null, mensaje = null) }
    fun onNuevaChange(v: String) = _estado.update { it.copy(nueva = v, errorNueva = null, mensaje = null) }
    fun onConfirmarChange(v: String) = _estado.update { it.copy(confirmar = v, errorConfirmar = null, mensaje = null) }

    fun solicitarCodigo() {
        val error = Validadores.correo(_estado.value.correo)
        if (error != null) {
            _estado.update { it.copy(errorCorreo = error) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensaje = null) }
            try {
                val codigo = auth.solicitarCodigo(_estado.value.correo)
                _estado.update { it.copy(cargando = false, paso = PasoRecuperacion.CODIGO, codigoDemo = codigo) }
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, mensaje = e.comoAppException().message) }
            }
        }
    }

    fun restablecer() {
        val e = _estado.value
        val errorCodigo = Validadores.codigo(e.codigo)
        val errorNueva = Validadores.clave(e.nueva)
        val errorConfirmar = Validadores.confirmarClave(e.nueva, e.confirmar)
        if (errorCodigo != null || errorNueva != null || errorConfirmar != null) {
            _estado.update { it.copy(errorCodigo = errorCodigo, errorNueva = errorNueva, errorConfirmar = errorConfirmar) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensaje = null) }
            try {
                auth.restablecer(e.correo, e.codigo, e.nueva, e.confirmar)
                _estado.update { it.copy(cargando = false, paso = PasoRecuperacion.LISTO, nueva = "", confirmar = "", codigo = "") }
            } catch (ex: Exception) {
                _estado.update { it.copy(cargando = false, mensaje = ex.comoAppException().message) }
            }
        }
    }
}
