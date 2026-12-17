package com.example.insertcode_grupojm.ui.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pin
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.insertcode_grupojm.ui.components.BannerMensaje
import com.example.insertcode_grupojm.ui.components.BotonPrincipal
import com.example.insertcode_grupojm.ui.components.CampoFormulario
import com.example.insertcode_grupojm.viewmodel.PasoRecuperacion
import com.example.insertcode_grupojm.viewmodel.RecuperarClaveViewModel

@Composable
fun RecuperarClaveScreen(viewModel: RecuperarClaveViewModel, onVolver: () -> Unit) {
    val estado by viewModel.estado.collectAsState()

    Column(modifier = Modifier.fillMaxSize().imePadding()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
            IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
            Text("Recuperar contraseña", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }

        // Transición animada entre los 3 pasos
        AnimatedContent(
            targetState = estado.paso,
            transitionSpec = { (slideInHorizontally { it / 4 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 4 } + fadeOut()) },
            modifier = Modifier.weight(1f).fillMaxWidth(),
            label = "pasosRecuperacion"
        ) { paso ->
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                when (paso) {
                    PasoRecuperacion.CORREO -> {
                        Text("Escribe el correo de tu cuenta y te generaremos un código de 6 dígitos.", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 16.dp))
                        CampoFormulario(
                            valor = estado.correo, onCambio = viewModel::onCorreoChange, etiqueta = "Correo electrónico",
                            icono = Icons.Default.Email, error = estado.errorCorreo, teclado = KeyboardType.Email
                        )
                    }
                    PasoRecuperacion.CODIGO -> {
                        Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                            Column(Modifier.padding(12.dp)) {
                                Text("Código de demostración", style = MaterialTheme.typography.labelMedium)
                                Text(estado.codigoDemo, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                Text("En un sistema real este código llegaría a tu correo.", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        CampoFormulario(
                            valor = estado.codigo, onCambio = viewModel::onCodigoChange, etiqueta = "Código de 6 dígitos",
                            icono = Icons.Default.Pin, error = estado.errorCodigo, teclado = KeyboardType.NumberPassword
                        )
                        CampoFormulario(
                            valor = estado.nueva, onCambio = viewModel::onNuevaChange, etiqueta = "Nueva contraseña",
                            icono = Icons.Default.Lock, error = estado.errorNueva, esClave = true
                        )
                        CampoFormulario(
                            valor = estado.confirmar, onCambio = viewModel::onConfirmarChange, etiqueta = "Repite la nueva contraseña",
                            icono = Icons.Default.Lock, error = estado.errorConfirmar, esClave = true
                        )
                    }
                    PasoRecuperacion.LISTO -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(top = 32.dp)) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(bottom = 12.dp))
                            Text("¡Contraseña actualizada!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Ya puedes iniciar sesión con tu nueva contraseña.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        Surface(tonalElevation = 6.dp, shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
                BannerMensaje(estado.mensaje)
                when (estado.paso) {
                    PasoRecuperacion.CORREO -> BotonPrincipal("Enviar código", viewModel::solicitarCodigo, cargando = estado.cargando)
                    PasoRecuperacion.CODIGO -> BotonPrincipal("Cambiar contraseña", viewModel::restablecer, cargando = estado.cargando)
                    PasoRecuperacion.LISTO -> BotonPrincipal("Volver a iniciar sesión", onVolver)
                }
            }
        }
    }
}
