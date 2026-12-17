package com.example.insertcode_grupojm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.insertcode_grupojm.model.Producto
import com.example.insertcode_grupojm.model.comoAppException
import com.example.insertcode_grupojm.repository.CatalogoRepository
import com.example.insertcode_grupojm.util.Validadores
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormularioProducto(
    val editandoId: Long? = null,
    val nombre: String = "",
    val sku: String = "",
    val precio: String = "",
    val stock: String = "",
    val errorNombre: String? = null,
    val errorSku: String? = null,
    val errorPrecio: String? = null,
    val errorStock: String? = null
)

data class CatalogoUiState(
    val productos: List<Producto> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null,
    val formulario: FormularioProducto? = null
)

class CatalogoViewModel(private val repo: CatalogoRepository) : ViewModel() {

    private val _estado = MutableStateFlow(CatalogoUiState())
    val estado: StateFlow<CatalogoUiState> = _estado.asStateFlow()

    fun consumirMensaje() = _estado.update { it.copy(mensaje = null) }

    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            try {
                _estado.update { it.copy(productos = repo.productos(), cargando = false) }
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, mensaje = e.comoAppException().message) }
            }
        }
    }

    fun abrirFormulario(producto: Producto? = null) = _estado.update {
        it.copy(
            formulario = if (producto == null) FormularioProducto() else FormularioProducto(
                editandoId = producto.id, nombre = producto.nombre, sku = producto.sku,
                precio = producto.precio.toLong().toString(), stock = producto.stock.toString()
            )
        )
    }

    fun cerrarFormulario() = _estado.update { it.copy(formulario = null) }

    private fun editarForm(cambio: (FormularioProducto) -> FormularioProducto) =
        _estado.update { s -> s.formulario?.let { s.copy(formulario = cambio(it)) } ?: s }

    fun onNombre(v: String) = editarForm { it.copy(nombre = v, errorNombre = null) }
    fun onSku(v: String) = editarForm { it.copy(sku = v, errorSku = null) }
    fun onPrecio(v: String) = editarForm { it.copy(precio = v.filter { c -> c.isDigit() || c == '.' }, errorPrecio = null) }
    fun onStock(v: String) = editarForm { it.copy(stock = v.filter(Char::isDigit), errorStock = null) }

    fun guardar() {
        val f = _estado.value.formulario ?: return
        val errNombre = Validadores.nombre(f.nombre)
        val errSku = Validadores.sku(f.sku)
        val errPrecio = Validadores.precio(f.precio)
        val errStock = Validadores.stock(f.stock)
        if (listOf(errNombre, errSku, errPrecio, errStock).any { it != null }) {
            editarForm { it.copy(errorNombre = errNombre, errorSku = errSku, errorPrecio = errPrecio, errorStock = errStock) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            try {
                val precio = f.precio.toDouble()
                val stock = f.stock.toInt()
                if (f.editandoId == null) repo.crear(f.nombre, f.sku, precio, stock)
                else repo.actualizar(f.editandoId, f.nombre, f.sku, precio, stock)
                _estado.update { it.copy(formulario = null, mensaje = "Producto guardado") }
                cargar()
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, mensaje = e.comoAppException().message) }
            }
        }
    }

    fun eliminar(producto: Producto) {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            try {
                repo.eliminar(producto.id)
                _estado.update { it.copy(mensaje = "Producto eliminado") }
                cargar()
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, mensaje = e.comoAppException().message) }
            }
        }
    }
}
