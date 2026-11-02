package com.example.cenit.presentation.rutinas

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cenit.data.local.entity.CategoriaRutina
import com.example.cenit.data.local.entity.DiasSemana
import com.example.cenit.data.local.entity.RutinaEntity
import com.example.cenit.data.local.entity.SituacionEntity
import com.example.cenit.domain.repository.RutinaRepository
import com.example.cenit.domain.repository.SituacionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RutinaFormUiState(
    val cargando: Boolean = false,
    val esEdicion: Boolean = false,
    val nombre: String = "",
    val categoria: String = CategoriaRutina.todas.first(),
    val horaInicioMinutos: Int = 8 * 60,
    val duracionMinutos: Int = 30,
    val diasSemana: Int = DiasSemana.TODOS,
    val importante: Boolean = false,
    val avisoAnticipadoMinutos: Int = 10,
    val recordarAlInicio: Boolean = true,
    val situacionId: Long? = null,
    val situaciones: List<SituacionEntity> = emptyList(),
    val guardando: Boolean = false,
    val error: String? = null
)

sealed interface RutinaFormEvent {
    object Terminado : RutinaFormEvent
}

@HiltViewModel
class RutinaFormViewModel @Inject constructor(
    private val rutinaRepository: RutinaRepository,
    private val situacionRepository: SituacionRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val perfilId: Long = checkNotNull(savedStateHandle["perfilId"])
    private val rutinaId: Long = checkNotNull(savedStateHandle["rutinaId"]) // 0 = rutina nueva
    private var rutinaOriginal: RutinaEntity? = null

    private val _uiState = MutableStateFlow(RutinaFormUiState(cargando = rutinaId != 0L))
    val uiState: StateFlow<RutinaFormUiState> = _uiState.asStateFlow()

    private val _eventos = MutableStateFlow<RutinaFormEvent?>(null)
    val eventos: StateFlow<RutinaFormEvent?> = _eventos.asStateFlow()

    init {
        viewModelScope.launch {
            situacionRepository.observarTodas().collect { lista ->
                _uiState.update { it.copy(situaciones = lista) }
            }
        }
        if (rutinaId != 0L) {
            viewModelScope.launch {
                val rutina = rutinaRepository.obtenerPorId(rutinaId)
                rutinaOriginal = rutina
                _uiState.update { actual ->
                    if (rutina == null) {
                        actual.copy(cargando = false)
                    } else {
                        actual.copy(
                            cargando = false,
                            esEdicion = true,
                            nombre = rutina.nombre,
                            categoria = rutina.categoria,
                            horaInicioMinutos = rutina.horaInicioMinutos,
                            duracionMinutos = rutina.duracionMinutos,
                            diasSemana = rutina.diasSemana,
                            importante = rutina.importante,
                            avisoAnticipadoMinutos = rutina.avisoAnticipadoMinutos,
                            recordarAlInicio = rutina.recordarAlInicio,
                            situacionId = rutina.situacionId
                        )
                    }
                }
            }
        }
    }

    fun onNombreChange(valor: String) = _uiState.update { it.copy(nombre = valor.take(60), error = null) }
    fun onCategoriaChange(valor: String) = _uiState.update { it.copy(categoria = valor) }
    fun onHoraChange(minutos: Int) = _uiState.update { it.copy(horaInicioMinutos = minutos) }
    fun onDuracionChange(minutos: Int) = _uiState.update { it.copy(duracionMinutos = minutos.coerceIn(5, 240)) }
    fun onDiasChange(mascara: Int) = _uiState.update { it.copy(diasSemana = mascara, error = null) }
    fun onToggleDia(indice: Int) = _uiState.update {
        it.copy(diasSemana = it.diasSemana xor (1 shl indice), error = null)
    }
    fun onImportanteChange(valor: Boolean) = _uiState.update { it.copy(importante = valor) }
    fun onAvisoChange(minutos: Int) = _uiState.update { it.copy(avisoAnticipadoMinutos = minutos) }
    fun onRecordarAlInicioChange(valor: Boolean) = _uiState.update { it.copy(recordarAlInicio = valor) }
    fun onSituacionChange(id: Long?) = _uiState.update { it.copy(situacionId = id) }

    fun guardar() {
        val e = _uiState.value
        if (e.nombre.isBlank()) {
            _uiState.update { it.copy(error = "Ponle un nombre a la rutina") }
            return
        }
        if (e.diasSemana == 0) {
            _uiState.update { it.copy(error = "Selecciona al menos un día") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            rutinaRepository.guardar(
                RutinaEntity(
                    id = rutinaId,
                    perfilId = perfilId,
                    nombre = e.nombre.trim(),
                    categoria = e.categoria,
                    horaInicioMinutos = e.horaInicioMinutos,
                    duracionMinutos = e.duracionMinutos,
                    diasSemana = e.diasSemana,
                    importante = e.importante,
                    avisoAnticipadoMinutos = e.avisoAnticipadoMinutos,
                    recordarAlInicio = e.recordarAlInicio,
                    situacionId = e.situacionId,
                    activa = true
                )
            )
            _uiState.update { it.copy(guardando = false) }
            _eventos.value = RutinaFormEvent.Terminado
        }
    }

    fun eliminar() {
        val rutina = rutinaOriginal ?: return
        viewModelScope.launch {
            rutinaRepository.eliminar(rutina)
            _eventos.value = RutinaFormEvent.Terminado
        }
    }

    fun eventoConsumido() {
        _eventos.value = null
    }
}
