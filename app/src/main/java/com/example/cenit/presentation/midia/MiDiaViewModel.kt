package com.example.cenit.presentation.midia

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cenit.data.local.entity.EstadoRutina
import com.example.cenit.domain.repository.DiaSeguimientoRepository
import com.example.cenit.domain.repository.PerfilRepository
import com.example.cenit.domain.repository.RegistroDiarioRepository
import com.example.cenit.domain.repository.RutinaRepository
import com.example.cenit.domain.repository.UsuarioRepository
import com.example.cenit.presentation.rutinas.formatearHora
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

data class MiDiaUiState(
    val cargando: Boolean = true,
    val saludo: String = "Hola",
    val nombreUsuario: String = "",
    val nombrePerfil: String = "",
    val fechaTexto: String = "",
    val yaComenzoSeguimiento: Boolean = false,
    val diaFinalizado: Boolean = false,
    val progresoPorcentaje: Int = 0,
    val descripcionProgreso: String = "Aún no hay registros hoy",
    val totalEventosHoy: Int = 0,
    val recordatorio: String = "Aún no hay rutinas para hoy"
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
    private val rutinaRepository: RutinaRepository,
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
                _uiState.update { it.copy(cargando = false) }
                return@launch
            }

            val usuario = usuarioRepository.obtenerPorId(perfil.usuarioId)
            val nombreUsuario = usuario?.nombre?.substringBefore(" ") ?: ""
            val saludo = saludoSegunHora()

            val hoy = LocalDate.now()
            val diaSemana = hoy.dayOfWeek
                .getDisplayName(TextStyle.FULL, Locale("es", "ES"))
                .replaceFirstChar { it.uppercase() }
            val mes = hoy.month.getDisplayName(TextStyle.FULL, Locale("es", "ES"))
            val fechaTexto = "$diaSemana, ${hoy.dayOfMonth} de $mes"

            combine(
                diaSeguimientoRepository.observarDelDia(perfilId, fechaHoy),
                registroDiarioRepository.observarRegistrosDelDia(perfilId, fechaHoy),
                rutinaRepository.observarRutinas(perfilId),
                rutinaRepository.observarEstadosDelDia(perfilId, fechaHoy)
            ) { diaSeguimiento, registros, rutinas, estados ->

                // --- Progreso basado en eventos (se usa si no hay rutinas hoy) ---
                val total = registros.size
                val positivos = registros.count { it.situacion.categoria == "Positivo" }
                val porcentajeEventos = if (total == 0) 0 else (positivos * 100) / total
                val descripcionEventos = when {
                    total == 0 -> "Aún no hay registros hoy"
                    porcentajeEventos >= 70 -> "¡Va siendo un muy buen día!"
                    porcentajeEventos >= 40 -> "Un día con altibajos, vamos bien"
                    else -> "Un día con varios desafíos"
                }

                // --- Rutinas de hoy ---
                val bitHoy = hoy.dayOfWeek.value - 1
                val rutinasHoy = rutinas
                    .filter { it.activa && ((it.diasSemana shr bitHoy) and 1) == 1 }
                    .sortedBy { it.horaInicioMinutos }
                val completadasIds = estados
                    .filter { it.estado == EstadoRutina.COMPLETADA }
                    .map { it.rutinaId }
                    .toSet()
                val completadas = rutinasHoy.count { it.id in completadasIds }
                val pendientes = rutinasHoy.filter { it.id !in completadasIds }

                val ahora = LocalTime.now()
                val ahoraMinutos = ahora.hour * 60 + ahora.minute
                val proxima = pendientes.firstOrNull { it.horaInicioMinutos >= ahoraMinutos }
                    ?: pendientes.firstOrNull()

                val recordatorio = when {
                    rutinasHoy.isEmpty() -> "Aún no hay rutinas para hoy. Crea una en Rutinas."
                    proxima == null -> "¡Todas las rutinas de hoy están completadas!"
                    proxima.horaInicioMinutos >= ahoraMinutos ->
                        "${proxima.nombre} · ${formatearHora(proxima.horaInicioMinutos)}"
                    else ->
                        "Pendiente: ${proxima.nombre} (era a las ${formatearHora(proxima.horaInicioMinutos)})"
                }

                val progreso: Int
                val descripcion: String
                if (rutinasHoy.isNotEmpty()) {
                    progreso = completadas * 100 / rutinasHoy.size
                    descripcion = "$completadas de ${rutinasHoy.size} rutinas completadas"
                } else {
                    progreso = porcentajeEventos
                    descripcion = descripcionEventos
                }

                MiDiaUiState(
                    cargando = false,
                    saludo = saludo,
                    nombreUsuario = nombreUsuario,
                    nombrePerfil = perfil.nombre,
                    fechaTexto = fechaTexto,
                    yaComenzoSeguimiento = diaSeguimiento != null,
                    diaFinalizado = diaSeguimiento?.finalizado == true,
                    progresoPorcentaje = progreso,
                    descripcionProgreso = descripcion,
                    totalEventosHoy = total,
                    recordatorio = recordatorio
                )
            }.collect { nuevoEstado ->
                _uiState.value = nuevoEstado
            }
        }
    }

    private fun saludoSegunHora(): String = when (LocalTime.now().hour) {
        in 5..11 -> "Buenos días"
        in 12..18 -> "Buenas tardes"
        else -> "Buenas noches"
    }
}
