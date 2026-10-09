package com.example.cenit.presentation.perfil

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cenit.data.local.entity.PerfilEntity
import com.example.cenit.domain.repository.PerfilRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NuevoPerfilUiState(
    val mostrandoFormulario: Boolean = false,
    val nombre: String = "",
    val edad: String = "",
    val grado: String = "",
    val error: String? = null
)

sealed interface PerfilEvent {
    data class PerfilSeleccionado(val perfilId: Long) : PerfilEvent
}

@HiltViewModel
class PerfilSelectionViewModel @Inject constructor(
    private val perfilRepository: PerfilRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // El usuarioId llega como argumento de navegación (ver CenitNavGraph).
    private val usuarioId: Long = checkNotNull(savedStateHandle["usuarioId"])

    val perfiles: StateFlow<List<PerfilEntity>> =
        perfilRepository.observarPerfilesDeUsuario(usuarioId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _formulario = MutableStateFlow(NuevoPerfilUiState())
    val formulario: StateFlow<NuevoPerfilUiState> = _formulario.asStateFlow()

    private val _eventos = MutableStateFlow<PerfilEvent?>(null)
    val eventos: StateFlow<PerfilEvent?> = _eventos.asStateFlow()

    fun abrirFormulario() = _formulario.update { it.copy(mostrandoFormulario = true) }
    fun cerrarFormulario() = _formulario.update { NuevoPerfilUiState() }

    fun onNombreChange(valor: String) = _formulario.update { it.copy(nombre = valor, error = null) }
    fun onEdadChange(valor: String) = _formulario.update { it.copy(edad = valor, error = null) }
    fun onGradoChange(valor: String) = _formulario.update { it.copy(grado = valor, error = null) }

    fun guardarNuevoPerfil() {
        val estado = _formulario.value
        val edadInt = estado.edad.toIntOrNull()

        if (estado.nombre.isBlank()) {
            _formulario.update { it.copy(error = "Ingresa el nombre del niño") }
            return
        }
        if (edadInt == null || edadInt <= 0) {
            _formulario.update { it.copy(error = "Ingresa una edad válida") }
            return
        }

        viewModelScope.launch {
            val perfilId = perfilRepository.registrar(
                PerfilEntity(
                    usuarioId = usuarioId,
                    nombre = estado.nombre,
                    edad = edadInt,
                    grado = estado.grado
                )
            )
            _formulario.value = NuevoPerfilUiState() // cierra el formulario y limpia campos
            _eventos.value = PerfilEvent.PerfilSeleccionado(perfilId)
        }
    }

    fun seleccionarPerfil(perfilId: Long) {
        _eventos.value = PerfilEvent.PerfilSeleccionado(perfilId)
    }

    fun eventoConsumido() {
        _eventos.value = null
    }
}
