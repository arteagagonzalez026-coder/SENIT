package com.example.cenit.presentation.midia

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cenit.domain.repository.DiaSeguimientoRepository
import com.example.cenit.domain.repository.PerfilRepository
import com.example.cenit.domain.repository.RegistroDiarioRepository
import com.example.cenit.domain.repository.UsuarioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

data class MiDiaUiState(
    val cargando: Boolean = true,
    val nombreUsuario: String = "",
    val nombrePerfil: String = "",
    val fechaTexto: String = "",
    val yaComenzoSeguimiento: Boolean = false,
    val progresoPorcentaje: Int = 0,
    val descripcionProgreso: String = "Aún no hay registros hoy",
    val totalEventosHoy: Int = 0
)

/** Devuelve la medianoche de hoy en epoch millis, para filtrar registros del día. */
fun medianocheDeHoyMillis(): Long =
    LocalDate.now()
        .atStartOfDay(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()

@HiltViewModel
class MiDiaViewModel @Inject constructor(
    private val perfilRepository: PerfilRepository,
    private val usuarioRepository: UsuarioRepository,
    private val diaSeguimientoRepository: DiaSeguimientoRepository,
    private val registroDiarioRepository: RegistroDiarioRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val perfilId: Long = checkNotNull(savedStateHandle["perfilId"])
    private val fechaHoy: Long = medianocheDeHoyMillis()

    private val _uiState = MutableStateFlow(MiDiaUiState())
    val uiState: StateFlow<MiDiaUiState> = _uiState.asStateFlow()

    init {
        cargarDatos()
    }

    private fun cargarDatos() {
        viewModelScope.launch {
            val perfil = perfilRepository.obtenerPorId(perfilId)
            if (perfil == null) {
                // Perfil no encontrado (no debería pasar en flujo normal); dejamos
                // el estado con cargando = false para no bloquear la UI.
                _uiState.update { it.copy(cargando = false) }
                return@launch
            }

            val usuario = usuarioRepository.obtenerPorId(perfil.usuarioId)
            val hoy = LocalDate.now()
            val fechaTexto = hoy.dayOfWeek
                .getDisplayName(TextStyle.FULL, Locale("es", "ES"))
                .replaceFirstChar { it.uppercase() } + ", " +
                    hoy.dayOfMonth + " de " +
                    hoy.month.getDisplayName(TextStyle.FULL, Locale("es", "ES"))

            _uiState.update {
                it.copy(
                    nombreUsuario = usuario?.nombre?.substringBefore(" ") ?: "",
                    nombrePerfil = perfil.nombre,
                    fechaTexto = fechaTexto
                )
            }

            // Observa en paralelo: si ya "comenzó el día" + los eventos registrados hoy,
            // para calcular el progreso reactivamente (se actualiza solo si se registra
            // un evento nuevo mientras la pantalla está abierta).
            combine(
                diaSeguimientoRepository.observarDelDia(perfilId, fechaHoy),
                registroDiarioRepository.observarRegistrosDelDia(perfilId, fechaHoy)
            ) { diaSeguimiento, registros ->
                val total = registros.size
                val positivos = registros.count { it.situacion.categoria == "Positivo" }

                val porcentaje = if (total == 0) 0 else (positivos * 100) / total
                val descripcion = when {
                    total == 0 -> "Aún no hay registros hoy"
                    porcentaje >= 70 -> "¡Va siendo un muy buen día!"
                    porcentaje >= 40 -> "Un día con altibajos, vamos bien"
                    else -> "Un día con varios desafíos"
                }

                MiDiaUiState(
                    cargando = false,
                    nombreUsuario = _uiState.value.nombreUsuario,
                    nombrePerfil = _uiState.value.nombrePerfil,
                    fechaTexto = _uiState.value.fechaTexto,
                    yaComenzoSeguimiento = diaSeguimiento != null,
                    progresoPorcentaje = porcentaje,
                    descripcionProgreso = descripcion,
                    totalEventosHoy = total
                )
            }.collect { nuevoEstado ->
                _uiState.value = nuevoEstado
            }
        }
    }
}