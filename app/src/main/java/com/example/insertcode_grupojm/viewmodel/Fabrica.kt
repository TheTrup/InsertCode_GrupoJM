package com.example.insertcode_grupojm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.insertcode_grupojm.AppContainer

// Fábrica única: construye cada ViewModel con los repositorios del AppContainer.
object Fabrica : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(LoginViewModel::class.java) -> LoginViewModel(
            AppContainer.authRepository,
            AppContainer.ajustesRepository,
            alCerrarSesion = { AppContainer.pedidosRepository.limpiarCopiaLocal() }
        )
        modelClass.isAssignableFrom(RegisterViewModel::class.java) -> RegisterViewModel(AppContainer.authRepository)
        modelClass.isAssignableFrom(RecuperarClaveViewModel::class.java) -> RecuperarClaveViewModel(AppContainer.authRepository)
        modelClass.isAssignableFrom(VentasViewModel::class.java) ->
            VentasViewModel(AppContainer.pedidosRepository, AppContainer.catalogoRepository)
        modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
            DashboardViewModel(AppContainer.pedidosRepository, AppContainer.climaRepository)
        modelClass.isAssignableFrom(CatalogoViewModel::class.java) -> CatalogoViewModel(AppContainer.catalogoRepository)
        modelClass.isAssignableFrom(RutaViewModel::class.java) -> RutaViewModel(AppContainer.pedidosRepository)
        modelClass.isAssignableFrom(UsuariosViewModel::class.java) -> UsuariosViewModel(AppContainer.authRepository)
        modelClass.isAssignableFrom(PerfilViewModel::class.java) -> PerfilViewModel(AppContainer.authRepository)
        else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    } as T
}
