package com.example.insertcode_grupojm.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.insertcode_grupojm.R
import com.example.insertcode_grupojm.model.Usuario
import com.example.insertcode_grupojm.ui.components.BannerMensaje
import com.example.insertcode_grupojm.ui.components.BotonPrincipal
import com.example.insertcode_grupojm.ui.components.CampoFormulario
import com.example.insertcode_grupojm.ui.components.SelectorCuentaGoogleDialog
import com.example.insertcode_grupojm.ui.utils.GoogleAuthHelper
import com.example.insertcode_grupojm.viewmodel.LoginViewModel
import kotlinx.coroutines.launch

private const val GOOGLE_SERVER_CLIENT_ID =
    "301636417833-nn5kif3k8903e0upd8anp5d682j3k898.apps.googleusercontent.com"

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onExito: (Usuario) -> Unit,
    onRegistro: () -> Unit,
    onRecuperar: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()
    var mostrarSelector by remember { mutableStateOf(false) }
    var mostrarServidor by remember { mutableStateOf(false) }
    var aparece by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { aparece = true }

    if (mostrarSelector) {
        SelectorCuentaGoogleDialog(
            onConfirmar = { correo ->
                mostrarSelector = false
                viewModel.iniciarConGoogle(correo, correo.substringBefore("@"), onExito)
            },
            onCancelar = { mostrarSelector = false }
        )
    }
    if (mostrarServidor) {
        DialogoServidor(
            hostActual = estado.host,
            onGuardar = { viewModel.guardarHost(it); mostrarServidor = false },
            onCerrar = { mostrarServidor = false }
        )
    }

    // Estructura clave: zona con scroll arriba + barra FIJA abajo con el botón principal.
    // Así el botón "Iniciar sesión" siempre está visible, aunque aparezca el teclado.
    Column(modifier = Modifier.fillMaxSize().imePadding()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedVisibility(visible = aparece, enter = fadeIn() + scaleIn(initialScale = 0.6f)) {
                Icon(
                    painter = painterResource(R.drawable.ic_logo_guardian),
                    contentDescription = "Logo InsertCode",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(84.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            AnimatedVisibility(visible = aparece, enter = fadeIn() + slideInVertically { it / 2 }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("InsertCode Ventas", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("Ventas y distribución móvil", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(24.dp))

            CampoFormulario(
                valor = estado.correo, onCambio = viewModel::onCorreoChange, etiqueta = "Correo electrónico",
                icono = Icons.Default.Email, error = estado.errorCorreo, teclado = KeyboardType.Email
            )
            CampoFormulario(
                valor = estado.clave, onCambio = viewModel::onClaveChange, etiqueta = "Contraseña",
                icono = Icons.Default.Lock, error = estado.errorClave, esClave = true,
                accionIme = ImeAction.Done, onHecho = { viewModel.iniciarSesion(onExito) }
            )
            TextButton(onClick = onRecuperar, modifier = Modifier.align(Alignment.End)) { Text("¿Olvidaste tu contraseña?") }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                HorizontalDivider(modifier = Modifier.weight(1f))
                Text("  o continúa con  ", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                HorizontalDivider(modifier = Modifier.weight(1f))
            }

            // Botón de Google: intenta el selector oficial; si no está disponible, abre el selector propio.
            OutlinedButton(
                onClick = {
                    scope.launch {
                        GoogleAuthHelper(contexto).signInWithGoogle(
                            serverClientId = GOOGLE_SERVER_CLIENT_ID,
                            onSuccess = { _, email -> viewModel.iniciarConGoogle(email, email.substringBefore("@"), onExito) },
                            onError = { mostrarSelector = true }
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Default.AccountCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Continuar con Google", fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("¿No tienes cuenta?", style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = onRegistro) { Text("Crear cuenta", fontWeight = FontWeight.Bold) }
            }
            TextButton(onClick = { mostrarServidor = true }) {
                Icon(Icons.Default.Dns, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Servidor: ${estado.host}", style = MaterialTheme.typography.labelMedium)
            }
        }

        // Barra inferior fija
        Surface(tonalElevation = 6.dp, shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
                BannerMensaje(estado.mensaje)
                BotonPrincipal(texto = "Iniciar sesión", onClick = { viewModel.iniciarSesion(onExito) }, cargando = estado.cargando)
            }
        }
    }
}

@Composable
private fun DialogoServidor(hostActual: String, onGuardar: (String) -> Unit, onCerrar: () -> Unit) {
    var host by remember { mutableStateOf(hostActual) }
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Servidor de microservicios") },
        text = {
            Column {
                Text(
                    "Emulador: 10.0.2.2. Celular real: la IP de tu computador en la red WiFi (ej: 192.168.1.20).",
                    style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Start,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                CampoFormulario(valor = host, onCambio = { host = it }, etiqueta = "IP del servidor", icono = Icons.Default.Dns, error = null, teclado = KeyboardType.Uri)
            }
        },
        confirmButton = { TextButton(onClick = { onGuardar(host) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}
