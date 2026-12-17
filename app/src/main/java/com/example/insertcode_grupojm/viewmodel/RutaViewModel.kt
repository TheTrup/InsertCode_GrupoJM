package com.example.insertcode_grupojm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.insertcode_grupojm.model.Coordenada
import com.example.insertcode_grupojm.model.Entrega
import com.example.insertcode_grupojm.model.EstadoEntrega
import com.example.insertcode_grupojm.model.comoAppException
import com.example.insertcode_grupojm.repository.PedidosRepository
import com.example.insertcode_grupojm.util.Geo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EntregaVista(val entrega: Entrega, val distanciaKm: Double?)

data class RutaUiState(
    val entregas: List<EntregaVista> = emptyList(),
    val ubicacion: Coordenada? = null,
    val cargando: Boolean = false,
    val mensaje: String? = null
)

class RutaViewModel(private val pedidos: PedidosRepository) : ViewModel() {

    private val _estado = MutableStateFlow(RutaUiState())
    val estado: StateFlow<RutaUiState> = _estado.asStateFlow()

    private var entregasBase: List<Entrega> = emptyList()

    fun consumirMensaje() = _estado.update { it.copy(mensaje = null) }

    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            try {
                entregasBase = pedidos.entregas()
                _estado.update { it.copy(cargando = false, entregas = ordenar(entregasBase, it.ubicacion)) }
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, mensaje = e.comoAppException().message) }
            }
        }
    }

    // Llega desde el GPS: reordena las entregas de la más cercana a la más lejana.
    fun onUbicacion(coordenada: Coordenada?) {
        if (coordenada == null) {
            _estado.update { it.copy(mensaje = "No se pudo obtener tu ubicación. Activa el GPS.") }
            return
        }
        _estado.update { it.copy(ubicacion = coordenada, entregas = ordenar(entregasBase, coordenada)) }
    }

    fun marcarEstado(entrega: Entrega, estado: EstadoEntrega) {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            try {
                pedidos.cambiarEstadoEntrega(entrega.id, estado)
                _estado.update { it.copy(mensaje = "Entrega de ${entrega.cliente}: ${estado.etiqueta}") }
                cargar()
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, mensaje = e.comoAppException().message) }
            }
        }
    }

    internal fun ordenar(lista: List<Entrega>, origen: Coordenada?): List<EntregaVista> {
        val vistas = lista.map { e ->
            EntregaVista(e, origen?.let { Geo.distanciaKm(it, Coordenada(e.latitud, e.longitud)) })
        }
        return if (origen == null) vistas else vistas.sortedBy { it.distanciaKm }
    }
}
