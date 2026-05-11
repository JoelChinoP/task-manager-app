package com.example.danuevasplataformas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.danuevasplataformas.ui.components.BotonPrimario
import com.example.danuevasplataformas.ui.components.CampoTexto
import com.example.danuevasplataformas.ui.components.DialogoEditar
import com.example.danuevasplataformas.ui.components.FiltroTareas
import com.example.danuevasplataformas.ui.components.ListaTareas
import com.example.danuevasplataformas.ui.components.SelectorDias
import com.example.danuevasplataformas.ui.components.TarjetaBase
import com.example.danuevasplataformas.ui.lab4.OptimizacionListasScreen
import com.example.danuevasplataformas.ui.navigation.Pantalla

@Composable
fun AppTareas(
    viewModel: TareaViewModel = viewModel(),
    temaOscuro: Boolean,
    onAlternarTema: () -> Unit
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Pantalla.Inicio.ruta
    ) {
        composable(Pantalla.Inicio.ruta) {
            PantallaInicioHabitos(
                viewModel = viewModel,
                temaOscuro = temaOscuro,
                onAlternarTema = onAlternarTema,
                onAbrirLab4 = {
                    navController.navigate(Pantalla.Lab4.ruta)
                },
                onAbrirDetalle = { habitoId ->
                    navController.navigate(Pantalla.Detalle.crearRuta(habitoId))
                }
            )
        }
        composable(Pantalla.Lab4.ruta) {
            OptimizacionListasScreen(
                onVolver = { navController.popBackStack() }
            )
        }
        composable(
            route = Pantalla.Detalle.ruta,
            arguments = listOf(
                navArgument(Pantalla.Detalle.ARG_HABITO_ID) {
                    type = NavType.IntType
                }
            )
        ) { entrada ->
            val habitoId = entrada.arguments?.getInt(Pantalla.Detalle.ARG_HABITO_ID) ?: -1
            PantallaDetalleHabito(
                viewModel = viewModel,
                habitoId = habitoId,
                temaOscuro = temaOscuro,
                onAlternarTema = onAlternarTema,
                onVolver = { navController.popBackStack() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PantallaInicioHabitos(
    viewModel: TareaViewModel,
    temaOscuro: Boolean,
    onAlternarTema: () -> Unit,
    onAbrirLab4: () -> Unit,
    onAbrirDetalle: (Int) -> Unit
) {
    val habitos by viewModel.habitos.collectAsStateWithLifecycle()
    val todosLosHabitos by viewModel.todosLosHabitos.collectAsStateWithLifecycle()
    val filtro by viewModel.filtro.collectAsStateWithLifecycle()
    val diasHistorial by viewModel.diasHistorial.collectAsStateWithLifecycle()

    var texto by remember { mutableStateOf("") }
    var habitoEnEdicion by remember { mutableStateOf<HabitoUi?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Gestor de Habitos",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Seguimiento diario",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onAbrirLab4) {
                        Icon(
                            imageVector = Icons.Filled.List,
                            contentDescription = "Abrir Lab 4"
                        )
                    }
                    IconButton(onClick = onAlternarTema) {
                        Icon(
                            imageVector = if (temaOscuro) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = "Cambiar tema"
                        )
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
                .padding(horizontal = 16.dp)
        ) {
            ResumenHabitos(habitos = todosLosHabitos)

            Spacer(Modifier.height(12.dp))

            CampoTexto(
                valor = texto,
                onValorChange = { texto = it },
                label = "Nuevo habito"
            )
            Spacer(Modifier.height(8.dp))
            BotonPrimario("Agregar habito") {
                viewModel.agregarHabito(texto)
                texto = ""
            }

            Spacer(Modifier.height(16.dp))

            SelectorDias(
                dias = diasHistorial,
                onDiaSeleccionado = viewModel::seleccionarFecha
            )

            Spacer(Modifier.height(12.dp))

            FiltroTareas(
                filtroActual = filtro,
                onFiltroChange = viewModel::establecerFiltro
            )

            Spacer(Modifier.height(12.dp))

            ListaTareas(
                habitos = habitos,
                onToggle = viewModel::cambiarEstado,
                onDetalle = { onAbrirDetalle(it.id) },
                onEditar = { habitoEnEdicion = it },
                onEliminar = viewModel::eliminarHabito,
                modifier = Modifier.weight(1f)
            )
        }
    }

    habitoEnEdicion?.let { habito ->
        DialogoEditar(
            tituloInicial = habito.titulo,
            onConfirmar = { nuevoTitulo ->
                viewModel.editarHabito(habito, nuevoTitulo)
                habitoEnEdicion = null
            },
            onDescartar = { habitoEnEdicion = null }
        )
    }
}

@Composable
private fun ResumenHabitos(habitos: List<HabitoUi>) {
    val total = habitos.size
    val completados = habitos.count { it.completado }
    val progreso = if (total == 0) 0f else completados.toFloat() / total.toFloat()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Progreso del dia",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "$completados de $total habitos completados",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Text(
                    text = "${(progreso * 100).toInt()}%",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progreso },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.18f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PantallaDetalleHabito(
    viewModel: TareaViewModel,
    habitoId: Int,
    temaOscuro: Boolean,
    onAlternarTema: () -> Unit,
    onVolver: () -> Unit
) {
    val habitos by viewModel.todosLosHabitos.collectAsStateWithLifecycle()
    val fechaSeleccionada by viewModel.fechaSeleccionada.collectAsStateWithLifecycle()
    val habito = habitos.firstOrNull { it.id == habitoId }

    var editar by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Detalle del habito",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    IconButton(onClick = onAlternarTema) {
                        Icon(
                            imageVector = if (temaOscuro) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = "Cambiar tema"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        if (habito == null) {
            HabitoNoEncontrado(
                onVolver = onVolver,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                TarjetaDetallePrincipal(
                    habito = habito,
                    fechaSeleccionada = fechaSeleccionada,
                    onToggle = { viewModel.cambiarEstado(habito) }
                )

                TarjetaHistorial(habito = habito)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { editar = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Editar")
                    }
                    OutlinedButton(
                        onClick = {
                            viewModel.eliminarHabito(habito)
                            onVolver()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Eliminar")
                    }
                }
            }
        }
    }

    if (editar && habito != null) {
        DialogoEditar(
            tituloInicial = habito.titulo,
            onConfirmar = { nuevoTitulo ->
                viewModel.editarHabito(habito, nuevoTitulo)
                editar = false
            },
            onDescartar = { editar = false }
        )
    }
}

@Composable
private fun HabitoNoEncontrado(
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "No se encontro el habito",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(12.dp))
        Button(onClick = onVolver) {
            Text("Volver")
        }
    }
}

@Composable
private fun TarjetaDetallePrincipal(
    habito: HabitoUi,
    fechaSeleccionada: String,
    onToggle: () -> Unit
) {
    val colorFondo = if (habito.completado) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }
    val colorContenido = if (habito.completado) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    TarjetaBase(containerColor = colorFondo) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = habito.titulo,
                        style = MaterialTheme.typography.headlineSmall,
                        color = colorContenido,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Fecha seleccionada: $fechaSeleccionada",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorContenido.copy(alpha = 0.78f)
                    )
                    Text(
                        text = "Creado: ${habito.fechaCreacion}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorContenido.copy(alpha = 0.68f)
                    )
                }
                Icon(
                    imageVector = if (habito.completado) {
                        Icons.Default.CheckCircle
                    } else {
                        Icons.Outlined.RadioButtonUnchecked
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (habito.completado) "Completado" else "No completado",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorContenido,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Racha actual: ${habito.racha} dias",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorContenido.copy(alpha = 0.78f)
                    )
                }
                Button(onClick = onToggle) {
                    Text(if (habito.completado) "Desmarcar" else "Completar")
                }
            }
        }
    }
}

@Composable
private fun TarjetaHistorial(habito: HabitoUi) {
    TarjetaBase {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Historial reciente",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                habito.historial.forEach { dia ->
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.small,
                        color = if (dia.completado) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        contentColor = if (dia.completado) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = dia.etiquetaCorta,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (dia.completado) "OK" else "--",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}
