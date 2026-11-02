package com.example.cenit.presentation.rutinas

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cenit.data.local.entity.EstadoRutina
import com.example.cenit.data.local.entity.RegistroDiarioEntity
import com.example.cenit.data.local.entity.RutinaEntity
import com.example.cenit.data.local.entity.SituacionEntity
import com.example.cenit.domain.repository.RegistroDiarioRepository
import com.example.cenit.domain.repository.RutinaRepository
import com.example.cenit.domain.repository.SituacionRepository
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

data class RutinaItem(
    val rutina: RutinaEntity,
    val estado: String,
    val situacionRelacionada: SituacionEntity?
)

data class RutinasUiState(
    val cargando: Boolean = true,
    val fechaTexto: String = "",
    val items: List<RutinaItem> = emptyList(),
    val total: Int = 0,
    val completadas: Int = 0,
    val porcentaje: Int = 0,
    val otras: List<RutinaEntity> = emptyList()
)

sealed interface RutinasEvent {
    data class IrARecomendacion(val situacionId: Long) : RutinasEvent
}

@HiltViewModel
class RutinasViewModel @Inject constructor(
    private val rutinaRepository: RutinaRepository,
    private val situacionRepository: SituacionRepository,
    private val registroDiarioRepository: RegistroDiarioRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val perfilId: Long = checkNotNull(savedStateHandle["perfilId"])
    private val fechaHoy: Long = medianocheDeHoyMillis()

    val uiState: StateFlow<RutinasUiState> = combine(
        rutinaRepository.observarRutinas(perfilId),
        rutinaRepository.observarEstadosDelDia(perfilId, fechaHoy),
        situacionRepository.observarTodas()
    ) { rutinas, estados, situaciones ->
        val estadoPorRutina = estados.associate { it.rutinaId to it.estado }
        val situacionPorId = situaciones.associateBy { it.id }
        val bitHoy = LocalDate.now().dayOfWeek.value - 1

        val (deHoy, otras) = rutinas.partition {
            it.activa && ((it.diasSemana shr bitHoy) and 1) == 1
        }
        val items = deHoy.sortedBy { it.horaInicioMinutos }.map { rutina ->
            RutinaItem(
                rutina = rutina,
                estado = estadoPorRutina[rutina.id] ?: EstadoRutina.PENDIENTE,
                situacionRelacionada = rutina.situacionId?.let { situacionPorId[it] }
            )
        }
        val completadas = items.count { it.estado == EstadoRutina.COMPLETADA }

        RutinasUiState(
            cargando = false,
            fechaTexto = fechaDeHoyTexto(),
            items = items,
            total = items.size,
            completadas = completadas,
            porcentaje = if (items.isEmpty()) 0 else completadas * 100 / items.size,
            otras = otras
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RutinasUiState())

    private val _eventos = MutableStateFlow<RutinasEvent?>(null)
    val eventos: StateFlow<RutinasEvent?> = _eventos.asStateFlow()

    fun marcarEstado(rutinaId: Long, estado: String) {
        viewModelScope.launch {
            rutinaRepository.marcarEstado(rutinaId, fechaHoy, estado)
        }
    }

    /** Registra la situación ligada a la rutina como un evento del día y muestra su recomendación. */
    fun registrarSituacionRelacionada(item: RutinaItem) {
        val situacion = item.situacionRelacionada ?: return
        viewModelScope.launch {
            registroDiarioRepository.registrar(
                RegistroDiarioEntity(
                    perfilId = perfilId,
                    situacionId = situacion.id,
                    fecha = fechaHoy,
                    hora = System.currentTimeMillis(),
                    contexto = situacion.contexto.split(" / ").firstOrNull() ?: situacion.contexto,
                    observacion = "Relacionado con la rutina \"${item.rutina.nombre}\" (${item.estado.lowercase()})"
                )
            )
            _eventos.value = RutinasEvent.IrARecomendacion(situacion.id)
        }
    }

    fun eventoConsumido() {
        _eventos.value = null
    }

    private fun fechaDeHoyTexto(): String {
        val hoy = LocalDate.now()
        val dia = hoy.dayOfWeek.getDisplayName(TextStyle.FULL, Locale("es", "ES"))
            .replaceFirstChar { it.uppercase() }
        val mes = hoy.month.getDisplayName(TextStyle.FULL, Locale("es", "ES"))
        return "$dia, ${hoy.dayOfMonth} de $mes"
    }
}
