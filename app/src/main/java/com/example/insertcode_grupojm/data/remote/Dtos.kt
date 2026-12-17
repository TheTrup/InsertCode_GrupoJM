package com.example.insertcode_grupojm.data.remote

import com.google.gson.annotations.SerializedName

// DTO = forma exacta del JSON que envían/reciben los microservicios.
data class UsuarioDto(val id: Long, val correo: String, val nombre: String?, val telefono: String?, val rol: String, val proveedor: String?)
data class SesionDto(val token: String, val usuario: UsuarioDto)
data class LoginRequest(val correo: String, val clave: String)
data class RegistroRequest(val correo: String, val clave: String, val confirmarClave: String)
data class GoogleRequest(val correo: String, val nombre: String)
data class RecuperarRequest(val correo: String)
data class RecuperarResponse(val mensaje: String, val codigo: String)
data class RestablecerRequest(val correo: String, val codigo: String, val nuevaClave: String, val confirmarClave: String)
data class MensajeDto(val mensaje: String)
data class PerfilRequest(val nombre: String, val telefono: String)
data class RolRequest(val rol: String)

data class ProductoDto(val id: Long, val nombre: String, val sku: String, val precio: Double, val stock: Int)
data class ProductoRequest(val nombre: String, val sku: String, val precio: Double, val stock: Int)
data class ClienteDto(val id: Long, val nombre: String, val direccion: String, val latitud: Double, val longitud: Double)

data class PedidoDto(
    val id: String,
    val cliente: String,
    val producto: String,
    val cantidad: Int,
    val total: Double,
    val estado: String,
    val prioridad: String,
    @SerializedName("creado_por") val creadoPor: String?,
    @SerializedName("creado_en") val creadoEn: Long
)
data class PedidoRequest(val cliente: String, val producto: String, val cantidad: Int, val precioUnitario: Double, val prioridad: String)
data class PedidoEdicionRequest(val cantidad: Int, val precioUnitario: Double, val prioridad: String)
data class EstadoRequest(val estado: String)

data class EntregaDto(
    val id: Long,
    @SerializedName("pedido_id") val pedidoId: String,
    val cliente: String,
    val direccion: String,
    val latitud: Double,
    val longitud: Double,
    val estado: String
)
data class IndicadoresDto(
    val totalPedidos: Int,
    val ventasTotales: Double,
    val porEstado: Map<String, Int>,
    val entregasPendientes: Int
)

// API pública externa (Open-Meteo)
data class ClimaDto(val current: ClimaActualDto?)
data class ClimaActualDto(
    @SerializedName("temperature_2m") val temperatura: Double,
    @SerializedName("wind_speed_10m") val viento: Double,
    @SerializedName("weather_code") val codigo: Int
)
