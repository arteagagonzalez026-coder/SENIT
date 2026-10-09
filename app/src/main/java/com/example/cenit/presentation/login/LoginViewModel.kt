package com.example.cenit.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cenit.domain.repository.UsuarioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val correo: String = "",
    val password: String = "",
    val cargando: Boolean = false,
    val error: String? = null
)

sealed interface LoginEvent {
    data class LoginExitoso(val usuarioId: Long) : LoginEvent
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val usuarioRepository: UsuarioRepository
    // TODO: inyectar un PasswordHasher (ej. BCrypt) en cuanto se defina la
    // estrategia de hasheo real; por ahora la comparación es en texto plano,
    // solo para poder probar el flujo de UI de punta a punta.
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _eventos = MutableStateFlow<LoginEvent?>(null)
    val eventos: StateFlow<LoginEvent?> = _eventos.asStateFlow()

    fun onCorreoChange(valor: String) {
        _uiState.update { it.copy(correo = valor, error = null) }
    }

    fun onPasswordChange(valor: String) {
        _uiState.update { it.copy(password = valor, error = null) }
    }

    fun iniciarSesion() {
        val estado = _uiState.value

        if (estado.correo.isBlank() || estado.password.isBlank()) {
            _uiState.update { it.copy(error = "Ingresa tu correo y contraseña") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }

            val usuario = usuarioRepository.obtenerPorCorreo(estado.correo)

            if (usuario == null || usuario.passwordHash != estado.password) {
                _uiState.update {
                    it.copy(cargando = false, error = "Correo o contraseña incorrectos")
                }
                return@launch
            }

            _uiState.update { it.copy(cargando = false) }
            _eventos.value = LoginEvent.LoginExitoso(usuario.id)
        }
    }

    fun eventoConsumido() {
        _eventos.value = null
    }
}