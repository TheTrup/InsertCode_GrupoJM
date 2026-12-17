package com.example.insertcode_grupojm.ui.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.insertcode_grupojm.model.EstadoPedido
import com.example.insertcode_grupojm.model.Indicadores
import com.example.insertcode_grupojm.model.Usuario
import com.example.insertcode_grupojm.ui.components.EfectoMensaje
import com.example.insertcode_grupojm.ui.components.TituloSeccion
import com.example.insertcode_grupojm.ui.components.rememberSolicitarUbicacion
import com.example.insertcode_grupojm.util.Formato
import com.example.insertcode_grupojm.viewmodel.DashboardViewModel

@Composable
fun InicioScreen(usuario: Usuario, viewModel: DashboardViewModel) {
    val estado by viewModel.estado.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(Unit) { viewModel.cargar() }
    EfectoMensaje(estado.mensaje, snackbar, viewModel::consumirMensaje)
    val pedirUbicacion = rememberSolicitarUbicacion(viewModel::onUbicacion)

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text("Hola, ${usuario.nombre.ifBlank { usuario.email.substringBefore("@") }}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                AssistChip(onClick = {}, label = { Text(usuario.rol.etiqueta) })
            }

            // API pública externa (Retrofit) mostrada en la interfaz
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth().animateContentSize()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Cloud, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Clima para tus rutas (Open-Meteo)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    val clima = estado.clima
                    when {
                        clima != null -> {
                            Text("${clima.temperatura} °C · ${clima.descripcion}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text("Viento: ${clima.viento} km/h", style = MaterialTheme.typography.bodyMedium)
                        }
                        estado.errorClima != null -> Text(estado.errorClima.orEmpty(), color = MaterialTheme.colorScheme.error)
                        else -> CircularProgressIndicator(modifier = Modifier.height(24.dp))
                    }
                    Text(
                        if (estado.ubicacion != null) "Según tu ubicación GPS" else "Ubicación por defecto: Santiago",
                        style = MaterialTheme.typography.labelSmall
                    )
                    OutlinedButton(onClick = pedirUbicacion) {
                        Icon(Icons.Default.MyLocation, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Usar mi ubicación")
                    }
                }
            }

            TituloSeccion("Indicadores")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                TarjetaKpi("Pedidos", estado.indicadores.totalPedidos.toString(), Modifier.weight(1f))
                TarjetaKpi("Por entregar", estado.indicadores.entregasPendientes.toString(), Modifier.weight(1f))
            }
            TarjetaKpi("Ventas totales", Formato.pesos(estado.indicadores.ventasTotales), Modifier.fillMaxWidth())

            TituloSeccion("Pedidos por estado")
            GraficoEstados(estado.indicadores)
            Spacer(Modifier.height(8.dp))
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun TarjetaKpi(titulo: String, valor: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(titulo, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(valor, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

// Barras horizontales animadas (sin librerías externas).
@Composable
private fun GraficoEstados(indicadores: Indicadores) {
    val maximo = (indicadores.porEstado.values.maxOrNull() ?: 0).coerceAtLeast(1)
    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            EstadoPedido.entries.forEach { estado ->
                val cantidad = indicadores.porEstado[estado] ?: 0
                val proporcion by animateFloatAsState(
                    targetValue = cantidad.toFloat() / maximo,
                    animationSpec = tween(durationMillis = 700),
                    label = "barra${estado.name}"
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(estado.etiqueta, style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(90.dp))
                    Box(Modifier.weight(1f).height(14.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(7.dp))) {
                        Box(Modifier.fillMaxWidth(proporcion).height(14.dp).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(7.dp)))
                    }
                    Text("  $cantidad", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
