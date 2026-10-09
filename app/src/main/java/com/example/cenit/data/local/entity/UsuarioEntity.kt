package com.example.cenit.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa al padre, tutor o docente que usa la app.
 * Un usuario puede tener varios perfiles de niños asociados (relación 1:N con PerfilEntity),
 * y puede cambiar entre ellos desde el selector de perfiles.
 */
@Entity(tableName = "usuario")
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombre: String,
    val correo: String,
    val rol: String,          // "Padre", "Tutor", "Docente"
    val passwordHash: String  // nunca guardar contraseña en texto plano
)