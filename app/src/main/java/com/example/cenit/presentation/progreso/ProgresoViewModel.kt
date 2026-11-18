package com.example.cenit.presentation.progreso

import android.content.Context
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cenit.data.local.dao.RegistroConSituacion
import com.example.cenit.data.local.entity.DiaSeguimientoEntity
import com.example.cenit.domain.repository.DiaSeguimientoRepository
import com.example.cenit.domain.repository.PerfilRepository
import com.example.cenit.domain.repository.RegistroDiarioRepository
import com.example.cenit.pdf.ResumenSemanalPdf
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import javax.inject.Inject

data class DiaProgreso(
    val fecha: LocalDate,
    val etiqueta: String,
    val positivos: Int,
    val otros: Int,
    val emojiAnimo: String?,
    val estadoAnimo: String?,
    val esHoy: Boolean,
    val esFuturo: Boolean = false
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

/** Resumen de una semana de calendario (lunes a domingo). */
data class SemanaResumen(
    val inicio: LocalDate,
    val fin: LocalDate,
    val rangoTexto: String,
    val dias: List<DiaProgreso>,
    val maxEventosDia: Int,
    val totalEventos: Int,
    val porcentajePositivos: Int,
    val promedioSueno: Float?,
    val categorias: List<CategoriaFrecuente>,
    val insight: String,
    val eventosSemana: List<EventoReciente>
)

data class ProgresoUiState(
    val cargando: Boolean = true,
    val actual: SemanaResumen? = null,
    val anterior: SemanaResumen? = null
)

enum class SemanaPdf { ACTUAL, ANTERIOR }

sealed interface ProgresoEvent {
    object PdfGuardado : ProgresoEvent
    object PdfError : ProgresoEvent
}

@HiltViewModel
class ProgresoViewModel @Inject constructor(
    registroDiarioRepository: RegistroDiarioRepository,
    diaSeguimientoRepository: DiaSeguimientoRepository,
    private val perfilRepository: PerfilRepository,
    @ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val perfilId: Long = checkNotNull(savedStateHandle["perfilId"])
    private val zona: ZoneId = ZoneId.systemDefault()
    private val hoy: LocalDate = LocalDate.now()

    // Semanas de calendario: de lunes a domingo.
    private val inicioSemanaActual: LocalDate =
        hoy.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    private val inicioSemanaAnterior: LocalDate = inicioSemanaActual.minusWeeks(1)
    private val finSemanaActual: LocalDate = inicioSemanaActual.plusDays(6)

    private val formatoCorto = DateTimeFormatter.ofPattern("d MMM", Locale("es", "ES"))

    private fun LocalDate.aMillis(): Long = atStartOfDay(zona).toInstant().toEpochMilli()

    val uiState: StateFlow<ProgresoUiState> = combine(
        registroDiarioRepository.observarRegistrosEnRango(
            perfilId, inicioSemanaAnterior.aMillis(), finSemanaActual.aMillis()
        ),
        diaSeguimientoRepository.observarEnRango(
            perfilId, inicioSemanaAnterior.aMillis(), finSemanaActual.aMillis()
        )
    ) { registros, diasSeguimiento ->
        ProgresoUiState(
            cargando = false,
            actual = construirSemana(inicioSemanaActual, registros, diasSeguimiento),
            anterior = construirSemana(inicioSemanaAnterior, registros, diasSeguimiento)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProgresoUiState())

    private val nombrePerfil = MutableStateFlow("perfil")
    private val _generandoPdf = MutableStateFlow(false)
    val generandoPdf: StateFlow<Boolean> = _generandoPdf.asStateFlow()
    private val _eventos = MutableStateFlow<ProgresoEvent?>(null)
    val eventos: StateFlow<ProgresoEvent?> = _eventos.asStateFlow()

    // Semana cuyo PDF se está guardando (se fija al abrir el diálogo "Guardar como").
    private var pdfPendiente = SemanaPdf.ACTUAL

    init {
        viewModelScope.launch {
            perfilRepository.obtenerPorId(perfilId)?.let { nombrePerfil.value = it.nombre }
        }
    }

    /** Nombre propuesto en "Guardar como"; además recuerda qué semana se va a exportar. */
    fun nombreArchivoSugerido(semana: SemanaPdf): String {
        pdfPendiente = semana
        val inicio = if (semana == SemanaPdf.ACTUAL) inicioSemanaActual else inicioSemanaAnterior
        val limpio = nombrePerfil.value.trim()
            .replace(Regex("[^\\p{L}\\p{N}]+"), "_")
            .trim('_')
            .ifEmpty { "perfil" }
        return "CENIT_resumen_semanal_${limpio}_$inicio.pdf"
    }

    /** Genera el PDF de la semana elegida y lo escribe en el archivo que el usuario eligió. */
    fun guardarPdf(destino: Uri) {
        val estado = uiState.value
        val semana = (if (pdfPendiente == SemanaPdf.ACTUAL) estado.actual else estado.anterior) ?: return

        viewModelScope.launch {
            _generandoPdf.value = true
            val resultado = withContext(Dispatchers.IO) {
                runCatching {
                    val nombre = perfilRepository.obtenerPorId(perfilId)?.nombre ?: "Perfil"
                    context.contentResolver.openOutputStream(destino)?.use { salida ->
                        ResumenSemanalPdf.generar(
                            salida = salida,
                            nombrePerfil = nombre,
                            estado = semana,
                            desde = semana.inicio,
                            hasta = semana.fin
                        )
                    } ?: error("No se pudo abrir el archivo de destino")
                }
            }
            _generandoPdf.value = false
            _eventos.value = if (resultado.isSuccess) ProgresoEvent.PdfGuardado else ProgresoEvent.PdfError
        }
    }

    fun eventoConsumido() {
        _eventos.value = null
    }

    private fun construirSemana(
        inicio: LocalDate,
        registros: List<RegistroConSituacion>,
        diasSeguimiento: List<DiaSeguimientoEntity>
    ): SemanaResumen {
        val fechas = (0..6).map { inicio.plusDays(it.toLong()) }
        val desde = inicio.aMillis()
        val hasta = fechas.last().aMillis()

        val registrosSemana = registros.filter { it.registro.fecha in desde..hasta }
        val seguimientoSemana = diasSeguimiento.filter { it.fecha in desde..hasta }
        val registrosPorFecha = registrosSemana.groupBy { it.registro.fecha }
        val seguimientoPorFecha = seguimientoSemana.associateBy { it.fecha }

        val dias = fechas.map { fecha ->
            val millis = fecha.aMillis()
            val delDia = registrosPorFecha[millis].orEmpty()
            val positivos = delDia.count { it.situacion.categoria == CATEGORIA_POSITIVA }
            val estadoAnimo = seguimientoPorFecha[millis]?.estadoAnimo
            DiaProgreso(
                fecha = fecha,
                etiqueta = etiquetaDe(fecha),
                positivos = positivos,
                otros = delDia.size - positivos,
                emojiAnimo = estadoAnimo?.let { emojiDe(it) },
                estadoAnimo = estadoAnimo,
                esHoy = fecha == hoy,
                esFuturo = fecha.isAfter(hoy)
            )
        }

        val total = registrosSemana.size
        val positivos = registrosSemana.count { it.situacion.categoria == CATEGORIA_POSITIVA }

        val categorias = registrosSemana
            .groupBy { it.situacion.categoria }
            .map { (categoria, lista) ->
                CategoriaFrecuente(categoria, lista.size, categoria == CATEGORIA_POSITIVA)
            }
            .sortedByDescending { it.total }
            .take(4)

        val formatoMomento = DateTimeFormatter.ofPattern("dd/MM HH:mm")
        val eventos = registrosSemana
            .sortedByDescending { it.registro.hora }
            .map {
                EventoReciente(
                    descripcion = it.situacion.descripcion,
                    momento = Instant.ofEpochMilli(it.registro.hora).atZone(zona).format(formatoMomento),
                    positivo = it.situacion.categoria == CATEGORIA_POSITIVA
                )
            }

        return SemanaResumen(
            inicio = inicio,
            fin = fechas.last(),
            rangoTexto = "${inicio.format(formatoCorto)} – ${fechas.last().format(formatoCorto)}",
            dias = dias,
            maxEventosDia = dias.maxOfOrNull { it.positivos + it.otros } ?: 0,
            totalEventos = total,
            porcentajePositivos = if (total == 0) 0 else positivos * 100 / total,
            promedioSueno = if (seguimientoSemana.isEmpty()) null
            else seguimientoSemana.map { it.horasSueno }.average().toFloat(),
            categorias = categorias,
            insight = generarInsight(registrosSemana),
            eventosSemana = eventos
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
