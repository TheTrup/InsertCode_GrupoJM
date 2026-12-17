package com.example.insertcode_grupojm.repository

import com.example.insertcode_grupojm.data.aDominio
import com.example.insertcode_grupojm.data.remote.AuthApi
import com.example.insertcode_grupojm.data.remote.GoogleRequest
import com.example.insertcode_grupojm.data.remote.LoginRequest
import com.example.insertcode_grupojm.data.remote.PerfilRequest
import com.example.insertcode_grupojm.data.remote.RecuperarRequest
import com.example.insertcode_grupojm.data.remote.RegistroRequest
import com.example.insertcode_grupojm.data.remote.RestablecerRequest
import com.example.insertcode_grupojm.data.remote.RolRequest
import com.example.insertcode_grupojm.data.remote.SesionDto
import com.example.insertcode_grupojm.data.remote.SesionToken
import com.example.insertcode_grupojm.model.Rol
import com.example.insertcode_grupojm.model.Usuario
import com.example.insertcode_grupojm.model.llamarApi

// Habla con el microservicio de autenticación. El token queda solo en memoria.
class AuthRepository(private val api: AuthApi) {

    private fun abrirSesion(sesion: SesionDto): Usuario {
        SesionToken.valor = sesion.token
        return sesion.usuario.aDominio()
    }

    suspend fun login(correo: String, clave: String): Usuario =
        abrirSesion(llamarApi { api.login(LoginRequest(correo.trim().lowercase(), clave)) })

    suspend fun registrar(correo: String, clave: String, confirmarClave: String): Usuario =
        abrirSesion(llamarApi { api.registro(RegistroRequest(correo.trim().lowercase(), clave, confirmarClave)) })

    suspend fun loginGoogle(correo: String, nombre: String): Usuario =
        abrirSesion(llamarApi { api.google(GoogleRequest(correo.trim().lowercase(), nombre)) })

    // Devuelve el código de recuperación (en un sistema real llegaría por correo).
    suspend fun solicitarCodigo(correo: String): String =
        llamarApi { api.recuperar(RecuperarRequest(correo.trim().lowercase())) }.codigo

    suspend fun restablecer(correo: String, codigo: String, nueva: String, confirmar: String) {
        llamarApi { api.restablecer(RestablecerRequest(correo.trim().lowercase(), codigo.trim(), nueva, confirmar)) }
    }

    suspend fun actualizarPerfil(nombre: String, telefono: String): Usuario =
        llamarApi { api.actualizarPerfil(PerfilRequest(nombre.trim(), telefono.trim())) }.aDominio()

    suspend fun usuarios(): List<Usuario> = llamarApi { api.usuarios() }.map { it.aDominio() }

    suspend fun cambiarRol(id: Long, rol: Rol): Usuario =
        llamarApi { api.cambiarRol(id, RolRequest(rol.name)) }.aDominio()

    suspend fun eliminarUsuario(id: Long) {
        llamarApi { api.eliminarUsuario(id) }
    }

    fun cerrarSesion() = SesionToken.limpiar()
}
