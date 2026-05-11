package com.example.danuevasplataformas.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Dialogo reutilizable para editar el nombre de un habito.
 */
@Composable
fun DialogoEditar(
    tituloInicial: String,
    onConfirmar: (String) -> Unit,
    onDescartar: () -> Unit
) {
    var texto by remember { mutableStateOf(tituloInicial) }

    AlertDialog(
        onDismissRequest = onDescartar,
        title = { Text("Editar habito") },
        text = {
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it },
                label = { Text("Nombre") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirmar(texto) }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDescartar) {
                Text("Cancelar")
            }
        }
    )
}
