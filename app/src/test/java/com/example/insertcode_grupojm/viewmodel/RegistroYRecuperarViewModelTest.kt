package com.example.insertcode_grupojm.viewmodel

import com.example.insertcode_grupojm.Datos
import com.example.insertcode_grupojm.MainDispatcherRule
import com.example.insertcode_grupojm.model.ValidacionException
import com.example.insertcode_grupojm.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class RegisterViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()
    private lateinit var auth: AuthRepository
    private lateinit var vm: RegisterViewModel

    @Before fun preparar() {
        auth = mockk()
        vm = RegisterViewModel(auth)
    }

    @Test fun camposVaciosMuestranTresErrores() {
        vm.registrar { }
        val e = vm.estado.value
        assertNotNull(e.errorCorreo)
        assertNotNull(e.errorClave)
        assertNotNull(e.errorConfirmar)
        coVerify(exactly = 0) { auth.registrar(any(), any(), any()) }
    }

    @Test fun contrasenasDistintasNoRegistran() {
        vm.onCorreoChange("nuevo@mail.cl")
        vm.onClaveChange("123456")
        vm.onConfirmarChange("654321")
        vm.registrar { }
        assertEquals("Las contraseñas no coinciden", vm.estado.value.errorConfirmar)
        coVerify(exactly = 0) { auth.registrar(any(), any(), any()) }
    }

    @Test fun registroCorrectoEntregaElUsuarioYLimpiaElFormulario() {
        coEvery { auth.registrar("nuevo@mail.cl", "123456", "123456") } returns Datos.usuario
        var recibido = false
        vm.onCorreoChange("nuevo@mail.cl")
        vm.onClaveChange("123456")
        vm.onConfirmarChange("123456")
        vm.registrar { recibido = true }
        assertTrue(recibido)
        assertEquals("", vm.estado.value.correo)
        assertEquals("", vm.estado.value.clave)
        assertEquals("", vm.estado.value.confirmarClave)
    }

    @Test fun correoRepetidoMuestraElMensajeDelServidor() {
        coEvery { auth.registrar(any(), any(), any()) } throws ValidacionException("Ese correo ya está registrado")
        vm.onCorreoChange("nuevo@mail.cl")
        vm.onClaveChange("123456")
        vm.onConfirmarChange("123456")
        vm.registrar { }
        assertEquals("Ese correo ya está registrado", vm.estado.value.mensaje)
        assertFalse(vm.estado.value.cargando)
    }

    @Test fun escribirLimpiaLosErrores() {
        vm.registrar { }
        vm.onCorreoChange("a")
        vm.onClaveChange("b")
        vm.onConfirmarChange("c")
        assertNull(vm.estado.value.errorCorreo)
        assertNull(vm.estado.value.errorClave)
        assertNull(vm.estado.value.errorConfirmar)
    }
}

class RecuperarClaveViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()
    private lateinit var auth: AuthRepository
    private lateinit var vm: RecuperarClaveViewModel

    @Before fun preparar() {
        auth = mockk()
        vm = RecuperarClaveViewModel(auth)
    }

    @Test fun empiezaEnElPasoDelCorreo() = assertEquals(PasoRecuperacion.CORREO, vm.estado.value.paso)

    @Test fun correoInvalidoNoPideCodigo() {
        vm.onCorreoChange("malo")
        vm.solicitarCodigo()
        assertEquals("Correo no válido", vm.estado.value.errorCorreo)
        coVerify(exactly = 0) { auth.solicitarCodigo(any()) }
    }

    @Test fun solicitarCodigoAvanzaAlSegundoPaso() {
        coEvery { auth.solicitarCodigo("a@b.cl") } returns "123456"
        vm.onCorreoChange("a@b.cl")
        vm.solicitarCodigo()
        assertEquals(PasoRecuperacion.CODIGO, vm.estado.value.paso)
        assertEquals("123456", vm.estado.value.codigoDemo)
    }

    @Test fun correoInexistenteMuestraMensaje() {
        coEvery { auth.solicitarCodigo(any()) } throws ValidacionException("No existe una cuenta con ese correo")
        vm.onCorreoChange("a@b.cl")
        vm.solicitarCodigo()
        assertEquals(PasoRecuperacion.CORREO, vm.estado.value.paso)
        assertEquals("No existe una cuenta con ese correo", vm.estado.value.mensaje)
    }

    @Test fun elCodigoSoloAceptaSeisDigitos() {
        vm.onCodigoChange("12a34b56789")
        assertEquals("123456", vm.estado.value.codigo)
    }

    @Test fun restablecerConDatosInvalidosMuestraErrores() {
        vm.restablecer()
        val e = vm.estado.value
        assertNotNull(e.errorCodigo)
        assertNotNull(e.errorNueva)
        assertNotNull(e.errorConfirmar)
    }

    @Test fun restablecerCorrectoTerminaElFlujo() {
        coEvery { auth.restablecer("a@b.cl", "123456", "nueva1", "nueva1") } just Runs
        vm.onCorreoChange("a@b.cl")
        vm.onCodigoChange("123456")
        vm.onNuevaChange("nueva1")
        vm.onConfirmarChange("nueva1")
        vm.restablecer()
        assertEquals(PasoRecuperacion.LISTO, vm.estado.value.paso)
        assertEquals("", vm.estado.value.nueva)
    }

    @Test fun restablecerConCodigoMaloMuestraMensaje() {
        coEvery { auth.restablecer(any(), any(), any(), any()) } throws ValidacionException("Código inválido o vencido")
        vm.onCorreoChange("a@b.cl")
        vm.onCodigoChange("000000")
        vm.onNuevaChange("nueva1")
        vm.onConfirmarChange("nueva1")
        vm.restablecer()
        assertEquals("Código inválido o vencido", vm.estado.value.mensaje)
        assertFalse(vm.estado.value.paso == PasoRecuperacion.LISTO)
    }
}
