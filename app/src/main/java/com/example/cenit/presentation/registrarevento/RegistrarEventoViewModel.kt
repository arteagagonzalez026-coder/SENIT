package com.example.cenit.presentation.registrarevento

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cenit.data.local.entity.RegistroDiarioEntity
import com.example.cenit.data.local.entity.SituacionEntity
import com.example.cenit.domain.repository.RegistroDiarioRepository
import com.example.cenit.domain.repository.SituacionRepository
import com.example.cenit.presentation.midia.medianocheDeHoyMillis
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SituacionesAgrupadas(
    val categoria: String,
    val situaciones: List<SituacionEntity>
)

data class RegistrarEventoUiState(
    val situacionSeleccionada: SituacionEntity? = null,
    val contexto: String = "",
    val observacion: String = "",
    val guardando: Boolean = false,
    val error: String? = null
)

sealed interface RegistrarEventoEvent {
    data class EventoGuardado(val situacionId: Long) : RegistrarEventoEvent
}

@HiltViewModel
class RegistrarEventoViewModel @Inject constructor(
    private val situacionRepository: SituacionRepository,
    private val registroDiarioRepository: RegistroDiarioRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val perfilId: Long = checkNotNull(savedStateHandle["perfilId"])

    val situacionesAgrupadas: StateFlow<List<SituacionesAgrupadas>> =
        situacionRepository.observarTodas()
            .map { lista ->
                lista.groupBy { it.categoria }
                    .map { (categoria, situaciones) -> SituacionesAgrupadas(categoria, situaciones) }
                    .sortedBy { it.categoria }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(RegistrarEventoUiState())
    val uiState: StateFlow<RegistrarEventoUiState> = _uiState.asStateFlow()

    private val _eventos = MutableStateFlow<RegistrarEventoEvent?>(null)
    val eventos: StateFlow<RegistrarEventoEvent?> = _eventos.asStateFlow()

    fun onSeleccionarSituacion(situacion: SituacionEntity) {
        _uiState.update {
            it.copy(
                situacionSeleccionada = situacion,
                contexto = situacion.contexto.split(" / ").firstOrNull() ?: situacion.contexto,
                error = null
            )
        }
    }

    fun onContextoChange(valor: String) = _uiState.update { it.copy(contexto = valor) }
    fun onObservacionChange(valor: String) = _uiState.update { it.copy(observacion = valor) }

    fun guardar() {
        val estado = _uiState.value
        val situacion = estado.situacionSeleccionada

        if (situacion == null) {
            _uiState.update { it.copy(error = "Selecciona qué pasó ahora mismo") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }

            registroDiarioRepository.registrar(
                RegistroDiarioEntity(
                    perfilId = perfilId,
                    situacionId = situacion.id,
                    fecha = medianocheDeHoyMillis(),
                    hora = System.currentTimeMillis(),
                    contexto = estado.contexto,
                    observacion = estado.observacion
                )
            )

            _uiState.update { it.copy(guardando = false) }
            _eventos.value = RegistrarEventoEvent.EventoGuardado(situacion.id)
        }
    }

    fun eventoConsumido() {
        _eventos.value = null
    }
}
