package com.example.danuevasplataformas.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.danuevasplataformas.data.Habito
import com.example.danuevasplataformas.data.HabitoDatabase
import com.example.danuevasplataformas.data.HistorialHabito
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Tipos de filtro disponibles para los habitos del dia seleccionado. */
enum class Filtro { TODAS, NO_COMPLETADAS, COMPLETADAS }

data class DiaUi(
    val fecha: String,
    val etiqueta: String,
    val etiquetaCorta: String,
    val seleccionado: Boolean = false
)

data class EstadoDiaUi(
    val fecha: String,
    val etiquetaCorta: String,
    val completado: Boolean
)

data class HabitoUi(
    val id: Int,
    val titulo: String,
    val fechaCreacion: String,
    val completado: Boolean,
    val racha: Int,
    val historial: List<EstadoDiaUi>
)

private object FechasHabito {
    private const val FORMATO_FECHA = "yyyy-MM-dd"

    private fun formatoFecha() = SimpleDateFormat(FORMATO_FECHA, Locale.US)
    private fun formatoEtiqueta() = SimpleDateFormat("dd/MM", Locale.US)
    private fun formatoEtiquetaCorta() = SimpleDateFormat("dd", Locale.US)

    fun hoy(): String = formatoFecha().format(Calendar.getInstance().time)

    fun ultimosDias(cantidad: Int): List<DiaUi> {
        return (0 until cantidad).map { distancia ->
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, -distancia)
            val fecha = formatoFecha().format(calendar.time)
            DiaUi(
                fecha = fecha,
                etiqueta = etiquetaPara(calendar),
                etiquetaCorta = formatoEtiquetaCorta().format(calendar.time)
            )
        }.reversed()
    }

    fun restarDias(fecha: String, dias: Int): String {
        val calendar = Calendar.getInstance()
        formatoFecha().parse(fecha)?.let { calendar.time = it }
        calendar.add(Calendar.DAY_OF_YEAR, -dias)
        return formatoFecha().format(calendar.time)
    }

    fun calcularRacha(fechasCompletadas: Set<String>, fechaBase: String): Int {
        var fechaActual = fechaBase
        var total = 0
        while (fechasCompletadas.contains(fechaActual)) {
            total++
            fechaActual = restarDias(fechaActual, 1)
        }
        return total
    }

    private fun etiquetaPara(calendar: Calendar): String {
        val fecha = formatoFecha().format(calendar.time)
        val hoy = hoy()
        return when (fecha) {
            hoy -> "Hoy"
            restarDias(hoy, 1) -> "Ayer"
            else -> formatoEtiqueta().format(calendar.time)
        }
    }
}

/**
 * ViewModel: combina Room, filtro y fecha seleccionada para mostrar habitos.
 */
class TareaViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = HabitoDatabase.getDatabase(application).habitoDao()

    private val _filtro = MutableStateFlow(Filtro.TODAS)
    val filtro: StateFlow<Filtro> = _filtro.asStateFlow()

    private val _fechaSeleccionada = MutableStateFlow(FechasHabito.hoy())
    val fechaSeleccionada: StateFlow<String> = _fechaSeleccionada.asStateFlow()

    private val _temaOscuro = MutableStateFlow(false)
    val temaOscuro: StateFlow<Boolean> = _temaOscuro.asStateFlow()

    val diasHistorial: StateFlow<List<DiaUi>> = _fechaSeleccionada.map { seleccionada ->
        FechasHabito.ultimosDias(7).map { dia ->
            dia.copy(seleccionado = dia.fecha == seleccionada)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FechasHabito.ultimosDias(7).map { dia ->
            dia.copy(seleccionado = dia.fecha == _fechaSeleccionada.value)
        }
    )

    val todosLosHabitos: StateFlow<List<HabitoUi>> = combine(
        dao.observarHabitos(),
        dao.observarHistorial(),
        _fechaSeleccionada
    ) { habitos, historial, fechaSeleccionada ->
        val historialPorHabito = historial.groupBy { it.habitoId }
        habitos.map { habito ->
            val registros = historialPorHabito[habito.id].orEmpty()
            val fechasCompletadas = registros
                .filter { it.completado }
                .map { it.fecha }
                .toSet()
            val completado = fechasCompletadas.contains(fechaSeleccionada)

            HabitoUi(
                id = habito.id,
                titulo = habito.titulo,
                fechaCreacion = habito.fechaCreacion,
                completado = completado,
                racha = FechasHabito.calcularRacha(fechasCompletadas, fechaSeleccionada),
                historial = FechasHabito.ultimosDias(7).map { dia ->
                    EstadoDiaUi(
                        fecha = dia.fecha,
                        etiquetaCorta = dia.etiquetaCorta,
                        completado = fechasCompletadas.contains(dia.fecha)
                    )
                }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val habitos: StateFlow<List<HabitoUi>> = combine(
        todosLosHabitos,
        _filtro
    ) { habitos, filtro ->
        habitos.filter { habito ->
            when (filtro) {
                Filtro.TODAS -> true
                Filtro.NO_COMPLETADAS -> !habito.completado
                Filtro.COMPLETADAS -> habito.completado
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun agregarHabito(titulo: String) {
        if (titulo.isBlank()) return
        viewModelScope.launch {
            dao.insertar(
                Habito(
                    titulo = titulo.trim(),
                    fechaCreacion = FechasHabito.hoy()
                )
            )
        }
    }

    fun cambiarEstado(habito: HabitoUi) {
        viewModelScope.launch {
            dao.guardarEstado(
                HistorialHabito(
                    habitoId = habito.id,
                    fecha = _fechaSeleccionada.value,
                    completado = !habito.completado
                )
            )
        }
    }

    fun editarHabito(habito: HabitoUi, nuevoTitulo: String) {
        if (nuevoTitulo.isBlank()) return
        viewModelScope.launch {
            dao.actualizarTitulo(habito.id, nuevoTitulo.trim())
        }
    }

    fun eliminarHabito(habito: HabitoUi) {
        viewModelScope.launch {
            dao.eliminar(habito.id)
        }
    }

    fun seleccionarFecha(fecha: String) {
        _fechaSeleccionada.value = fecha
    }

    fun establecerFiltro(nuevo: Filtro) {
        _filtro.value = nuevo
    }

    fun alternarTema() {
        _temaOscuro.value = !_temaOscuro.value
    }
}
