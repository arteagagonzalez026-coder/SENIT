package com.example.cenit.presentation.recomendacion

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cenit.data.local.entity.RecomendacionEntity
import com.example.cenit.data.local.entity.SituacionEntity
import com.example.cenit.domain.repository.RecomendacionRepository
import com.example.cenit.domain.repository.SituacionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecomendacionUiState(
    val cargando: Boolean = true,
    val situacion: SituacionEntity? = null,
    val recomendacion: RecomendacionEntity? = null
)

@HiltViewModel
class RecomendacionViewModel @Inject constructor(
    private val situacionRepository: SituacionRepository,
    private val recomendacionRepository: RecomendacionRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val situacionId: Long = checkNotNull(savedStateHandle["situacionId"])

    private val _uiState = MutableStateFlow(RecomendacionUiState())
    val uiState: StateFlow<RecomendacionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val situacion = situacionRepository.obtenerPorId(situacionId)
            val recomendacion = recomendacionRepository.obtenerPrincipal(situacionId)
            _uiState.update {
                it.copy(cargando = false, situacion = situacion, recomendacion = recomendacion)
            }
        }
    }
}
