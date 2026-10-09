package com.example.cenit.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Representa al niño para el cual se realiza el seguimiento.
 * Un perfil pertenece a un usuario (relación N:1 con UsuarioEntity),
 * ya que un padre/tutor puede eventualmente cambiar entre varios perfiles de niños.
 * Un perfil puede tener muchos registros diarios (relación 1:N).
 *
 * onDelete = CASCADE: si se elimina el usuario, se eliminan sus perfiles asociados.
 */
@Entity(
    tableName = "perfil",
    foreignKeys = [
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["usuarioId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("usuarioId")]
)
data class PerfilEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val usuarioId: Long,
    val nombre: String,
    val edad: Int,
    val grado: String
)