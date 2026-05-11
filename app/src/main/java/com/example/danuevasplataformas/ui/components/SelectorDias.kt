package com.example.danuevasplataformas.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.danuevasplataformas.ui.DiaUi

@Composable
fun SelectorDias(
    dias: List<DiaUi>,
    onDiaSeleccionado: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        dias.forEach { dia ->
            FilterChip(
                selected = dia.seleccionado,
                onClick = { onDiaSeleccionado(dia.fecha) },
                label = { Text(dia.etiqueta) }
            )
        }
    }
}
