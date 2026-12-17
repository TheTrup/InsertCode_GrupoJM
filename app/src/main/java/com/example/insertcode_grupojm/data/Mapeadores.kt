package com.example.insertcode_grupojm.data

import com.example.insertcode_grupojm.data.local.entity.PedidoEntity
import com.example.insertcode_grupojm.data.remote.ClienteDto
import com.example.insertcode_grupojm.data.remote.ClimaActualDto
import com.example.insertcode_grupojm.data.remote.EntregaDto
import com.example.insertcode_grupojm.data.remote.IndicadoresDto
import com.example.insertcode_grupojm.data.remote.PedidoDto
import com.example.insertcode_grupojm.data.remote.ProductoDto
import com.example.insertcode_grupojm.data.remote.UsuarioDto
import com.example.insertcode_grupojm.model.Cliente
import com.example.insertcode_grupojm.model.Clima
import com.example.insertcode_grupojm.model.Entrega
import com.example.insertcode_grupojm.model.EstadoEntrega
import com.example.insertcode_grupojm.model.EstadoPedido
import com.example.insertcode_grupojm.model.Indicadores
import com.example.insertcode_grupojm.model.Pedido
import com.example.insertcode_grupojm.model.PrioridadPedido
import com.example.insertcode_grupojm.model.Producto
import com.example.insertcode_grupojm.model.Rol
import com.example.insertcode_grupojm.model.Usuario
import com.example.insertcode_grupojm.util.DescripcionClima

// Conversores DTO / Entity -> modelo de dominio (y de vuelta para Room).

fun UsuarioDto.aDominio() = Usuario(
    id = id,
    email = correo,
    nombre = nombre.orEmpty(),
    telefono = telefono.orEmpty(),
    rol = Rol.entries.firstOrNull { it.name == rol } ?: Rol.VENDEDOR,
    proveedor = proveedor ?: "local"
)

fun PedidoDto.aDominio() = Pedido(
    id = id, cliente = cliente, producto = producto, cantidad = cantidad, total = total,
    estado = EstadoPedido.desde(estado), prioridad = PrioridadPedido.desde(prioridad),
    creadoPor = creadoPor.orEmpty(), creadoEn = creadoEn
)

fun Pedido.aEntidad() = PedidoEntity(
    id = id, cliente = cliente, producto = producto, cantidad = cantidad, total = total,
    estado = estado.name, prioridad = prioridad.name, creadoPor = creadoPor, creadoEn = creadoEn
)

fun PedidoEntity.aDominio() = Pedido(
    id = id, cliente = cliente, producto = producto, cantidad = cantidad, total = total,
    estado = EstadoPedido.desde(estado), prioridad = PrioridadPedido.desde(prioridad),
    creadoPor = creadoPor, creadoEn = creadoEn
)

fun ProductoDto.aDominio() = Producto(id, nombre, sku, precio, stock)
fun ClienteDto.aDominio() = Cliente(id, nombre, direccion, latitud, longitud)
fun EntregaDto.aDominio() = Entrega(id, pedidoId, cliente, direccion, latitud, longitud, EstadoEntrega.desde(estado))

fun IndicadoresDto.aDominio() = Indicadores(
    totalPedidos = totalPedidos,
    ventasTotales = ventasTotales,
    porEstado = EstadoPedido.entries.associateWith { porEstado[it.name] ?: 0 },
    entregasPendientes = entregasPendientes
)

fun ClimaActualDto.aDominio() = Clima(temperatura, viento, DescripcionClima.de(codigo))
