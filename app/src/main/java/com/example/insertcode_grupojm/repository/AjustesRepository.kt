package com.example.insertcode_grupojm.repository

import com.example.insertcode_grupojm.data.local.PreferencesManager
import kotlinx.coroutines.flow.Flow

// Ajustes locales (DataStore): solo la IP del servidor. Jamás correo ni contraseña.
class AjustesRepository(private val preferencias: PreferencesManager) {
    val host: Flow<String> = preferencias.hostServidorFlow
    suspend fun guardarHost(host: String) = preferencias.guardarHostServidor(host)
}
