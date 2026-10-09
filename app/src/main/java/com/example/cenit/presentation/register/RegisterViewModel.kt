package com.example.cenit.presentation.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cenit.data.local.entity.UsuarioEntity
import com.example.cenit.domain.repository.UsuarioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val nombre: String = "",
    val correo: String = "",
    val password: String = "",
    val rol: String = "Padre", // "Padre", "Tutor", "Docente"
    val cargando: Boolean = false,
    val error: String? = null
)

sealed interface RegisterEvent {
    data class RegistroExitoso(val usuarioId: Long) : RegisterEvent
}

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val usuarioRepository: UsuarioRepository
    // TODO: mismo pendiente que en LoginViewModel — reemplazar por hasheo real
    // (ej. BCrypt) antes de guardar la contraseña.
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _eventos = MutableStateFlow<RegisterEvent?>(null)
    val eventos: StateFlow<RegisterEvent?> = _eventos.asStateFlow()

    fun onNombreChange(valor: String) = _uiState.update { it.copy(nombre = valor, error = null) }
    fun onCorreoChange(valor: String) = _uiState.update { it.copy(correo = valor, error = null) }
    fun onPasswordChange(valor: String) = _uiState.update { it.copy(password = valor, error = null) }
    fun onRolChange(valor: String) = _uiState.update { it.copy(rol = valor) }

    fun registrar() {
        val estado = _uiState.value

        if (estado.nombre.isBlank() || estado.correo.isBlank() || estado.password.isBlank()) {
            _uiState.update { it.copy(error = "Completa todos los campos") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }

            val existente = usuarioRepository.obtenerPorCorreo(estado.correo)
            if (existente != null) {
                _uiState.update {
                    it.copy(cargando = false, error = "Ya existe una cuenta con ese correo")
                }
                return@launch
            }

            val usuarioId = usuarioRepository.registrar(
                UsuarioEntity(
                    nombre = estado.nombre,
                    correo = estado.correo,
                    rol = estado.rol,
                    passwordHash = estado.password
                )
            )

            _uiState.update { it.copy(cargando = false) }
            _eventos.value = RegisterEvent.RegistroExitoso(usuarioId)
        }
    }

    fun eventoConsumido() {
        _eventos.value = null
    }
}