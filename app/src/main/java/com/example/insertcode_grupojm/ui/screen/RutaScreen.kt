package com.example.insertcode_grupojm.ui.screen

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.insertcode_grupojm.model.EstadoEntrega
import com.example.insertcode_grupojm.model.PerfilRol
import com.example.insertcode_grupojm.model.Permiso
import com.example.insertcode_grupojm.ui.components.EfectoMensaje
import com.example.insertcode_grupojm.ui.components.TituloSeccion
import com.example.insertcode_grupojm.ui.components.rememberSolicitarUbicacion
import com.example.insertcode_grupojm.util.Formato
import com.example.insertcode_grupojm.viewmodel.EntregaVista
import com.example.insertcode_grupojm.viewmodel.RutaViewModel

@Composable
fun RutaScreen(perfil: PerfilRol, viewModel: RutaViewModel) {
    val estado by viewModel.estado.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val contexto = LocalContext.current
    LaunchedEffect(Unit) { viewModel.cargar() }
    EfectoMensaje(estado.mensaje, snackbar, viewModel::consumirMensaje)
    val pedirUbicacion = rememberSolicitarUbicacion(viewModel::onUbicacion)

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TituloSeccion("Ruta GPS")
            Button(onClick = pedirUbicacion, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.MyLocation, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Usar mi ubicación (GPS)")
            }
            estado.ubicacion?.let {
                Text("Tu ubicación: %.4f, %.4f. Entregas ordenadas por cercanía.".format(it.latitud, it.longitud), style = MaterialTheme.typography.bodySmall)
            }
            if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                items(estado.entregas, key = { it.entrega.id }) { vista ->
                    TarjetaEntrega(
                        vista = vista,
                        puedeRegistrar = perfil.puede(Permiso.REGISTRAR_ENTREGA),
                        onEstado = { viewModel.marcarEstado(vista.entrega, it) },
                        onMapa = {
                            val uri = Uri.parse("geo:${vista.entrega.latitud},${vista.entrega.longitud}?q=${vista.entrega.latitud},${vista.entrega.longitud}(${Uri.encode(vista.entrega.cliente)})")
                            try { contexto.startActivity(Intent(Intent.ACTION_VIEW, uri)) } catch (_: Exception) { }
                        }
                    )
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun TarjetaEntrega(vista: EntregaVista, puedeRegistrar: Boolean, onEstado: (EstadoEntrega) -> Unit, onMapa: () -> Unit) {
    val e = vista.entrega
    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(e.cliente, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                vista.distanciaKm?.let { Text(Formato.km(it), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) }
            }
            Text(e.direccion, style = MaterialTheme.typography.bodyMedium)
            Text("Pedido ${e.pedidoId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                AssistChip(onClick = {}, label = { Text(e.estado.etiqueta) })
                TextButton(onClick = onMapa) {
                    Icon(Icons.Default.Map, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Ver en mapa")
                }
            }
            if (puedeRegistrar) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (e.estado == EstadoEntrega.PENDIENTE) OutlinedButton(onClick = { onEstado(EstadoEntrega.EN_RUTA) }) { Text("Salir a ruta") }
                    if (e.estado != EstadoEntrega.ENTREGADA) Button(onClick = { onEstado(EstadoEntrega.ENTREGADA) }) { Text("Marcar entregada") }
                }
            }
        }
    }
}
