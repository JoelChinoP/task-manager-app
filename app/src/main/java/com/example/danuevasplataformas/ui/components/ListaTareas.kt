package com.example.danuevasplataformas.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.danuevasplataformas.ui.HabitoUi

@Composable
fun ListaTareas(
    habitos: List<HabitoUi>,
    onToggle: (HabitoUi) -> Unit,
    onDetalle: (HabitoUi) -> Unit,
    onEditar: (HabitoUi) -> Unit,
    onEliminar: (HabitoUi) -> Unit,
    modifier: Modifier = Modifier
) {
    if (habitos.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No hay habitos para mostrar",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items(items = habitos, key = { it.id }) { habito ->
                ItemTarea(
                    habito = habito,
                    onToggle = { onToggle(habito) },
                    onDetalle = { onDetalle(habito) },
                    onEditar = { onEditar(habito) },
                    onEliminar = { onEliminar(habito) }
                )
            }
        }
    }
}
