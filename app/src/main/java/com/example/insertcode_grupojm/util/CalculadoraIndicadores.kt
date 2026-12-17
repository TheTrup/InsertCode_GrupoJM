package com.example.insertcode_grupojm.util

import com.example.insertcode_grupojm.model.EstadoPedido
import com.example.insertcode_grupojm.model.Indicadores
import com.example.insertcode_grupojm.model.Pedido

// Calcula los indicadores desde la copia local cuando el servidor no responde.
object CalculadoraIndicadores {
    fun desde(pedidos: List<Pedido>): Indicadores = Indicadores(
        totalPedidos = pedidos.size,
        ventasTotales = pedidos.filter { it.estado != EstadoPedido.CANCELADO }.sumOf { it.total },
        porEstado = EstadoPedido.entries.associateWith { e -> pedidos.count { it.estado == e } },
        entregasPendientes = pedidos.count { it.estado == EstadoPedido.DESPACHADO }
    )
}
