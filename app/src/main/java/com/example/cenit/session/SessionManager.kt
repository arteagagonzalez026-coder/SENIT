package com.example.cenit.session

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Guarda solo identificadores (nunca contraseñas) para mantener la sesión abierta.
 * Vive en el almacenamiento privado de la app.
 */
@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)

    fun usuarioId(): Long? =
        prefs.getLong(CLAVE_USUARIO, SIN_VALOR).takeIf { it != SIN_VALOR }

    fun perfilActivoId(): Long? =
        prefs.getLong(CLAVE_PERFIL, SIN_VALOR).takeIf { it != SIN_VALOR }

    fun iniciarSesion(usuarioId: Long) {
        prefs.edit()
            .putLong(CLAVE_USUARIO, usuarioId)
            .remove(CLAVE_PERFIL)
            .apply()
    }

    fun elegirPerfil(perfilId: Long) {
        prefs.edit().putLong(CLAVE_PERFIL, perfilId).apply()
    }

    fun limpiarPerfilActivo() {
        prefs.edit().remove(CLAVE_PERFIL).apply()
    }

    fun cerrarSesion() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val ARCHIVO = "cenit_sesion"
        const val CLAVE_USUARIO = "usuario_id"
        const val CLAVE_PERFIL = "perfil_activo_id"
        const val SIN_VALOR = -1L
    }
}
