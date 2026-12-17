package com.example.insertcode_grupojm

import com.example.insertcode_grupojm.data.aDominio
import com.example.insertcode_grupojm.data.aEntidad
import com.example.insertcode_grupojm.data.remote.ClienteDto
import com.example.insertcode_grupojm.data.remote.ClimaActualDto
import com.example.insertcode_grupojm.data.remote.IndicadoresDto
import com.example.insertcode_grupojm.model.EstadoEntrega
import com.example.insertcode_grupojm.model.EstadoPedido
import com.example.insertcode_grupojm.model.Rol
import org.junit.Assert.assertEquals
import org.junit.Test

// Pruebas de los mapeadores DTO <-> dominio <-> entidad de Room.
class MapeadoresTest {
    @Test fun pedidoDtoAPedido() {
        val p = Datos.pedidoDto(estado = "DESPACHADO").aDominio()
        assertEquals(EstadoPedido.DESPACHADO, p.estado)
        assertEquals("vendedor@insertcode.cl", p.creadoPor)
    }

    @Test fun pedidoIdaYVueltaPorRoom() {
        val original = Datos.pedido()
        assertEquals(original, original.aEntidad().aDominio())
    }

    @Test fun usuarioDtoAUsuario() {
        assertEquals(Rol.VENDEDOR, Datos.usuarioDto.aDominio().rol)
    }

    @Test fun entregaDtoAEntrega() {
        assertEquals(EstadoEntrega.PENDIENTE, Datos.entregaDto.aDominio().estado)
    }

    @Test fun clienteDtoACliente() {
        assertEquals("Av. Matta 560", ClienteDto(1, "X", "Av. Matta 560", 0.0, 0.0).aDominio().direccion)
    }

    @Test fun indicadoresIncluyenTodosLosEstados() {
        val i = IndicadoresDto(1, 10.0, mapOf("PENDIENTE" to 1), 0).aDominio()
        assertEquals(EstadoPedido.entries.size, i.porEstado.size)
        assertEquals(0, i.porEstado[EstadoPedido.ENTREGADO])
    }

    @Test fun climaActualAClima() {
        val c = ClimaActualDto(18.0, 12.0, 3).aDominio()
        assertEquals("Nublado", c.descripcion)
    }
}
