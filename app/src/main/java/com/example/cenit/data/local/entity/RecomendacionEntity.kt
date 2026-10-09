package com.example.cenit.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Recomendación de apoyo asociada a una situación (relación N:1 con SituacionEntity).
 * La prioridad determina el orden en que se muestran cuando una situación
 * tiene varias recomendaciones posibles (1 = se muestra primero).
 *
 * onDelete = CASCADE: si se elimina una situación del catálogo, sus recomendaciones
 * asociadas se eliminan automáticamente (evita recomendaciones huérfanas).
 */
@Entity(
    tableName = "recomendacion",
    foreignKeys = [
        ForeignKey(
            entity = SituacionEntity::class,
            parentColumns = ["id"],
            childColumns = ["situacionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("situacionId")]
)
data class RecomendacionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val situacionId: Long,
    val recomendacion: String,
    val persona: String,   // a quién va dirigida: "Padre", "Docente", "Ambos"
    val fuente: String,    // ej. "CDC", "CHADD", "Guía clínica X"
    val url: String,
    val prioridad: Int     // 1 = mostrar primero
)