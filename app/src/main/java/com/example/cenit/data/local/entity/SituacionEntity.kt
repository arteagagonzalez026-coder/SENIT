package com.example.cenit.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Catálogo de situaciones predefinidas que el usuario puede registrar
 * (ej. "Se distrajo durante una actividad").
 * Es una entidad de contenido/catálogo, independiente de la lógica de la app,
 * para poder agregar o editar situaciones sin tocar código.
 */
@Entity(tableName = "situacion")
data class SituacionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val categoria: String,      // ej. "Atención", "Conducta", "Emocional"
    val descripcion: String,    // ej. "Se distrajo durante una actividad"
    val contexto: String        // ej. "Escuela", "Casa", "General"
)