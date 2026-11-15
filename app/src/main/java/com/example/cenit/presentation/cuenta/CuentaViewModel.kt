package com.example.cenit.presentation.cuenta

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cenit.domain.repository.PerfilRepository
import com.example.cenit.domain.repository.UsuarioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CuentaUiState(
    val cargando: Boolean = true,
    val usuarioId: Long = 0L,
    val nombreUsuario: String = "",
    val correo: String = "",
    val rol: String = "",
    val nombrePerfil: String = "",
    val detallePerfil: String = ""
)

@HiltViewModel
class CuentaViewModel @Inject constructor(
    private val perfilRepository: PerfilRepository,
    private val usuarioRepository: UsuarioRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val perfilId: Long = checkNotNull(savedStateHandle["perfilId"])

    private val _uiState = MutableStateFlow(CuentaUiState())
    val uiState: StateFlow<CuentaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val perfil = perfilRepository.obtenerPorId(perfilId)
            val usuario = perfil?.let { usuarioRepository.obtenerPorId(it.usuarioId) }

            _uiState.value = if (perfil == null || usuario == null) {
                CuentaUiState(cargando = false)
            } else {
                CuentaUiState(
                    cargando = false,
                    usuarioId = usuario.id,
                    nombreUsuario = usuario.nombre,
                    correo = usuario.correo,
                    rol = usuario.rol,
                    nombrePerfil = perfil.nombre,
                    detallePerfil = "${perfil.edad} años · ${perfil.grado}"
                )
            }
        }
    }
}
