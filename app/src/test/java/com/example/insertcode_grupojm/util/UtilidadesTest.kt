package com.example.insertcode_grupojm.util

import com.example.insertcode_grupojm.Datos
import com.example.insertcode_grupojm.model.Coordenada
import com.example.insertcode_grupojm.model.EstadoPedido
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UtilidadesTest {
    @Test fun distanciaALoMismoEsCero() {
        val c = Coordenada(-33.45, -70.66)
        assertEquals(0.0, Geo.distanciaKm(c, c), 0.0001)
    }

    @Test fun distanciaSantiagoValparaisoEsAproximada() {
        val santiago = Coordenada(-33.4489, -70.6693)
        val valparaiso = Coordenada(-33.0472, -71.6127)
        assertEquals(100.0, Geo.distanciaKm(santiago, valparaiso), 10.0)
    }

    @Test fun distanciaEsSimetrica() {
        val a = Coordenada(-33.4, -70.6)
        val b = Coordenada(-33.5, -70.7)
        assertEquals(Geo.distanciaKm(a, b), Geo.distanciaKm(b, a), 0.0001)
    }

    @Test fun pesosFormateaConPuntos() = assertEquals("$125.000", Formato.pesos(125000.0))
    @Test fun pesosCero() = assertEquals("$0", Formato.pesos(0.0))
    @Test fun kmUnDecimal() = assertEquals("2.5 km", Formato.km(2.5))

    @Test fun climaDespejado() = assertEquals("Despejado", DescripcionClima.de(0))
    @Test fun climaLluvia() = assertEquals("Lluvia", DescripcionClima.de(63))
    @Test fun climaTormenta() = assertEquals("Tormenta", DescripcionClima.de(95))
    @Test fun climaDesconocido() = assertEquals("Sin datos", DescripcionClima.de(1234))

    @Test fun indicadoresSinPedidos() {
        val r = CalculadoraIndicadores.desde(emptyList())
        assertEquals(0, r.totalPedidos)
        assertEquals(0.0, r.ventasTotales, 0.0)
    }

    @Test fun indicadoresIgnoranCanceladosEnVentas() {
        val lista = listOf(
            Datos.pedido("PED-1", EstadoPedido.PENDIENTE),
            Datos.pedido("PED-2", EstadoPedido.DESPACHADO),
            Datos.pedido("PED-3", EstadoPedido.CANCELADO)
        )
        val r = CalculadoraIndicadores.desde(lista)
        assertEquals(3, r.totalPedidos)
        assertEquals(250000.0, r.ventasTotales, 0.0)
        assertEquals(1, r.entregasPendientes)
        assertEquals(1, r.porEstado[EstadoPedido.CANCELADO])
        assertTrue(r.porEstado.keys.containsAll(EstadoPedido.entries))
    }
}
