package com.example.insertcode_grupojm.model

import com.example.insertcode_grupojm.Datos
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class AppExceptionTest {
    @Test fun errorDeRedSeConvierteEnSinConexion() {
        assertTrue(IOException("boom").comoAppException() is SinConexionException)
    }

    @Test fun http401SeConvierteEnNoAutorizado() {
        val e = Datos.errorHttp(401, "Sesión no válida").comoAppException()
        assertTrue(e is NoAutorizadoException)
        assertEquals("Sesión no válida", e.message)
    }

    @Test fun http403SeConvierteEnNoAutorizado() {
        assertTrue(Datos.errorHttp(403, "Sin permiso").comoAppException() is NoAutorizadoException)
    }

    @Test fun http400SeConvierteEnValidacion() {
        val e = Datos.errorHttp(400, "Correo no válido").comoAppException()
        assertTrue(e is ValidacionException)
        assertEquals("Correo no válido", e.message)
    }

    @Test fun http409SeConvierteEnValidacion() {
        assertTrue(Datos.errorHttp(409, "Ya existe").comoAppException() is ValidacionException)
    }

    @Test fun http500SeConvierteEnServidor() {
        assertTrue(Datos.errorHttp(500, "Falla").comoAppException() is ServidorException)
    }

    @Test fun otroErrorSeConvierteEnServidorConSuMensaje() {
        val e = IllegalStateException("raro").comoAppException()
        assertTrue(e is ServidorException)
        assertEquals("raro", e.message)
    }

    @Test fun unaAppExceptionNoSeEnvuelve() {
        val original = ValidacionException("x")
        assertSame(original, original.comoAppException())
    }

    @Test fun llamarApiDevuelveElResultado() = runBlocking {
        assertEquals(7, llamarApi { 7 })
    }

    @Test fun llamarApiTraduceErrores() = runBlocking {
        try {
            llamarApi<Int> { throw IOException("sin red") }
            fail("debía fallar")
        } catch (e: AppException) {
            assertTrue(e is SinConexionException)
        }
    }

    @Test fun llamarApiNoTocaLaCancelacion() = runBlocking {
        try {
            llamarApi<Int> { throw CancellationException("cancelado") }
            fail("debía fallar")
        } catch (e: CancellationException) {
            assertEquals("cancelado", e.message)
        }
    }
}
