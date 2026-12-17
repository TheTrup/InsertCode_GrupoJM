package com.example.insertcode_grupojm.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.insertcode_grupojm.util.Validadores

// Plan B del botón de Google: si el selector oficial de Google no está disponible en el
// dispositivo (sin Play Services o sin configurar), la persona elige/escribe su cuenta aquí.
@Composable
fun SelectorCuentaGoogleDialog(
    onConfirmar: (String) -> Unit,
    onCancelar: () -> Unit
) {
    var correo by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Elige tu cuenta de Google") },
        text = {
            Column {
                Text(
                    "No se pudo abrir el selector de Google en este dispositivo. Escribe tu cuenta para continuar.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                CampoFormulario(
                    valor = correo,
                    onCambio = { correo = it; error = null },
                    etiqueta = "Cuenta de Google",
                    icono = Icons.Default.Email,
                    error = error,
                    teclado = androidx.compose.ui.text.input.KeyboardType.Email
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val e = Validadores.correo(correo)
                if (e != null) error = e else onConfirmar(correo.trim())
            }) { Text("Continuar") }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}
