package com.example.insertcode_grupojm.repository

import com.example.insertcode_grupojm.data.local.PreferencesManager
import com.example.insertcode_grupojm.data.remote.CatalogoApi
import com.example.insertcode_grupojm.data.remote.ClienteDto
import com.example.insertcode_grupojm.data.remote.ClimaActualDto
import com.example.insertcode_grupojm.data.remote.ClimaApi
import com.example.insertcode_grupojm.data.remote.ClimaDto
import com.example.insertcode_grupojm.data.remote.ProductoDto
import com.example.insertcode_grupojm.model.ServidorException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class CatalogoYClimaRepositoryTest {
    private val productoDto = ProductoDto(1, "Bebidas", "BEB-001", 12500.0, 100)

    @Test fun catalogoCrudCompleto() = runBlocking {
        val api = mockk<CatalogoApi>()
        val repo = CatalogoRepository(api)
        coEvery { api.productos() } returns listOf(productoDto)
        coEvery { api.crearProducto(any()) } returns productoDto
        coEvery { api.actualizarProducto(1, any()) } returns productoDto.copy(nombre = "Nuevo")
        coEvery { api.eliminarProducto(1) } returns Unit
        coEvery { api.clientes() } returns listOf(ClienteDto(1, "Minimarket", "Av. Matta", -33.4, -70.6))

        assertEquals("BEB-001", repo.productos().first().sku)
        repo.crear(" Bebidas ", "BEB-001", 12500.0, 100)
        assertEquals("Nuevo", repo.actualizar(1, "Nuevo", "BEB-001", 1.0, 1).nombre)
        repo.eliminar(1)
        assertEquals("Minimarket", repo.clientes().first().nombre)
        coVerify { api.crearProducto(match { it.nombre == "Bebidas" }) }
        coVerify { api.eliminarProducto(1) }
    }

    @Test fun climaSeConvierteADominio() = runBlocking {
        val api = mockk<ClimaApi>()
        coEvery { api.clima(any(), any(), any()) } returns ClimaDto(ClimaActualDto(21.5, 8.0, 0))
        val c = ClimaRepository(api).clima(-33.4, -70.6)
        assertEquals(21.5, c.temperatura, 0.0)
        assertEquals("Despejado", c.descripcion)
    }

    @Test fun climaSinDatosLanzaServidorException() = runBlocking {
        val api = mockk<ClimaApi>()
        coEvery { api.clima(any(), any(), any()) } returns ClimaDto(null)
        try {
            ClimaRepository(api).clima(0.0, 0.0)
            fail("debía fallar")
        } catch (e: ServidorException) {
            assertEquals("El servicio del clima no devolvió datos", e.message)
        }
    }

    @Test fun ajustesLeenYGuardanSoloElHost() = runBlocking {
        val prefs = mockk<PreferencesManager>()
        every { prefs.hostServidorFlow } returns flowOf("192.168.1.20")
        coEvery { prefs.guardarHostServidor(any()) } just Runs
        val ajustes = AjustesRepository(prefs)
        assertEquals("192.168.1.20", ajustes.host.first())
        ajustes.guardarHost("10.0.0.5")
        coVerify { prefs.guardarHostServidor("10.0.0.5") }
    }
}
