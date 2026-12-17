package com.example.insertcode_grupojm.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.insertcode_grupojm.model.PerfilRol
import com.example.insertcode_grupojm.model.Permiso
import com.example.insertcode_grupojm.model.Usuario
import com.example.insertcode_grupojm.ui.components.BotonPrincipal
import com.example.insertcode_grupojm.ui.components.CampoFormulario
import com.example.insertcode_grupojm.ui.components.EfectoMensaje
import com.example.insertcode_grupojm.ui.components.FilaEtiquetaValor
import com.example.insertcode_grupojm.ui.components.ImagenInteligente
import com.example.insertcode_grupojm.viewmodel.PerfilViewModel

@Composable
fun PerfilScreen(
    usuario: Usuario,
    viewModel: PerfilViewModel,
    onPerfilActualizado: (Usuario) -> Unit,
    onUsuarios: () -> Unit,
    onPosts: () -> Unit,
    onModuloIntegral: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()
    val perfil = remember(usuario.rol) { PerfilRol.de(usuario.rol) }
    val contexto = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(usuario.id) { viewModel.cargarDesde(usuario) }
    EfectoMensaje(estado.mensaje, snackbar, viewModel::consumirMensaje)

    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> viewModel.onImagenSeleccionada(uri) }
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok -> viewModel.onFotoCapturada(ok) }
    val lanzarCamara = {
        try {
            camara.launch(viewModel.crearUriParaCamara(contexto))
        } catch (e: Exception) {
            viewModel.mostrarMensaje("No se pudo abrir la cámara")
        }
    }
    val permisoCamara = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) lanzarCamara() else viewModel.mostrarMensaje("Permiso de cámara denegado")
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ImagenInteligente(imagenUri = estado.imagenUri, tamano = 110.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { galeria.launch("image/*") }) {
                    Icon(Icons.Default.Image, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Galería")
                }
                Button(onClick = {
                    val permitido = ContextCompat.checkSelfPermission(contexto, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                    if (permitido) lanzarCamara() else permisoCamara.launch(Manifest.permission.CAMERA)
                }) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Cámara")
                }
            }

            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Sesión activa", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    FilaEtiquetaValor("Correo", usuario.email)
                    FilaEtiquetaValor("Rol", usuario.rol.etiqueta)
                    Text(perfil.descripcion, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Modificación del perfil (formulario con validaciones en el ViewModel)
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Editar perfil", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    CampoFormulario(estado.nombre, viewModel::onNombreChange, "Nombre", Icons.Default.Person, estado.errorNombre)
                    CampoFormulario(estado.telefono, viewModel::onTelefonoChange, "Teléfono (opcional)", Icons.Default.Phone, estado.errorTelefono, teclado = KeyboardType.Phone)
                    BotonPrincipal("Guardar cambios", { viewModel.guardar(onPerfilActualizado) }, cargando = estado.guardando)
                }
            }

            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Permisos de tu rol", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Permiso.entries.forEach { p ->
                        val activo = perfil.puede(p)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(p.name.lowercase().replace('_', ' '), style = MaterialTheme.typography.bodySmall)
                            Text(if (activo) "✓ Activo" else "—", style = MaterialTheme.typography.labelSmall,
                                color = if (activo) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            }

            if (perfil.puede(Permiso.GESTIONAR_USUARIOS)) {
                OutlinedButton(onClick = onUsuarios, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.ManageAccounts, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Gestionar usuarios y roles")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onPosts, modifier = Modifier.weight(1f)) { Text("API REST (Posts)") }
                TextButton(onClick = onModuloIntegral, modifier = Modifier.weight(1f)) { Text("Módulo Room") }
            }

            Button(
                onClick = onCerrarSesion,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Cerrar sesión", fontWeight = FontWeight.Bold)
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}
