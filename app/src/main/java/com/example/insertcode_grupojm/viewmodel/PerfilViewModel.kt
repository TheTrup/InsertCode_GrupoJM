package com.example.insertcode_grupojm.viewmodel

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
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
import java.io.File

data class PerfilUiState(
    val nombre: String = "",
    val telefono: String = "",
    val errorNombre: String? = null,
    val errorTelefono: String? = null,
    val guardando: Boolean = false,
    val mensaje: String? = null,
    val imagenUri: Uri? = null
)

class PerfilViewModel(private val auth: AuthRepository) : ViewModel() {

    private val _estado = MutableStateFlow(PerfilUiState())
    val estado: StateFlow<PerfilUiState> = _estado.asStateFlow()

    var fotoTemporalUri: Uri? = null
        private set

    fun cargarDesde(usuario: Usuario) =
        _estado.update { it.copy(nombre = usuario.nombre, telefono = usuario.telefono) }

    fun onNombreChange(v: String) = _estado.update { it.copy(nombre = v, errorNombre = null, mensaje = null) }
    fun onTelefonoChange(v: String) = _estado.update { it.copy(telefono = v, errorTelefono = null, mensaje = null) }
    fun consumirMensaje() = _estado.update { it.copy(mensaje = null) }
    fun mostrarMensaje(texto: String) = _estado.update { it.copy(mensaje = texto) }

    fun guardar(onExito: (Usuario) -> Unit) {
        val e = _estado.value
        val errorNombre = Validadores.nombre(e.nombre)
        val errorTelefono = Validadores.telefono(e.telefono)
        if (errorNombre != null || errorTelefono != null) {
            _estado.update { it.copy(errorNombre = errorNombre, errorTelefono = errorTelefono) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(guardando = true) }
            try {
                val actualizado = auth.actualizarPerfil(e.nombre, e.telefono)
                _estado.update { it.copy(guardando = false, mensaje = "Perfil actualizado") }
                onExito(actualizado)
            } catch (ex: Exception) {
                _estado.update { it.copy(guardando = false, mensaje = ex.comoAppException().message) }
            }
        }
    }

    // ---- Recurso nativo: cámara / galería ----
    fun onImagenSeleccionada(uri: Uri?) {
        uri?.let { nueva -> _estado.update { it.copy(imagenUri = nueva) } }
    }

    fun onFotoCapturada(exitosa: Boolean) {
        val uri = fotoTemporalUri
        if (exitosa && uri != null) _estado.update { it.copy(imagenUri = uri) }
    }

    fun crearUriParaCamara(context: Context): Uri {
        val archivo = File(context.cacheDir, "foto_perfil_${System.currentTimeMillis()}.jpg")
        val authority = "${context.applicationContext.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, archivo)
        fotoTemporalUri = uri
        return uri
    }
}
