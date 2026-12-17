package com.example.insertcode_grupojm.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.insertcode_grupojm.data.local.entity.PedidoEntity

@Dao
abstract class PedidoDao {
    @Query("SELECT * FROM pedidos_cache ORDER BY creadoEn DESC, id DESC")
    abstract suspend fun todos(): List<PedidoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertarTodos(pedidos: List<PedidoEntity>)

    @Query("DELETE FROM pedidos_cache")
    abstract suspend fun borrarTodos()

    // Reemplaza todo el contenido en una sola transacción.
    @Transaction
    open suspend fun reemplazar(pedidos: List<PedidoEntity>) {
        borrarTodos()
        insertarTodos(pedidos)
    }
}
