package com.example.insertcode_grupojm.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Copia local (Room) de los pedidos del microservicio: permite ver datos sin conexión.
@Entity(tableName = "pedidos_cache")
data class PedidoEntity(
    @PrimaryKey val id: String,
    val cliente: String,
    val producto: String,
    val cantidad: Int,
    val total: Double,
    val estado: String,
    val prioridad: String,
    val creadoPor: String,
    val creadoEn: Long
)
