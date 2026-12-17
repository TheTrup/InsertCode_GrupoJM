package com.example.insertcode_grupojm.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.os.Build
import com.example.insertcode_grupojm.model.Coordenada
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.Executor
import kotlin.coroutines.resume

// Recurso nativo #2: GPS del dispositivo (LocationManager). El permiso lo pide la pantalla.
class UbicacionHelper(private val context: Context) {

    @SuppressLint("MissingPermission")
    suspend fun obtenerUbicacion(): Coordenada? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val proveedor = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .firstOrNull { lm.isProviderEnabled(it) } ?: return null

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                // Android 11 o superior: pide la ubicación actual
                suspendCancellableCoroutine { cont ->
                    val ejecutor = Executor { it.run() }
                    lm.getCurrentLocation(proveedor, null, ejecutor) { loc: Location? ->
                        val ultima = loc ?: lm.getLastKnownLocation(proveedor)
                        if (cont.isActive) cont.resume(ultima?.let { Coordenada(it.latitude, it.longitude) })
                    }
                }
            } else {
                // Android antiguo: usa la última ubicación conocida
                lm.getLastKnownLocation(proveedor)?.let { Coordenada(it.latitude, it.longitude) }
            }
        } catch (_: SecurityException) {
            null
        }
    }
}