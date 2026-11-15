package com.example.cenit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cenit.domain.repository.PerfilRepository
import com.example.cenit.domain.repository.UsuarioRepository
import com.example.cenit.presentation.navigation.Rutas
import com.example.cenit.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val sesion: SessionManager,
    private val usuarioRepository: UsuarioRepository,
    private val perfilRepository: PerfilRepository
) : ViewModel() {

    private val _destinoInicial = MutableStateFlow<String?>(null)
    val destinoInicial: StateFlow<String?> = _destinoInicial.asStateFlow()

    init {
        viewModelScope.launch {
            _destinoInicial.value = try {
                resolverDestino()
            } catch (e: Exception) {
                Rutas.LOGIN
            }
        }
    }

    /** Decide a qué pantalla entrar según la sesión guardada, validándola contra la base. */
    private suspend fun resolverDestino(): String {
        val usuarioId = sesion.usuarioId() ?: return Rutas.LOGIN

        // Si la base se recreó, el usuario guardado ya no existe: se limpia la sesión.
        if (usuarioRepository.obtenerPorId(usuarioId) == null) {
            sesion.cerrarSesion()
            return Rutas.LOGIN
        }

        val perfilId = sesion.perfilActivoId()
        val perfil = perfilId?.let { perfilRepository.obtenerPorId(it) }

        return if (perfil != null && perfil.usuarioId == usuarioId) {
            Rutas.miDia(perfil.id)
        } else {
            Rutas.seleccionPerfil(usuarioId)
        }
    }

    fun onSesionIniciada(usuarioId: Long) {
        sesion.iniciarSesion(usuarioId)
    }

    fun onPerfilElegido(perfilId: Long) {
        sesion.elegirPerfil(perfilId)
    }

    fun onCambiarPerfil() {
        sesion.limpiarPerfilActivo()
    }

    fun onCerrarSesion() {
        sesion.cerrarSesion()
    }
}
