package com.example.insertcode_grupojm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.insertcode_grupojm.model.Clima
import com.example.insertcode_grupojm.model.Coordenada
import com.example.insertcode_grupojm.model.Indicadores
import com.example.insertcode_grupojm.model.comoAppException
import com.example.insertcode_grupojm.repository.ClimaRepository
import com.example.insertcode_grupojm.repository.PedidosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val indicadores: Indicadores = Indicadores(),
    val clima: Clima? = null,
    val errorClima: String? = null,
    val ubicacion: Coordenada? = null,
    val cargando: Boolean = false,
    val mensaje: String? = null
)

class DashboardViewModel(
    private val pedidos: PedidosRepository,
    private val clima: ClimaRepository
) : ViewModel() {

    companion object {
        // Santiago de Chile: ubicación por defecto si el GPS no está disponible.
        val SANTIAGO = Coordenada(-33.4489, -70.6693)
    }

    private val _estado = MutableStateFlow(DashboardUiState())
    val estado: StateFlow<DashboardUiState> = _estado.asStateFlow()

    fun consumirMensaje() = _estado.update { it.copy(mensaje = null) }

    fun onUbicacion(coordenada: Coordenada?) {
        if (coordenada == null) {
            _estado.update { it.copy(mensaje = "No se pudo obtener tu ubicación. Activa el GPS.") }
            return
        }
        _estado.update { it.copy(ubicacion = coordenada) }
        cargarClima()
    }

    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            try {
                val ind = pedidos.indicadores()
                _estado.update { it.copy(indicadores = ind, cargando = false) }
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, mensaje = e.comoAppException().message) }
            }
        }
        cargarClima()
    }

    private fun cargarClima() {
        viewModelScope.launch {
            val punto = _estado.value.ubicacion ?: SANTIAGO
            try {
                val c = clima.clima(punto.latitud, punto.longitud)
                _estado.update { it.copy(clima = c, errorClima = null) }
            } catch (e: Exception) {
                _estado.update { it.copy(errorClima = e.comoAppException().message) }
            }
        }
    }
}
