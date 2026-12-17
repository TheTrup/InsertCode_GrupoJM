package com.example.insertcode_grupojm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.insertcode_grupojm.model.Cliente
import com.example.insertcode_grupojm.model.Pedido
import com.example.insertcode_grupojm.model.PerfilRol
import com.example.insertcode_grupojm.model.PrioridadPedido
import com.example.insertcode_grupojm.model.Producto
import com.example.insertcode_grupojm.model.comoAppException
import com.example.insertcode_grupojm.repository.CatalogoRepository
import com.example.insertcode_grupojm.repository.PedidosRepository
import com.example.insertcode_grupojm.util.Validadores
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormularioPedido(
    val editandoId: String? = null,
    val cliente: String = "",
    val producto: String = "",
    val precio: String = "",
    val cantidad: String = "",
    val prioridad: PrioridadPedido = PrioridadPedido.NORMAL,
    val errorCliente: String? = null,
    val errorProducto: String? = null,
    val errorCantidad: String? = null,
    val errorPrecio: String? = null
)

data class VentasUiState(
    val pedidos: List<Pedido> = emptyList(),
    val productos: List<Producto> = emptyList(),
    val clientes: List<Cliente> = emptyList(),
    val cargando: Boolean = false,
    val sinConexion: Boolean = false,
    val mensaje: String? = null,
    val formulario: FormularioPedido? = null
)

class VentasViewModel(
    private val pedidos: PedidosRepository,
    private val catalogo: CatalogoRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(VentasUiState())
    val estado: StateFlow<VentasUiState> = _estado.asStateFlow()

    fun consumirMensaje() = _estado.update { it.copy(mensaje = null) }

    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            try {
                val r = pedidos.pedidos()
                _estado.update { it.copy(pedidos = r.pedidos, sinConexion = r.sinConexion, cargando = false) }
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, mensaje = e.comoAppException().message) }
                return@launch
            }
            // El catálogo alimenta las listas del formulario; si falla, la pantalla sigue funcionando.
            try {
                val prods = catalogo.productos()
                val clis = catalogo.clientes()
                _estado.update { it.copy(productos = prods, clientes = clis) }
            } catch (_: Exception) { }
        }
    }

    // ---- Formulario (crear / editar) ----
    fun abrirFormulario(pedido: Pedido? = null) = _estado.update {
        it.copy(
            formulario = if (pedido == null) FormularioPedido() else FormularioPedido(
                editandoId = pedido.id, cliente = pedido.cliente, producto = pedido.producto,
                precio = pedido.precioUnitario.toLong().toString(), cantidad = pedido.cantidad.toString(),
                prioridad = pedido.prioridad
            )
        )
    }

    fun cerrarFormulario() = _estado.update { it.copy(formulario = null) }

    private fun editarForm(cambio: (FormularioPedido) -> FormularioPedido) =
        _estado.update { s -> s.formulario?.let { s.copy(formulario = cambio(it)) } ?: s }

    fun onCliente(nombre: String) = editarForm { it.copy(cliente = nombre, errorCliente = null) }
    fun onProducto(p: Producto) = editarForm { it.copy(producto = p.nombre, precio = p.precio.toLong().toString(), errorProducto = null, errorPrecio = null) }
    fun onCantidad(v: String) = editarForm { it.copy(cantidad = v.filter(Char::isDigit), errorCantidad = null) }
    fun onPrecio(v: String) = editarForm { it.copy(precio = v.filter { c -> c.isDigit() || c == '.' }, errorPrecio = null) }
    fun onPrioridad(p: PrioridadPedido) = editarForm { it.copy(prioridad = p) }

    fun guardar() {
        val f = _estado.value.formulario ?: return
        val editando = f.editandoId != null
        val errCliente = if (editando) null else Validadores.obligatorio(f.cliente, "un cliente")
        val errProducto = if (editando) null else Validadores.obligatorio(f.producto, "un producto")
        val errCantidad = Validadores.cantidad(f.cantidad)
        val errPrecio = Validadores.precio(f.precio)
        if (listOf(errCliente, errProducto, errCantidad, errPrecio).any { it != null }) {
            editarForm { it.copy(errorCliente = errCliente, errorProducto = errProducto, errorCantidad = errCantidad, errorPrecio = errPrecio) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            try {
                val cantidad = f.cantidad.toInt()
                val precio = f.precio.toDouble()
                if (editando) pedidos.editar(f.editandoId!!, cantidad, precio, f.prioridad)
                else pedidos.crear(f.cliente, f.producto, cantidad, precio, f.prioridad)
                _estado.update { it.copy(formulario = null, mensaje = if (editando) "Pedido actualizado" else "Pedido creado") }
                recargarSoloPedidos()
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, mensaje = e.comoAppException().message) }
            }
        }
    }

    // ---- Acciones por rol (el rol decide con polimorfismo) ----
    fun avanzar(pedido: Pedido, perfil: PerfilRol) {
        val siguiente = perfil.siguienteEstado(pedido.estado) ?: return
        ejecutar("Pedido ${pedido.id}: ${siguiente.etiqueta}") { pedidos.cambiarEstado(pedido.id, siguiente) }
    }

    fun cancelar(pedido: Pedido, perfil: PerfilRol) {
        if (!perfil.puedeCancelar(pedido.estado)) return
        ejecutar("Pedido ${pedido.id} cancelado") { pedidos.cambiarEstado(pedido.id, com.example.insertcode_grupojm.model.EstadoPedido.CANCELADO) }
    }

    fun eliminar(pedido: Pedido) = ejecutar("Pedido ${pedido.id} eliminado") { pedidos.eliminar(pedido.id) }

    private fun ejecutar(exito: String, accion: suspend () -> Unit) {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            try {
                accion()
                _estado.update { it.copy(mensaje = exito) }
                recargarSoloPedidos()
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, mensaje = e.comoAppException().message) }
            }
        }
    }

    private suspend fun recargarSoloPedidos() {
        try {
            val r = pedidos.pedidos()
            _estado.update { it.copy(pedidos = r.pedidos, sinConexion = r.sinConexion, cargando = false) }
        } catch (e: Exception) {
            _estado.update { it.copy(cargando = false, mensaje = e.comoAppException().message) }
        }
    }
}
