package com.example.cenit.presentation.register

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cenit.data.local.entity.UsuarioEntity
import com.example.cenit.domain.repository.UsuarioRepository
import com.example.cenit.security.PasswordHasher
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
    private val usuarioRepository: UsuarioRepository,
    private val passwordHasher: PasswordHasher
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
        val nombre = estado.nombre.trim()
        val correo = estado.correo.trim().lowercase()

        if (nombre.isBlank() || correo.isBlank() || estado.password.isBlank()) {
            _uiState.update { it.copy(error = "Completa todos los campos") }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            _uiState.update { it.copy(error = "Ingresa un correo válido") }
            return
        }
        if (estado.password.length < 8) {
            _uiState.update { it.copy(error = "La contraseña debe tener al menos 8 caracteres") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }

            if (usuarioRepository.obtenerPorCorreo(correo) != null) {
                _uiState.update {
                    it.copy(cargando = false, error = "Ya existe una cuenta con ese correo")
                }
                return@launch
            }

            val hash = withContext(Dispatchers.Default) { passwordHasher.hash(estado.password) }

            val usuarioId = usuarioRepository.registrar(
                UsuarioEntity(
                    nombre = nombre,
                    correo = correo,
                    rol = estado.rol,
                    passwordHash = hash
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
