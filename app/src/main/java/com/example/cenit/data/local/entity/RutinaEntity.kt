package com.example.cenit.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Una actividad de rutina del niño (ej. "Desayuno", "Hacer la tarea").
 * horaInicioMinutos: minutos desde medianoche (0..1439).
 * diasSemana: máscara de bits, bit0 = lunes ... bit6 = domingo.
 */
@Entity(
    tableName = "rutina",
    foreignKeys = [
        ForeignKey(
            entity = PerfilEntity::class,
            parentColumns = ["id"],
            childColumns = ["perfilId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SituacionEntity::class,
            parentColumns = ["id"],
            childColumns = ["situacionId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("perfilId"), Index("situacionId")]
)
data class RutinaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val perfilId: Long,
    val nombre: String,
    val categoria: String,
    val horaInicioMinutos: Int,
    val duracionMinutos: Int,
    val diasSemana: Int,
    val importante: Boolean = false,
    val avisoAnticipadoMinutos: Int = 0,   // 0 = sin aviso anticipado
    val recordarAlInicio: Boolean = true,
    val situacionId: Long? = null,         // situación relacionada (opcional)
    val activa: Boolean = true
)

object EstadoRutina {
    const val PENDIENTE = "PENDIENTE"
    const val COMPLETADA = "COMPLETADA"
    const val POSPUESTA = "POSPUESTA"
}

object CategoriaRutina {
    val todas = listOf("Mañana", "Escuela", "Tareas", "Noche")
}

object DiasSemana {
    const val TODOS = 127
    const val ENTRE_SEMANA = 31
    const val FIN_DE_SEMANA = 96
}
