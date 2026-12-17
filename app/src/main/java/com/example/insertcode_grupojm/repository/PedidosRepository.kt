package com.example.insertcode_grupojm.repository

import com.example.insertcode_grupojm.data.aDominio
import com.example.insertcode_grupojm.data.aEntidad
import com.example.insertcode_grupojm.data.local.dao.PedidoDao
import com.example.insertcode_grupojm.data.remote.EstadoRequest
import com.example.insertcode_grupojm.data.remote.PedidoEdicionRequest
import com.example.insertcode_grupojm.data.remote.PedidoRequest
import com.example.insertcode_grupojm.data.remote.PedidosApi
import com.example.insertcode_grupojm.model.Entrega
import com.example.insertcode_grupojm.model.EstadoEntrega
import com.example.insertcode_grupojm.model.EstadoPedido
import com.example.insertcode_grupojm.model.Indicadores
import com.example.insertcode_grupojm.model.Pedido
import com.example.insertcode_grupojm.model.PrioridadPedido
import com.example.insertcode_grupojm.model.ResultadoPedidos
import com.example.insertcode_grupojm.model.SinConexionException
import com.example.insertcode_grupojm.model.llamarApi
import com.example.insertcode_grupojm.util.CalculadoraIndicadores

// Almacenamiento EXTERNO = microservicio de pedidos. Almacenamiento LOCAL = Room (copia para modo sin conexión).
class PedidosRepository(
    private val api: PedidosApi,
    private val dao: PedidoDao
) {
    suspend fun pedidos(): ResultadoPedidos = try {
        val remotos = llamarApi { api.pedidos() }.map { it.aDominio() }
        dao.reemplazar(remotos.map { it.aEntidad() })
        ResultadoPedidos(remotos, sinConexion = false)
    } catch (e: SinConexionException) {
        ResultadoPedidos(dao.todos().map { it.aDominio() }, sinConexion = true)
    }

    suspend fun crear(cliente: String, producto: String, cantidad: Int, precioUnitario: Double, prioridad: PrioridadPedido): Pedido =
        llamarApi { api.crearPedido(PedidoRequest(cliente, producto, cantidad, precioUnitario, prioridad.name)) }.aDominio()

    suspend fun editar(id: String, cantidad: Int, precioUnitario: Double, prioridad: PrioridadPedido): Pedido =
        llamarApi { api.editarPedido(id, PedidoEdicionRequest(cantidad, precioUnitario, prioridad.name)) }.aDominio()

    suspend fun cambiarEstado(id: String, estado: EstadoPedido): Pedido =
        llamarApi { api.cambiarEstado(id, EstadoRequest(estado.name)) }.aDominio()

    suspend fun eliminar(id: String) {
        llamarApi { api.eliminarPedido(id) }
    }

    suspend fun entregas(): List<Entrega> = llamarApi { api.entregas() }.map { it.aDominio() }

    suspend fun cambiarEstadoEntrega(id: Long, estado: EstadoEntrega): Entrega =
        llamarApi { api.cambiarEstadoEntrega(id, EstadoRequest(estado.name)) }.aDominio()

    suspend fun indicadores(): Indicadores = try {
        llamarApi { api.indicadores() }.aDominio()
    } catch (e: SinConexionException) {
        CalculadoraIndicadores.desde(dao.todos().map { it.aDominio() })
    }

    suspend fun limpiarCopiaLocal() = dao.borrarTodos()
}
