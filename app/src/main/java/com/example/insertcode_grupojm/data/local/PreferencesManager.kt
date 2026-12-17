package com.example.insertcode_grupojm.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStorePreferences by preferencesDataStore(name = "preferencias_usuario")

// Almacenamiento local de ajustes. NUNCA guarda correo ni contraseña del usuario.
class PreferencesManager(private val context: Context) {

    private val MODO_ESPECIAL_KEY = booleanPreferencesKey("modo_especial")
    private val HOST_KEY = stringPreferencesKey("host_servidor")

    val modoEspecialFlow: Flow<Boolean> = context.dataStorePreferences.data.map { preferences ->
        preferences[MODO_ESPECIAL_KEY] ?: false
    }

    val hostServidorFlow: Flow<String> = context.dataStorePreferences.data.map { preferences ->
        preferences[HOST_KEY] ?: "10.0.2.2"
    }

    suspend fun guardarModoEspecial(activo: Boolean) {
        context.dataStorePreferences.edit { preferences ->
            preferences[MODO_ESPECIAL_KEY] = activo
        }
    }

    suspend fun guardarHostServidor(host: String) {
        context.dataStorePreferences.edit { preferences ->
            preferences[HOST_KEY] = host
        }
    }
}
