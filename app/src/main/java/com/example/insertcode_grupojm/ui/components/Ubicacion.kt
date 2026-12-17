package com.example.insertcode_grupojm.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.insertcode_grupojm.AppContainer
import com.example.insertcode_grupojm.model.Coordenada
import kotlinx.coroutines.launch

// Devuelve una función que pide el permiso de GPS (si falta) y entrega la coordenada actual.
@Composable
fun rememberSolicitarUbicacion(onResultado: (Coordenada?) -> Unit): () -> Unit {
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()
    val callback by rememberUpdatedState(onResultado)

    val obtener: () -> Unit = {
        scope.launch { callback(AppContainer.ubicacionHelper.obtenerUbicacion()) }
    }
    val lanzador = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permisos ->
        if (permisos.values.any { it }) obtener() else callback(null)
    }
    return {
        val fino = ContextCompat.checkSelfPermission(contexto, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val grueso = ContextCompat.checkSelfPermission(contexto, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fino || grueso) obtener()
        else lanzador.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }
}
