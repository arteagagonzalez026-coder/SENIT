package com.example.cenit.presentation.progreso

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cenit.data.local.dao.RegistroConSituacion
import com.example.cenit.data.local.entity.DiaSeguimientoEntity
import com.example.cenit.domain.repository.DiaSeguimientoRepository
import com.example.cenit.domain.repository.RegistroDiarioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

data class DiaProgreso(
    val fecha: LocalDate,
    val etiqueta: String,
    val positivos: Int,
    val otros: Int,
    val emojiAnimo: String?,
    val esHoy: Boolean
)

data class CategoriaFrecuente(
    val categoria: String,
    val total: Int,
    val positiva: Boolean
)

data class EventoReciente(
    val descripcion: String,
    val momento: String,
    val positivo: Boolean
)

data class ProgresoUiState(
    val cargando: Boolean = true,
    val dias: List<DiaProgreso> = emptyList(),
    val maxEventosDia: Int = 0,
    val totalEventos: Int = 0,
    val porcentajePositivos: Int = 0,
    val promedioSueno: Float? = null,
    val categorias: List<CategoriaFrecuente> = emptyList(),
    val insight: String = "",
    val recientes: List<EventoReciente> = emptyList()
)

@HiltViewModel
class ProgresoViewModel @Inject constructor(
    registroDiarioRepository: RegistroDiarioRepository,
    diaSeguimientoRepository: DiaSeguimientoRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val perfilId: Long = checkNotNull(savedStateHandle["perfilId"])
    private val zona: ZoneId = ZoneId.systemDefault()
    private val hoy: LocalDate = LocalDate.now()

    // Los últimos 7 días, del más antiguo al de hoy.
    private val fechas: List<LocalDate> = (6 downTo 0).map { hoy.minusDays(it.toLong()) }

    private fun LocalDate.aMillis(): Long = atStartOfDay(zona).toInstant().toEpochMilli()

    val uiState: StateFlow<ProgresoUiState> = combine(
        registroDiarioRepository.observarRegistrosEnRango(
            perfilId, fechas.first().aMillis(), fechas.last().aMillis()
        ),
        diaSeguimientoRepository.observarEnRango(
            perfilId, fechas.first().aMillis(), fechas.last().aMillis()
        )
    ) { registros, diasSeguimiento ->
        construirEstado(registros, diasSeguimiento)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProgresoUiState())

    private fun construirEstado(
        registros: List<RegistroConSituacion>,
        diasSeguimiento: List<DiaSeguimientoEntity>
    ): ProgresoUiState {
        val registrosPorFecha = registros.groupBy { it.registro.fecha }
        val seguimientoPorFecha = diasSeguimiento.associateBy { it.fecha }

        val dias = fechas.map { fecha ->
            val millis = fecha.aMillis()
            val delDia = registrosPorFecha[millis].orEmpty()
            val positivos = delDia.count { it.situacion.categoria == CATEGORIA_POSITIVA }
            DiaProgreso(
                fecha = fecha,
                etiqueta = etiquetaDe(fecha),
                positivos = positivos,
                otros = delDia.size - positivos,
                emojiAnimo = seguimientoPorFecha[millis]?.estadoAnimo?.let { emojiDe(it) },
                esHoy = fecha == hoy
            )
        }

        val total = registros.size
        val positivos = registros.count { it.situacion.categoria == CATEGORIA_POSITIVA }

        val categorias = registros
            .groupBy { it.situacion.categoria }
            .map { (categoria, lista) ->
                CategoriaFrecuente(categoria, lista.size, categoria == CATEGORIA_POSITIVA)
            }
            .sortedByDescending { it.total }
            .take(4)

        val formato = DateTimeFormatter.ofPattern("dd/MM HH:mm")
        val recientes = registros
            .sortedByDescending { it.registro.hora }
            .take(5)
            .map {
                EventoReciente(
                    descripcion = it.situacion.descripcion,
                    momento = Instant.ofEpochMilli(it.registro.hora).atZone(zona).format(formato),
                    positivo = it.situacion.categoria == CATEGORIA_POSITIVA
                )
            }

        return ProgresoUiState(
            cargando = false,
            dias = dias,
            maxEventosDia = dias.maxOfOrNull { it.positivos + it.otros } ?: 0,
            totalEventos = total,
            porcentajePositivos = if (total == 0) 0 else positivos * 100 / total,
            promedioSueno = if (diasSeguimiento.isEmpty()) null
            else diasSeguimiento.map { it.horasSueno }.average().toFloat(),
            categorias = categorias,
            insight = generarInsight(registros),
            recientes = recientes
        )
    }

    private fun generarInsight(registros: List<RegistroConSituacion>): String {
        if (registros.size < MINIMO_EVENTOS_PARA_PATRON) {
            return "Registra al menos $MINIMO_EVENTOS_PARA_PATRON eventos para empezar a ver patrones."
        }

        val horaMasFrecuente = registros
            .groupBy { Instant.ofEpochMilli(it.registro.hora).atZone(zona).hour }
            .maxByOrNull { it.value.size }

        val categoriaMasFrecuente = registros
            .filter { it.situacion.categoria != CATEGORIA_POSITIVA }
            .groupBy { it.situacion.categoria }
            .maxByOrNull { it.value.size }

        val partes = mutableListOf<String>()

        if (horaMasFrecuente != null && horaMasFrecuente.value.size >= 2) {
            val hora = horaMasFrecuente.key
            partes += "Varios eventos se concentran entre las %02d:00 y las %02d:00.".format(hora, (hora + 1) % 24)
        }
        if (categoriaMasFrecuente != null) {
            partes += "Entre los eventos no positivos, el más frecuente fue la categoría \"${categoriaMasFrecuente.key}\"."
        }

        return if (partes.isEmpty()) "Aún no se ven patrones claros en estos días." else partes.joinToString(" ")
    }

    private fun etiquetaDe(fecha: LocalDate): String =
        fecha.dayOfWeek
            .getDisplayName(TextStyle.SHORT, Locale("es", "ES"))
            .take(3)
            .replaceFirstChar { it.uppercase() }

    private fun emojiDe(estado: String): String = when (estado) {
        "Bajo" -> "😔"
        "Meh" -> "😕"
        "Bien" -> "🙂"
        "Zen" -> "🤩"
        "Top" -> "🔥"
        else -> "🙂"
    }

    private companion object {
        const val CATEGORIA_POSITIVA = "Positivo"
        const val MINIMO_EVENTOS_PARA_PATRON = 3
    }
}
