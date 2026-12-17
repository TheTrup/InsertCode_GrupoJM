package com.example.insertcode_grupojm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.insertcode_grupojm.model.Rol
import com.example.insertcode_grupojm.model.Usuario
import com.example.insertcode_grupojm.model.comoAppException
import com.example.insertcode_grupojm.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UsuariosUiState(
    val usuarios: List<Usuario> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null
)

// Gestión de usuarios (solo ADMIN). El servidor además verifica el rol del token.
class UsuariosViewModel(private val auth: AuthRepository) : ViewModel() {

    private val _estado = MutableStateFlow(UsuariosUiState())
    val estado: StateFlow<UsuariosUiState> = _estado.asStateFlow()

    fun consumirMensaje() = _estado.update { it.copy(mensaje = null) }

    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            try {
                _estado.update { it.copy(usuarios = auth.usuarios(), cargando = false) }
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, mensaje = e.comoAppException().message) }
            }
        }
    }

    fun cambiarRol(usuario: Usuario, rol: Rol) {
        if (usuario.rol == rol) return
        viewModelScope.launch {
            try {
                auth.cambiarRol(usuario.id, rol)
                _estado.update { it.copy(mensaje = "${usuario.email} ahora es ${rol.etiqueta}") }
                cargar()
            } catch (e: Exception) {
                _estado.update { it.copy(mensaje = e.comoAppException().message) }
            }
        }
    }

    fun eliminar(usuario: Usuario) {
        viewModelScope.launch {
            try {
                auth.eliminarUsuario(usuario.id)
                _estado.update { it.copy(mensaje = "Usuario eliminado") }
                cargar()
            } catch (e: Exception) {
                _estado.update { it.copy(mensaje = e.comoAppException().message) }
            }
        }
    }
}
