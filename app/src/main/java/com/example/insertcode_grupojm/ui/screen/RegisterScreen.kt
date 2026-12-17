package com.example.insertcode_grupojm.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.insertcode_grupojm.model.Usuario
import com.example.insertcode_grupojm.ui.components.BannerMensaje
import com.example.insertcode_grupojm.ui.components.BotonPrincipal
import com.example.insertcode_grupojm.ui.components.CampoFormulario
import com.example.insertcode_grupojm.viewmodel.RegisterViewModel

// Crear cuenta: SOLO correo y contraseña escrita dos veces.
@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onExito: (Usuario) -> Unit,
    onVolver: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()

    Column(modifier = Modifier.fillMaxSize().imePadding()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
                Text("Crear cuenta", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Text(
                "Solo necesitamos tu correo y una contraseña.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            CampoFormulario(
                valor = estado.correo, onCambio = viewModel::onCorreoChange, etiqueta = "Correo electrónico",
                icono = Icons.Default.Email, error = estado.errorCorreo, teclado = KeyboardType.Email
            )
            CampoFormulario(
                valor = estado.clave, onCambio = viewModel::onClaveChange, etiqueta = "Contraseña",
                icono = Icons.Default.Lock, error = estado.errorClave, esClave = true
            )
            CampoFormulario(
                valor = estado.confirmarClave, onCambio = viewModel::onConfirmarChange, etiqueta = "Repite la contraseña",
                icono = Icons.Default.LockReset, error = estado.errorConfirmar, esClave = true,
                accionIme = ImeAction.Done, onHecho = { viewModel.registrar(onExito) }
            )
        }

        Surface(tonalElevation = 6.dp, shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
                BannerMensaje(estado.mensaje)
                BotonPrincipal(texto = "Crear cuenta", onClick = { viewModel.registrar(onExito) }, cargando = estado.cargando)
            }
        }
    }
}
