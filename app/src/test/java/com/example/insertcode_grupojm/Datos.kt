package com.example.insertcode_grupojm

import com.example.insertcode_grupojm.data.remote.EntregaDto
import com.example.insertcode_grupojm.data.remote.PedidoDto
import com.example.insertcode_grupojm.data.remote.SesionDto
import com.example.insertcode_grupojm.data.remote.UsuarioDto
import com.example.insertcode_grupojm.model.Cliente
import com.example.insertcode_grupojm.model.Entrega
import com.example.insertcode_grupojm.model.EstadoEntrega
import com.example.insertcode_grupojm.model.EstadoPedido
import com.example.insertcode_grupojm.model.Pedido
import com.example.insertcode_grupojm.model.PrioridadPedido
import com.example.insertcode_grupojm.model.Producto
import com.example.insertcode_grupojm.model.Rol
import com.example.insertcode_grupojm.model.Usuario
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

// Datos de ejemplo compartidos por las pruebas.
object Datos {
    val usuario = Usuario(id = 1, email = "vendedor@insertcode.cl", nombre = "Vera", telefono = "", rol = Rol.VENDEDOR)
    val usuarioDto = UsuarioDto(1, "vendedor@insertcode.cl", "Vera", "", "VENDEDOR", "local")
    val sesionDto = SesionDto("token-abc", usuarioDto)

    fun pedido(id: String = "PED-101", estado: EstadoPedido = EstadoPedido.PENDIENTE) = Pedido(
        id = id, cliente = "Minimarket", producto = "Bebidas", cantidad = 10, total = 125000.0,
        estado = estado, prioridad = PrioridadPedido.ALTA, creadoPor = "vendedor@insertcode.cl", creadoEn = 1L
    )

    fun pedidoDto(id: String = "PED-101", estado: String = "PENDIENTE") =
        PedidoDto(id, "Minimarket", "Bebidas", 10, 125000.0, estado, "ALTA", "vendedor@insertcode.cl", 1L)

    val producto = Producto(1, "Bebidas", "BEB-001", 12500.0, 100)
    val cliente = Cliente(1, "Minimarket", "Av. Matta 560", -33.4569, -70.6483)
    val entrega = Entrega(1, "PED-101", "Minimarket", "Av. Matta 560", -33.4569, -70.6483, EstadoEntrega.PENDIENTE)
    val entregaDto = EntregaDto(1, "PED-101", "Minimarket", "Av. Matta 560", -33.4569, -70.6483, "PENDIENTE")

    fun errorHttp(codigo: Int, mensaje: String) = HttpException(
        Response.error<Any>(codigo, """{"error":"$mensaje"}""".toResponseBody("application/json".toMediaType()))
    )
}
