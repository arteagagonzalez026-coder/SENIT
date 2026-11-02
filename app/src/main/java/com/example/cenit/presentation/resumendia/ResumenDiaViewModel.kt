package com.example.cenit.presentation.resumendia

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cenit.domain.repository.DiaSeguimientoRepository
import com.example.cenit.domain.repository.RegistroDiarioRepository
import com.example.cenit.presentation.midia.medianocheDeHoyMillis
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

data class EventoResumen(
    val descripcion: String,
    val veces: Int,
    val positivo: Boolean
)

data class ResumenDiaUiState(
    val cargando: Boolean = true,
    val diaIniciado: Boolean = false,
    val finalizado: Boolean = false,
    val fechaTexto: String = "",
    val estadoAnimo: String = "",
    val emojiAnimo: String = "",
    val horasSueno: Float = 0f,
    val tomoMedicamento: Boolean = false,
    val totalEventos: Int = 0,
    val eventosPositivos: Int = 0,
    val nivelAtencion: String = "Sin registros",
    val nivelAtencionFraccion: Float = 0f,
    val eventos: List<EventoResumen> = emptyList(),
    val observacionesFinales: String = "",
    val guardando: Boolean = false
)

sealed interface ResumenDiaEvent {
    object Finalizado : ResumenDiaEvent
}

@HiltViewModel
class ResumenDiaViewModel @Inject constructor(
    private val diaSeguimientoRepository: DiaSeguimientoRepository,
    private val registroDiarioRepository: RegistroDiarioRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val perfilId: Long = checkNotNull(savedStateHandle["perfilId"])
    private val fechaHoy: Long = medianocheDeHoyMillis()

    private val observaciones = MutableStateFlow("")
    private val guardando = MutableStateFlow(false)

    val uiState: StateFlow<ResumenDiaUiState> = combine(
        diaSeguimientoRepository.observarDelDia(perfilId, fechaHoy),
        registroDiarioRepository.observarRegistrosDelDia(perfilId, fechaHoy),
        observaciones,
        guardando
    ) { dia, registros, textoObservaciones, estaGuardando ->
        val fechaTexto = fechaDeHoyTexto()

        if (dia == null) {
            ResumenDiaUiState(cargando = false, diaIniciado = false, fechaTexto = fechaTexto)
        } else {
            val total = registros.size
            val positivos = registros.count { it.situacion.categoria == "Positivo" }
            val eventosAtencion = registros.count { it.situacion.categoria == "Atención" }

            val (nivel, fraccion) = when {
                total == 0 -> "Sin registros" to 0f
                eventosAtencion == 0 -> "Alto" to 1f
                eventosAtencion <= 2 -> "Medio" to 0.6f
                else -> "Bajo" to 0.3f
            }

            val eventos = registros
                .groupBy { it.situacion.id }
                .map { (_, lista) ->
                    EventoResumen(
                        descripcion = lista.first().situacion.descripcion,
                        veces = lista.size,
                        positivo = lista.first().situacion.categoria == "Positivo"
                    )
                }
                .sortedByDescending { it.veces }

            ResumenDiaUiState(
                cargando = false,
                diaIniciado = true,
                finalizado = dia.finalizado,
                fechaTexto = fechaTexto,
                estadoAnimo = dia.estadoAnimo,
                emojiAnimo = emojiDe(dia.estadoAnimo),
                horasSueno = dia.horasSueno,
                tomoMedicamento = dia.tomoMedicamento,
                totalEventos = total,
                eventosPositivos = positivos,
                nivelAtencion = nivel,
                nivelAtencionFraccion = fraccion,
                eventos = eventos,
                observacionesFinales = textoObservaciones,
                guardando = estaGuardando
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ResumenDiaUiState())

    private val _eventos = MutableStateFlow<ResumenDiaEvent?>(null)
    val eventos: StateFlow<ResumenDiaEvent?> = _eventos.asStateFlow()

    init {
        // Carga una sola vez las observaciones ya guardadas (si el día ya se finalizó).
        viewModelScope.launch {
            val dia = diaSeguimientoRepository.obtenerDelDia(perfilId, fechaHoy)
            observaciones.value = dia?.observacionesFinales ?: ""
        }
    }

    fun onObservacionesChange(valor: String) {
        observaciones.value = valor
    }

    fun finalizar() {
        viewModelScope.launch {
            guardando.value = true
            val dia = diaSeguimientoRepository.obtenerDelDia(perfilId, fechaHoy)
            if (dia != null) {
                diaSeguimientoRepository.actualizar(
                    dia.copy(
                        observacionesFinales = observaciones.value.trim(),
                        finalizado = true
                    )
                )
                _eventos.value = ResumenDiaEvent.Finalizado
            }
            guardando.value = false
        }
    }

    fun eventoConsumido() {
        _eventos.value = null
    }

    private fun emojiDe(estado: String): String = when (estado) {
        "Bajo" -> "😔"
        "Meh" -> "😕"
        "Bien" -> "🙂"
        "Zen" -> "🤩"
        "Top" -> "🔥"
        else -> "🙂"
    }

    private fun fechaDeHoyTexto(): String {
        val hoy = LocalDate.now()
        val dia = hoy.dayOfWeek
            .getDisplayName(TextStyle.FULL, Locale("es", "ES"))
            .replaceFirstChar { it.uppercase() }
        val mes = hoy.month.getDisplayName(TextStyle.FULL, Locale("es", "ES"))
        return "$dia, ${hoy.dayOfMonth} de $mes"
    }
}
