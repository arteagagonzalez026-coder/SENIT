package com.example.cenit.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Estado de una rutina en una fecha concreta. Si no hay fila, la rutina está PENDIENTE.
 */
@Entity(
    tableName = "rutina_estado",
    foreignKeys = [
        ForeignKey(
            entity = RutinaEntity::class,
            parentColumns = ["id"],
            childColumns = ["rutinaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["rutinaId", "fecha"], unique = true)]
)
data class RutinaEstadoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val rutinaId: Long,
    val fecha: Long,          // epoch millis de la medianoche del día
    val estado: String,       // EstadoRutina.*
    val actualizadoEn: Long
)
