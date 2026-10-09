package com.example.cenit.presentation.iniciodia

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cenit.data.local.entity.DiaSeguimientoEntity
import com.example.cenit.domain.repository.DiaSeguimientoRepository
import com.example.cenit.presentation.midia.medianocheDeHoyMillis
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InicioDiaUiState(
    val estadoAnimo: String = "Bien",
    val horasSueno: Float = 7.5f,
    val tomoMedicamento: Boolean = true,
    val observaciones: String = "",
    val guardando: Boolean = false
)

sealed interface InicioDiaEvent {
    object GuardadoExitoso : InicioDiaEvent
}

@HiltViewModel
class InicioDiaViewModel @Inject constructor(
    private val diaSeguimientoRepository: DiaSeguimientoRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val perfilId: Long = checkNotNull(savedStateHandle["perfilId"])

    private val _uiState = MutableStateFlow(InicioDiaUiState())
    val uiState: StateFlow<InicioDiaUiState> = _uiState.asStateFlow()

    private val _eventos = MutableStateFlow<InicioDiaEvent?>(null)
    val eventos: StateFlow<InicioDiaEvent?> = _eventos.asStateFlow()

    fun onEstadoAnimoChange(valor: String) = _uiState.update { it.copy(estadoAnimo = valor) }
    fun onHorasSuenoChange(valor: Float) {
        // El Slider de Compose a veces produce valores con error de precisión
        // de punto flotante (ej. 7.4999998 en vez de 7.5). Redondeamos a la
        // fracción de 0.5 más cercana para que siempre se vea limpio.
        val redondeado = Math.round(valor * 2) / 2f
        _uiState.update { it.copy(horasSueno = redondeado) }
    }
    fun onMedicamentoChange(valor: Boolean) = _uiState.update { it.copy(tomoMedicamento = valor) }
    fun onObservacionesChange(valor: String) = _uiState.update { it.copy(observaciones = valor) }

    fun guardar() {
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            val estado = _uiState.value

            diaSeguimientoRepository.iniciarDia(
                DiaSeguimientoEntity(
                    perfilId = perfilId,
                    fecha = medianocheDeHoyMillis(),
                    estadoAnimo = estado.estadoAnimo,
                    horasSueno = estado.horasSueno,
                    tomoMedicamento = estado.tomoMedicamento,
                    observacionesInicio = estado.observaciones
                )
            )

            _uiState.update { it.copy(guardando = false) }
            _eventos.value = InicioDiaEvent.GuardadoExitoso
        }
    }

    fun eventoConsumido() {
        _eventos.value = null
    }
}