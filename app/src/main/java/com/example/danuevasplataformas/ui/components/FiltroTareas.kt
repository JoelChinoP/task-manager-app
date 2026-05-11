package com.example.danuevasplataformas.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.danuevasplataformas.ui.Filtro

@Composable
fun FiltroTareas(
    filtroActual: Filtro,
    onFiltroChange: (Filtro) -> Unit,
    modifier: Modifier = Modifier
) {
    val opciones = listOf(
        Filtro.TODAS to "Todos",
        Filtro.NO_COMPLETADAS to "No completados",
        Filtro.COMPLETADAS to "Completadas"
    )

    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        opciones.forEachIndexed { index, (filtro, etiqueta) ->
            SegmentedButton(
                selected = filtroActual == filtro,
                onClick = { onFiltroChange(filtro) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = opciones.size
                )
            ) {
                Text(etiqueta)
            }
        }
    }
}
