package com.example.insertcode_grupojm.model

// Modelos de dominio: lo que usa la app (separados de los DTO de la red y de las entidades de Room).

data class Usuario(
    val id: Long,
    val email: String,
    val nombre: String = "",
    val telefono: String = "",
    val rol: Rol,
    val proveedor: String = "local"
)

enum class EstadoPedido(val etiqueta: String) {
    PENDIENTE("Pendiente"),
    EN_PROCESO("En proceso"),
    DESPACHADO("Despachado"),
    ENTREGADO("Entregado"),
    CANCELADO("Cancelado");

    val cerrado: Boolean get() = this == ENTREGADO || this == CANCELADO

    companion object {
        fun desde(valor: String): EstadoPedido = entries.firstOrNull { it.name == valor } ?: PENDIENTE
    }
}

enum class PrioridadPedido(val etiqueta: String) {
    BAJA("Baja"), NORMAL("Normal"), ALTA("Alta");

    companion object {
        fun desde(valor: String): PrioridadPedido = entries.firstOrNull { it.name == valor } ?: NORMAL
    }
}

data class Pedido(
    val id: String,
    val cliente: String,
    val producto: String,
    val cantidad: Int,
    val total: Double,
    val estado: EstadoPedido,
    val prioridad: PrioridadPedido,
    val creadoPor: String,
    val creadoEn: Long
) {
    val precioUnitario: Double get() = if (cantidad > 0) total / cantidad else 0.0
}

data class Producto(
    val id: Long,
    val nombre: String,
    val sku: String,
    val precio: Double,
    val stock: Int
)

data class Cliente(
    val id: Long,
    val nombre: String,
    val direccion: String,
    val latitud: Double,
    val longitud: Double
)

enum class EstadoEntrega(val etiqueta: String) {
    PENDIENTE("Pendiente"), EN_RUTA("En ruta"), ENTREGADA("Entregada");

    companion object {
        fun desde(valor: String): EstadoEntrega = entries.firstOrNull { it.name == valor } ?: PENDIENTE
    }
}

data class Entrega(
    val id: Long,
    val pedidoId: String,
    val cliente: String,
    val direccion: String,
    val latitud: Double,
    val longitud: Double,
    val estado: EstadoEntrega
)

data class Indicadores(
    val totalPedidos: Int = 0,
    val ventasTotales: Double = 0.0,
    val porEstado: Map<EstadoPedido, Int> = emptyMap(),
    val entregasPendientes: Int = 0
)

data class Clima(
    val temperatura: Double,
    val viento: Double,
    val descripcion: String
)

data class Coordenada(val latitud: Double, val longitud: Double)

// Resultado de pedir pedidos: "sinConexion" indica que se mostraron los datos guardados en Room.
data class ResultadoPedidos(val pedidos: List<Pedido>, val sinConexion: Boolean)
