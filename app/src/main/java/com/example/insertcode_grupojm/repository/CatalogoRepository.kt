package com.example.insertcode_grupojm.repository

import com.example.insertcode_grupojm.data.aDominio
import com.example.insertcode_grupojm.data.remote.CatalogoApi
import com.example.insertcode_grupojm.data.remote.ProductoRequest
import com.example.insertcode_grupojm.model.Cliente
import com.example.insertcode_grupojm.model.Producto
import com.example.insertcode_grupojm.model.llamarApi

class CatalogoRepository(private val api: CatalogoApi) {

    suspend fun productos(): List<Producto> = llamarApi { api.productos() }.map { it.aDominio() }

    suspend fun crear(nombre: String, sku: String, precio: Double, stock: Int): Producto =
        llamarApi { api.crearProducto(ProductoRequest(nombre.trim(), sku.trim(), precio, stock)) }.aDominio()

    suspend fun actualizar(id: Long, nombre: String, sku: String, precio: Double, stock: Int): Producto =
        llamarApi { api.actualizarProducto(id, ProductoRequest(nombre.trim(), sku.trim(), precio, stock)) }.aDominio()

    suspend fun eliminar(id: Long) {
        llamarApi { api.eliminarProducto(id) }
    }

    suspend fun clientes(): List<Cliente> = llamarApi { api.clientes() }.map { it.aDominio() }
}
