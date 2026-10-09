package com.example.cenit.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Datos generales de un día de seguimiento para un perfil: cómo empezó
 * (ánimo, sueño, medicación), y cómo terminó (observaciones finales,
 * llenadas en el Resumen del día).
 *
 * Es distinta de RegistroDiarioEntity: esta tabla tiene UNA fila por
 * perfil por día; RegistroDiarioEntity puede tener muchas filas por día
 * (una por cada situación/evento registrado).
 *
 * onDelete = CASCADE: si se borra el perfil, se borra su historial de días.
 */
@Entity(
    tableName = "dia_seguimiento",
    foreignKeys = [
        ForeignKey(
            entity = PerfilEntity::class,
            parentColumns = ["id"],
            childColumns = ["perfilId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("perfilId"), Index(value = ["perfilId", "fecha"], unique = true)]
)
data class DiaSeguimientoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val perfilId: Long,
    val fecha: Long,              // epoch millis, medianoche del día (para que 1 perfil = 1 fila por día)
    val estadoAnimo: String,      // "Bajo", "Meh", "Bien", "Zen", "Top"
    val horasSueno: Float,
    val tomoMedicamento: Boolean,
    val observacionesInicio: String = "",
    val observacionesFinales: String? = null, // se llena al "Finalizar seguimiento"
    val finalizado: Boolean = false
)