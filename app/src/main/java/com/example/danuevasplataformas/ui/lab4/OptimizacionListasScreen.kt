package com.example.danuevasplataformas.ui.lab4

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Immutable
data class UsuarioDemo(
    val id: Int,
    val nombre: String
)

private enum class FaseLab4(
    val etiqueta: String,
    val titulo: String,
    val resumen: String
) {
    Fase0(
        etiqueta = "F0",
        titulo = "Anti-patron",
        resumen = "Lista nueva sin key: sirve como punto de partida para comparar."
    ),
    Fase1(
        etiqueta = "F1",
        titulo = "Keys estables",
        resumen = "Cada item conserva identidad propia con key = id."
    ),
    Fase2(
        etiqueta = "F2",
        titulo = "Estado por item",
        resumen = "La expansion vive dentro de cada fila y no en toda la lista."
    ),
    Fase3(
        etiqueta = "F3",
        titulo = "SnapshotStateList",
        resumen = "La lista observable notifica mutaciones controladas."
    ),
    Fase4(
        etiqueta = "F4",
        titulo = "Modifier recordado",
        resumen = "El modifier compartido no se recrea en cada recomposicion."
    ),
    Fase5(
        etiqueta = "F5",
        titulo = "Version final",
        resumen = "Combina keys, estado granular, lista observable y calculo derivado."
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptimizacionListasScreen(
    onVolver: () -> Unit
) {
    var faseSeleccionada by remember { mutableStateOf(FaseLab4.Fase5) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Lab 4",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Recomposicion eficiente",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SelectorFases(
                faseSeleccionada = faseSeleccionada,
                onFaseSeleccionada = { faseSeleccionada = it }
            )

            ResumenFase(fase = faseSeleccionada)

            Box(modifier = Modifier.weight(1f)) {
                when (faseSeleccionada) {
                    FaseLab4.Fase0 -> Fase0AntiPatronScreen()
                    FaseLab4.Fase1 -> Fase1KeysScreen()
                    FaseLab4.Fase2 -> Fase2EstadoPorItemScreen()
                    FaseLab4.Fase3 -> Fase3SnapshotStateListScreen()
                    FaseLab4.Fase4 -> Fase4ModifierOptimizadoScreen()
                    FaseLab4.Fase5 -> Fase5FinalOptimizadaScreen()
                }
            }
        }
    }
}

@Composable
private fun SelectorFases(
    faseSeleccionada: FaseLab4,
    onFaseSeleccionada: (FaseLab4) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        FaseLab4.entries.forEach { fase ->
            FilterChip(
                selected = fase == faseSeleccionada,
                onClick = { onFaseSeleccionada(fase) },
                label = { Text(fase.etiqueta) }
            )
        }
    }
}

@Composable
private fun ResumenFase(fase: FaseLab4) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = fase.titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = fase.resumen,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun Fase0AntiPatronScreen() {
    var usuarios by remember {
        mutableStateOf(List(1000) { UsuarioDemo(it, "Usuario $it") })
    }

    ListaDemoContenedor(
        total = usuarios.size,
        onAgregar = {
            usuarios = usuarios + UsuarioDemo(usuarios.size, "Nuevo Usuario ${usuarios.size}")
        }
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(usuarios) { usuario ->
                FilaUsuarioTexto(
                    usuario = usuario,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { }
                        .padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun Fase1KeysScreen() {
    var usuarios by remember {
        mutableStateOf(List(1000) { UsuarioDemo(it, "Usuario $it") })
    }

    ListaDemoContenedor(
        total = usuarios.size,
        onAgregar = {
            usuarios = usuarios + UsuarioDemo(usuarios.size, "Nuevo Usuario ${usuarios.size}")
        }
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(
                items = usuarios,
                key = { it.id }
            ) { usuario ->
                FilaUsuarioTexto(
                    usuario = usuario,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { }
                        .padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun Fase2EstadoPorItemScreen() {
    var usuarios by remember {
        mutableStateOf(List(1000) { UsuarioDemo(it, "Usuario $it") })
    }

    ListaDemoContenedor(
        total = usuarios.size,
        onAgregar = {
            usuarios = usuarios + UsuarioDemo(usuarios.size, "Nuevo Usuario ${usuarios.size}")
        }
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(
                items = usuarios,
                key = { it.id }
            ) { usuario ->
                FilaUsuarioExpandible(
                    usuario = usuario,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun Fase3SnapshotStateListScreen() {
    val usuarios = rememberUsuariosDemo()

    ListaDemoContenedor(
        total = usuarios.size,
        onAgregar = {
            usuarios.add(UsuarioDemo(usuarios.size, "Nuevo Usuario ${usuarios.size}"))
        }
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(
                items = usuarios,
                key = { it.id }
            ) { usuario ->
                FilaUsuarioExpandible(
                    usuario = usuario,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun Fase4ModifierOptimizadoScreen() {
    val usuarios = rememberUsuariosDemo()
    val itemModifier = remember {
        Modifier
            .fillMaxWidth()
            .padding(16.dp)
    }

    ListaDemoContenedor(
        total = usuarios.size,
        onAgregar = {
            usuarios.add(UsuarioDemo(usuarios.size, "Nuevo Usuario ${usuarios.size}"))
        }
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(
                items = usuarios,
                key = { it.id }
            ) { usuario ->
                FilaUsuarioExpandible(usuario = usuario, modifier = itemModifier)
            }
        }
    }
}

@Composable
private fun Fase5FinalOptimizadaScreen() {
    val usuarios = rememberUsuariosDemo()
    val totalUsuarios by remember {
        derivedStateOf { usuarios.size }
    }
    val itemModifier = remember {
        Modifier
            .fillMaxWidth()
            .padding(16.dp)
    }

    ListaDemoContenedor(
        total = totalUsuarios,
        onAgregar = {
            usuarios.add(UsuarioDemo(usuarios.size, "Nuevo Usuario ${usuarios.size}"))
        }
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(
                items = usuarios,
                key = { it.id },
                contentType = { "usuario_demo" }
            ) { usuario ->
                FilaUsuarioExpandible(usuario = usuario, modifier = itemModifier)
            }
        }
    }
}

@Composable
private fun rememberUsuariosDemo(): SnapshotStateList<UsuarioDemo> {
    return remember {
        mutableStateListOf<UsuarioDemo>().apply {
            addAll(List(1000) { UsuarioDemo(it, "Usuario $it") })
        }
    }
}

@Composable
private fun ListaDemoContenedor(
    total: Int,
    onAgregar: () -> Unit,
    contenido: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$total usuarios",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Button(onClick = onAgregar) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text("Agregar")
            }
        }
        Spacer(Modifier.height(8.dp))
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            contenido()
        }
    }
}

@Composable
private fun FilaUsuarioTexto(
    usuario: UsuarioDemo,
    modifier: Modifier = Modifier
) {
    Text(
        text = usuario.nombre,
        modifier = modifier,
        style = MaterialTheme.typography.bodyLarge
    )
}

@Composable
private fun FilaUsuarioExpandible(
    usuario: UsuarioDemo,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.clickable { expandido = !expandido }
    ) {
        Text(
            text = usuario.nombre,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
        if (expandido) {
            Text(
                text = "Detalle del usuario ${usuario.id}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
