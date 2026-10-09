package com.example.cenit.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Registro real que hace el usuario durante el día: qué situación ocurrió,
 * cuándo, en qué contexto y con qué observación.
 * A partir de muchos registros se construye: Historial → Resumen → Estadísticas.
 *
 * NOTA sobre fecha/hora: se guardan como Long (epoch millis UTC) en vez de
 * String o LocalDate/LocalTime, para que Room no necesite TypeConverters
 * y las consultas de estadísticas (agrupar por día, filtrar rangos, ordenar)
 * sean directas con operadores numéricos en SQL.
 * - fecha: medianoche del día del registro (epoch millis)
 * - hora: momento exacto del registro (epoch millis)
 *
 * onDelete = CASCADE en perfilId: si se borra el perfil del niño, se borra su historial.
 * onDelete = RESTRICT en situacionId: no se puede borrar una situación del catálogo
 * si ya tiene registros diarios asociados (evita perder historial por accidente).
 */
@Entity(
    tableName = "registro_diario",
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
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("perfilId"), Index("situacionId")]
)
data class RegistroDiarioEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val perfilId: Long,
    val situacionId: Long,
    val fecha: Long,        // epoch millis, medianoche del día
    val hora: Long,         // epoch millis, momento exacto del evento
    val contexto: String,   // ej. "Escuela", "Casa"
    val observacion: String
)