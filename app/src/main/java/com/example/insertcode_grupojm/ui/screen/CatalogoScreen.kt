package com.example.insertcode_grupojm.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.insertcode_grupojm.model.PerfilRol
import com.example.insertcode_grupojm.model.Permiso
import com.example.insertcode_grupojm.model.Producto
import com.example.insertcode_grupojm.ui.components.CampoFormulario
import com.example.insertcode_grupojm.ui.components.EfectoMensaje
import com.example.insertcode_grupojm.ui.components.TituloSeccion
import com.example.insertcode_grupojm.util.Formato
import com.example.insertcode_grupojm.viewmodel.CatalogoViewModel

@Composable
fun CatalogoScreen(perfil: PerfilRol, viewModel: CatalogoViewModel) {
    val estado by viewModel.estado.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var aEliminar by remember { mutableStateOf<Producto?>(null) }
    val puedeEditar = perfil.puede(Permiso.GESTIONAR_CATALOGO)
    LaunchedEffect(Unit) { viewModel.cargar() }
    EfectoMensaje(estado.mensaje, snackbar, viewModel::consumirMensaje)

    estado.formulario?.let { f ->
        AlertDialog(
            onDismissRequest = viewModel::cerrarFormulario,
            title = { Text(if (f.editandoId == null) "Nuevo producto" else "Editar producto") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    CampoFormulario(f.nombre, viewModel::onNombre, "Nombre", Icons.Default.Inventory2, f.errorNombre)
                    CampoFormulario(f.sku, viewModel::onSku, "SKU", Icons.Default.QrCode, f.errorSku)
                    CampoFormulario(f.precio, viewModel::onPrecio, "Precio", Icons.Default.Payments, f.errorPrecio, teclado = KeyboardType.Decimal)
                    CampoFormulario(f.stock, viewModel::onStock, "Stock", Icons.Default.Numbers, f.errorStock, teclado = KeyboardType.Number, accionIme = ImeAction.Done)
                }
            },
            confirmButton = { TextButton(onClick = viewModel::guardar) { Text("Guardar") } },
            dismissButton = { TextButton(onClick = viewModel::cerrarFormulario) { Text("Cancelar") } }
        )
    }
    aEliminar?.let { p ->
        AlertDialog(
            onDismissRequest = { aEliminar = null },
            title = { Text("Eliminar producto") },
            text = { Text("¿Eliminar ${p.nombre}?") },
            confirmButton = { TextButton(onClick = { viewModel.eliminar(p); aEliminar = null }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { aEliminar = null }) { Text("Cancelar") } }
        )
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TituloSeccion("Catálogo")
            if (!puedeEditar) Text("Solo el administrador puede modificar el catálogo.", style = MaterialTheme.typography.bodySmall)
            if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 88.dp)) {
                items(estado.productos, key = { it.id }) { p ->
                    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(p.nombre, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("SKU ${p.sku} · Stock ${p.stock}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(Formato.pesos(p.precio), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            }
                            if (puedeEditar) {
                                IconButton(onClick = { viewModel.abrirFormulario(p) }) { Icon(Icons.Default.Edit, contentDescription = "Editar") }
                                IconButton(onClick = { aEliminar = p }) { Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                }
            }
        }
        if (puedeEditar) {
            ExtendedFloatingActionButton(
                onClick = { viewModel.abrirFormulario() },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nuevo producto") },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            )
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}
