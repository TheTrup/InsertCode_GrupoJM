package com.example.insertcode_grupojm.repository

import com.example.insertcode_grupojm.Datos
import com.example.insertcode_grupojm.data.remote.AuthApi
import com.example.insertcode_grupojm.data.remote.MensajeDto
import com.example.insertcode_grupojm.data.remote.RecuperarResponse
import com.example.insertcode_grupojm.data.remote.SesionToken
import com.example.insertcode_grupojm.model.NoAutorizadoException
import com.example.insertcode_grupojm.model.Rol
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class AuthRepositoryTest {
    private lateinit var api: AuthApi
    private lateinit var repo: AuthRepository

    @Before fun preparar() {
        api = mockk()
        repo = AuthRepository(api)
        SesionToken.limpiar()
    }

    @After fun limpiar() = SesionToken.limpiar()

    @Test fun loginGuardaElTokenYDevuelveElUsuario() = runBlocking {
        coEvery { api.login(any()) } returns Datos.sesionDto
        val u = repo.login("  Vendedor@InsertCode.cl ", "123456")
        assertEquals("vendedor@insertcode.cl", u.email)
        assertEquals(Rol.VENDEDOR, u.rol)
        assertEquals("token-abc", SesionToken.valor)
    }

    @Test fun loginNormalizaElCorreoAntesDeEnviar() = runBlocking {
        coEvery { api.login(any()) } returns Datos.sesionDto
        repo.login(" ADMIN@insertcode.cl ", "123456")
        coVerify { api.login(match { it.correo == "admin@insertcode.cl" && it.clave == "123456" }) }
    }

    @Test fun loginConClaveMalaLanzaNoAutorizado() = runBlocking {
        coEvery { api.login(any()) } throws Datos.errorHttp(401, "Correo o contraseña incorrectos")
        try {
            repo.login("a@b.cl", "mala")
            fail("debía fallar")
        } catch (e: NoAutorizadoException) {
            assertEquals("Correo o contraseña incorrectos", e.message)
        }
        assertNull(SesionToken.valor)
    }

    @Test fun registrarEnviaCorreoYLasDosClaves() = runBlocking {
        coEvery { api.registro(any()) } returns Datos.sesionDto
        repo.registrar("nuevo@mail.cl", "123456", "123456")
        coVerify { api.registro(match { it.correo == "nuevo@mail.cl" && it.clave == it.confirmarClave }) }
        assertEquals("token-abc", SesionToken.valor)
    }

    @Test fun loginGoogleAbreSesion() = runBlocking {
        coEvery { api.google(any()) } returns Datos.sesionDto
        repo.loginGoogle("Mely@gmail.com", "Mely")
        coVerify { api.google(match { it.correo == "mely@gmail.com" }) }
        assertEquals("token-abc", SesionToken.valor)
    }

    @Test fun solicitarCodigoDevuelveElCodigo() = runBlocking {
        coEvery { api.recuperar(any()) } returns RecuperarResponse("ok", "123456")
        assertEquals("123456", repo.solicitarCodigo("a@b.cl"))
    }

    @Test fun restablecerLlamaALaApi() = runBlocking {
        coEvery { api.restablecer(any()) } returns MensajeDto("ok")
        repo.restablecer("a@b.cl", " 123456 ", "nueva1", "nueva1")
        coVerify { api.restablecer(match { it.codigo == "123456" && it.nuevaClave == "nueva1" }) }
    }

    @Test fun actualizarPerfilDevuelveElUsuarioNuevo() = runBlocking {
        coEvery { api.actualizarPerfil(any()) } returns Datos.usuarioDto.copy(nombre = "Mely", telefono = "+56911112222")
        val u = repo.actualizarPerfil(" Mely ", "+56911112222")
        assertEquals("Mely", u.nombre)
        coVerify { api.actualizarPerfil(match { it.nombre == "Mely" }) }
    }

    @Test fun usuariosYCambiosDeRol() = runBlocking {
        coEvery { api.usuarios() } returns listOf(Datos.usuarioDto)
        coEvery { api.cambiarRol(1, any()) } returns Datos.usuarioDto.copy(rol = "SUPERVISOR")
        coEvery { api.eliminarUsuario(1) } returns Unit
        assertEquals(1, repo.usuarios().size)
        assertEquals(Rol.SUPERVISOR, repo.cambiarRol(1, Rol.SUPERVISOR).rol)
        repo.eliminarUsuario(1)
        coVerify { api.eliminarUsuario(1) }
    }

    @Test fun cerrarSesionBorraElToken() {
        SesionToken.valor = "abc"
        repo.cerrarSesion()
        assertNull(SesionToken.valor)
    }

    @Test fun rolDesconocidoCaeEnVendedor() = runBlocking {
        coEvery { api.login(any()) } returns Datos.sesionDto.copy(usuario = Datos.usuarioDto.copy(rol = "OTRO", nombre = null, telefono = null, proveedor = null))
        val u = repo.login("a@b.cl", "123456")
        assertEquals(Rol.VENDEDOR, u.rol)
        assertEquals("", u.nombre)
        assertEquals("local", u.proveedor)
    }
}
