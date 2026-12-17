package com.example.insertcode_grupojm.repository

import com.example.insertcode_grupojm.Datos
import com.example.insertcode_grupojm.data.aEntidad
import com.example.insertcode_grupojm.data.local.dao.PedidoDao
import com.example.insertcode_grupojm.data.remote.IndicadoresDto
import com.example.insertcode_grupojm.data.remote.PedidosApi
import com.example.insertcode_grupojm.model.EstadoEntrega
import com.example.insertcode_grupojm.model.EstadoPedido
import com.example.insertcode_grupojm.model.PrioridadPedido
import com.example.insertcode_grupojm.model.ServidorException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import java.io.IOException

class PedidosRepositoryTest {
    private lateinit var api: PedidosApi
    private lateinit var dao: PedidoDao
    private lateinit var repo: PedidosRepository

    @Before fun preparar() {
        api = mockk()
        dao = mockk()
        repo = PedidosRepository(api, dao)
    }

    @Test fun conConexionDevuelveRemotosYLosGuardaEnRoom() = runBlocking {
        coEvery { api.pedidos() } returns listOf(Datos.pedidoDto())
        coEvery { dao.reemplazar(any()) } just Runs
        val r = repo.pedidos()
        assertFalse(r.sinConexion)
        assertEquals("PED-101", r.pedidos.first().id)
        coVerify { dao.reemplazar(match { it.size == 1 && it[0].id == "PED-101" }) }
    }

    @Test fun sinConexionUsaLaCopiaLocal() = runBlocking {
        coEvery { api.pedidos() } throws IOException("sin red")
        coEvery { dao.todos() } returns listOf(Datos.pedido("PED-9").aEntidad())
        val r = repo.pedidos()
        assertTrue(r.sinConexion)
        assertEquals("PED-9", r.pedidos.first().id)
    }

    @Test fun unErrorDelServidorNoCaeEnLaCopiaLocal() = runBlocking {
        coEvery { api.pedidos() } throws Datos.errorHttp(500, "falla")
        try {
            repo.pedidos()
            fail("debía fallar")
        } catch (e: ServidorException) {
            assertEquals("falla", e.message)
        }
    }

    @Test fun crearEnviaLosDatosDelPedido() = runBlocking {
        coEvery { api.crearPedido(any()) } returns Datos.pedidoDto("PED-104")
        val p = repo.crear("Minimarket", "Bebidas", 3, 1000.0, PrioridadPedido.ALTA)
        assertEquals("PED-104", p.id)
        coVerify { api.crearPedido(match { it.cantidad == 3 && it.prioridad == "ALTA" && it.precioUnitario == 1000.0 }) }
    }

    @Test fun editarYCambiarEstado() = runBlocking {
        coEvery { api.editarPedido("PED-101", any()) } returns Datos.pedidoDto()
        coEvery { api.cambiarEstado("PED-101", any()) } returns Datos.pedidoDto(estado = "EN_PROCESO")
        repo.editar("PED-101", 4, 2000.0, PrioridadPedido.BAJA)
        val p = repo.cambiarEstado("PED-101", EstadoPedido.EN_PROCESO)
        assertEquals(EstadoPedido.EN_PROCESO, p.estado)
        coVerify { api.editarPedido("PED-101", match { it.cantidad == 4 && it.prioridad == "BAJA" }) }
        coVerify { api.cambiarEstado("PED-101", match { it.estado == "EN_PROCESO" }) }
    }

    @Test fun eliminarLlamaALaApi() = runBlocking {
        coEvery { api.eliminarPedido("PED-101") } returns Unit
        repo.eliminar("PED-101")
        coVerify { api.eliminarPedido("PED-101") }
    }

    @Test fun entregasYCambioDeEstado() = runBlocking {
        coEvery { api.entregas() } returns listOf(Datos.entregaDto)
        coEvery { api.cambiarEstadoEntrega(1, any()) } returns Datos.entregaDto.copy(estado = "ENTREGADA")
        assertEquals(1, repo.entregas().size)
        assertEquals(EstadoEntrega.ENTREGADA, repo.cambiarEstadoEntrega(1, EstadoEntrega.ENTREGADA).estado)
    }

    @Test fun indicadoresRemotos() = runBlocking {
        coEvery { api.indicadores() } returns IndicadoresDto(3, 300000.0, mapOf("PENDIENTE" to 2, "ENTREGADO" to 1), 0)
        val i = repo.indicadores()
        assertEquals(3, i.totalPedidos)
        assertEquals(2, i.porEstado[EstadoPedido.PENDIENTE])
        assertEquals(0, i.porEstado[EstadoPedido.CANCELADO])
    }

    @Test fun indicadoresSinConexionSeCalculanDeRoom() = runBlocking {
        coEvery { api.indicadores() } throws IOException("sin red")
        coEvery { dao.todos() } returns listOf(Datos.pedido("A").aEntidad(), Datos.pedido("B", EstadoPedido.DESPACHADO).aEntidad())
        val i = repo.indicadores()
        assertEquals(2, i.totalPedidos)
        assertEquals(1, i.entregasPendientes)
    }

    @Test fun limpiarCopiaLocalBorraRoom() = runBlocking {
        coEvery { dao.borrarTodos() } just Runs
        repo.limpiarCopiaLocal()
        coVerify { dao.borrarTodos() }
    }
}
