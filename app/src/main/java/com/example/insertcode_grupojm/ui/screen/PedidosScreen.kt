package com.example.insertcode_grupojm.ui.screen

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.insertcode_grupojm.model.Pedido
import com.example.insertcode_grupojm.model.PerfilRol
import com.example.insertcode_grupojm.model.Permiso
import com.example.insertcode_grupojm.model.PrioridadPedido
import com.example.insertcode_grupojm.ui.components.AvisoSinConexion
import com.example.insertcode_grupojm.ui.components.CampoFormulario
import com.example.insertcode_grupojm.ui.components.EfectoMensaje
import com.example.insertcode_grupojm.ui.components.SelectorDesplegable
import com.example.insertcode_grupojm.ui.components.TituloSeccion
import com.example.insertcode_grupojm.util.Formato
import com.example.insertcode_grupojm.viewmodel.FormularioPedido
import com.example.insertcode_grupojm.viewmodel.VentasViewModel

@Composable
fun PedidosScreen(perfil: PerfilRol, viewModel: VentasViewModel) {
    val estado by viewModel.estado.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var pedidoAEliminar by remember { mutableStateOf<Pedido?>(null) }
    LaunchedEffect(Unit) { viewModel.cargar() }
    EfectoMensaje(estado.mensaje, snackbar, viewModel::consumirMensaje)

    estado.formulario?.let { form ->
        FormularioPedidoDialog(form, estado.clientes.map { it.nombre }, estado.productos.map { it.nombre }, viewModel)
    }
    pedidoAEliminar?.let { pedido ->
        AlertDialog(
            onDismissRequest = { pedidoAEliminar = null },
            title = { Text("Eliminar pedido") },
            text = { Text("¿Seguro que quieres eliminar ${pedido.id}? Esta acción no se puede deshacer.") },
            confirmButton = { TextButton(onClick = { viewModel.eliminar(pedido); pedidoAEliminar = null }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { pedidoAEliminar = null }) { Text("Cancelar") } }
        )
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TituloSeccion("Pedidos")
            AvisoSinConexion(estado.sinConexion)
            if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (estado.pedidos.isEmpty() && !estado.cargando) {
                Text("No hay pedidos para mostrar.", style = MaterialTheme.typography.bodyMedium)
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 88.dp)) {
                items(estado.pedidos, key = { it.id }) { pedido ->
                    TarjetaPedido(
                        pedido = pedido,
                        perfil = perfil,
                        onAvanzar = { viewModel.avanzar(pedido, perfil) },
                        onEditar = { viewModel.abrirFormulario(pedido) },
                        onCancelar = { viewModel.cancelar(pedido, perfil) },
                        onEliminar = { pedidoAEliminar = pedido }
                    )
                }
            }
        }
        if (perfil.puede(Permiso.CREAR_PEDIDO)) {
            ExtendedFloatingActionButton(
                onClick = { viewModel.abrirFormulario() },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nuevo pedido") },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            )
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun TarjetaPedido(
    pedido: Pedido,
    perfil: PerfilRol,
    onAvanzar: () -> Unit,
    onEditar: () -> Unit,
    onCancelar: () -> Unit,
    onEliminar: () -> Unit
) {
    val siguiente = perfil.siguienteEstado(pedido.estado)
    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().animateContentSize()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(pedido.id, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(Formato.pesos(pedido.total), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Text(pedido.cliente, style = MaterialTheme.typography.bodyLarge)
            Text("${pedido.cantidad} x ${pedido.producto}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text(pedido.estado.etiqueta) })
                AssistChip(onClick = {}, label = { Text("Prioridad ${pedido.prioridad.etiqueta}") })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                if (siguiente != null) OutlinedButton(onClick = onAvanzar) { Text("Pasar a ${siguiente.etiqueta}") }
                if (perfil.puede(Permiso.EDITAR_PEDIDO) && pedido.estado == com.example.insertcode_grupojm.model.EstadoPedido.PENDIENTE) {
                    TextButton(onClick = onEditar) { Text("Editar") }
                }
                if (perfil.puedeCancelar(pedido.estado)) TextButton(onClick = onCancelar) { Text("Cancelar") }
                if (perfil.puede(Permiso.ELIMINAR_PEDIDO)) TextButton(onClick = onEliminar) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

@Composable
private fun FormularioPedidoDialog(
    form: FormularioPedido,
    clientes: List<String>,
    productos: List<String>,
    viewModel: VentasViewModel
) {
    val editando = form.editandoId != null
    val estado by viewModel.estado.collectAsState()
    AlertDialog(
        onDismissRequest = viewModel::cerrarFormulario,
        title = { Text(if (editando) "Editar ${form.editandoId}" else "Nuevo pedido") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (!editando) {
                    SelectorDesplegable("Cliente", form.cliente, clientes, Icons.Default.Store, form.errorCliente,
                        onElegir = { viewModel.onCliente(estado.clientes[it].nombre) })
                    SelectorDesplegable("Producto", form.producto, productos, Icons.Default.Inventory2, form.errorProducto,
                        onElegir = { viewModel.onProducto(estado.productos[it]) })
                }
                CampoFormulario(form.cantidad, viewModel::onCantidad, "Cantidad", Icons.Default.Numbers, form.errorCantidad, teclado = KeyboardType.Number)
                CampoFormulario(form.precio, viewModel::onPrecio, "Precio unitario", Icons.Default.Payments, form.errorPrecio, teclado = KeyboardType.Decimal, accionIme = ImeAction.Done)
                Text("Prioridad", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PrioridadPedido.entries.forEach { p ->
                        FilterChip(selected = form.prioridad == p, onClick = { viewModel.onPrioridad(p) }, label = { Text(p.etiqueta) })
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = viewModel::guardar) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = viewModel::cerrarFormulario) { Text("Cancelar") } }
    )
}
