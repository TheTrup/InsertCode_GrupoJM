package com.example.insertcode_grupojm.viewmodel

import com.example.insertcode_grupojm.Datos
import com.example.insertcode_grupojm.MainDispatcherRule
import com.example.insertcode_grupojm.data.remote.ServidorConfig
import com.example.insertcode_grupojm.model.NoAutorizadoException
import com.example.insertcode_grupojm.model.SinConexionException
import com.example.insertcode_grupojm.model.Usuario
import com.example.insertcode_grupojm.repository.AjustesRepository
import com.example.insertcode_grupojm.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private lateinit var auth: AuthRepository
    private lateinit var ajustes: AjustesRepository
    private var limpiezas = 0
    private lateinit var vm: LoginViewModel

    @Before fun preparar() {
        auth = mockk(relaxed = true)
        ajustes = mockk()
        every { ajustes.host } returns flowOf("192.168.1.20")
        coEvery { ajustes.guardarHost(any()) } just Runs
        limpiezas = 0
        vm = LoginViewModel(auth, ajustes) { limpiezas++ }
    }

    @Test fun alIniciarCargaElHostGuardado() {
        assertEquals("192.168.1.20", vm.estado.value.host)
        assertEquals("192.168.1.20", ServidorConfig.host)
    }

    @Test fun loginConCamposInvalidosMuestraErroresYNoLlamaAlServidor() {
        vm.iniciarSesion { }
        assertEquals("Ingresa tu correo", vm.estado.value.errorCorreo)
        assertEquals("Ingresa tu contraseña", vm.estado.value.errorClave)
        coVerify(exactly = 0) { auth.login(any(), any()) }
    }

    @Test fun loginCorrectoGuardaElUsuarioYBorraLaClave() {
        coEvery { auth.login("vendedor@insertcode.cl", "123456") } returns Datos.usuario
        var recibido: Usuario? = null
        vm.onCorreoChange("vendedor@insertcode.cl")
        vm.onClaveChange("123456")
        vm.iniciarSesion { recibido = it }
        assertEquals(Datos.usuario, recibido)
        assertEquals(Datos.usuario, vm.estado.value.usuario)
        assertEquals("", vm.estado.value.clave)
        assertFalse(vm.estado.value.cargando)
    }

    @Test fun loginFallidoMuestraElMensaje() {
        coEvery { auth.login(any(), any()) } throws NoAutorizadoException("Correo o contraseña incorrectos")
        vm.onCorreoChange("a@b.cl")
        vm.onClaveChange("123456")
        vm.iniciarSesion { }
        assertEquals("Correo o contraseña incorrectos", vm.estado.value.mensaje)
        assertNull(vm.estado.value.usuario)
    }

    @Test fun loginSinConexionMuestraMensajeAmigable() {
        coEvery { auth.login(any(), any()) } throws SinConexionException()
        vm.onCorreoChange("a@b.cl")
        vm.onClaveChange("123456")
        vm.iniciarSesion { }
        assertTrue(vm.estado.value.mensaje!!.startsWith("Sin conexión"))
    }

    @Test fun cambiarCamposLimpiaSusErrores() {
        vm.iniciarSesion { }
        vm.onCorreoChange("a")
        vm.onClaveChange("b")
        assertNull(vm.estado.value.errorCorreo)
        assertNull(vm.estado.value.errorClave)
    }

    @Test fun googleAbreSesion() {
        coEvery { auth.loginGoogle("mely@gmail.com", "mely") } returns Datos.usuario
        var ok = false
        vm.iniciarConGoogle("mely@gmail.com", "mely") { ok = true }
        assertTrue(ok)
        assertEquals(Datos.usuario, vm.estado.value.usuario)
    }

    @Test fun googleConErrorMuestraMensaje() {
        coEvery { auth.loginGoogle(any(), any()) } throws NoAutorizadoException("Cuenta con contraseña")
        vm.iniciarConGoogle("a@b.cl", "a") { }
        assertEquals("Cuenta con contraseña", vm.estado.value.mensaje)
    }

    // Corrección pedida por el docente: al cerrar sesión se borra el correo
    @Test fun cerrarSesionBorraCorreoClaveYUsuario() {
        coEvery { auth.login(any(), any()) } returns Datos.usuario
        vm.onCorreoChange("vendedor@insertcode.cl")
        vm.onClaveChange("123456")
        vm.iniciarSesion { }
        vm.cerrarSesion()
        val e = vm.estado.value
        assertEquals("", e.correo)
        assertEquals("", e.clave)
        assertNull(e.usuario)
        assertEquals("192.168.1.20", e.host)
        verify { auth.cerrarSesion() }
        assertEquals(1, limpiezas)
    }

    @Test fun guardarHostValidoLoAplica() {
        vm.guardarHost(" 10.0.0.5 ")
        assertEquals("10.0.0.5", vm.estado.value.host)
        assertEquals("10.0.0.5", ServidorConfig.host)
        coVerify { ajustes.guardarHost("10.0.0.5") }
    }

    @Test fun guardarHostInvalidoMuestraError() {
        vm.guardarHost("10.0.0.5:8081")
        assertNotNull(vm.estado.value.mensaje)
        coVerify(exactly = 0) { ajustes.guardarHost("10.0.0.5:8081") }
    }

    @Test fun mensajesSePuedenMostrarYConsumir() {
        vm.mostrarMensaje("hola")
        assertEquals("hola", vm.estado.value.mensaje)
        vm.consumirMensaje()
        assertNull(vm.estado.value.mensaje)
    }

    @Test fun actualizarUsuarioReemplazaLaSesion() {
        vm.actualizarUsuario(Datos.usuario.copy(nombre = "Nuevo"))
        assertEquals("Nuevo", vm.estado.value.usuario?.nombre)
    }
}
