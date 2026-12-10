package com.example.cenit.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
    val grado: GradoEscolar? = null,
    val cargando: Boolean = false,
    val error: String? = null
)

sealed interface LoginEvent {
    data class LoginExitoso(val usuarioId: Long) : LoginEvent
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    // Aquí van tus dependencias (repositorio, etc.)
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _eventos = MutableStateFlow<LoginEvent?>(null)
    val eventos: StateFlow<LoginEvent?> = _eventos.asStateFlow()

    fun onCorreoChange(correo: String) {
        _uiState.update { it.copy(correo = correo, error = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, error = null) }
    }

    fun onGradoChange(grado: GradoEscolar) {
        _uiState.update { it.copy(grado = grado, error = null) }
    }

    fun iniciarSesion() {
        val estado = _uiState.value

        if (estado.correo.isBlank() || estado.password.isBlank()) {
            _uiState.update { it.copy(error = "Completa tu correo y contraseña") }
            return
        }

        if (estado.grado == null) {
            _uiState.update { it.copy(error = "Selecciona el grado de tu hijo") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }

            // Aquí va tu validación real del usuario.
            // Si es exitosa:
            //   _eventos.value = LoginEvent.LoginExitoso(usuarioId)
            // Si falla:
            //   _uiState.update { it.copy(error = "Correo o contraseña incorrectos") }

            _uiState.update { it.copy(cargando = false) }
        }
    }

    fun eventoConsumido() {
        _eventos.value = null
    }
}