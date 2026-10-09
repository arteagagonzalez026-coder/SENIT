package com.example.cenit.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.cenit.data.local.entity.RecomendacionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecomendacionDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarTodas(recomendaciones: List<RecomendacionEntity>)

    // Todas las recomendaciones de una situación, la de mayor prioridad primero.
    // Esto es lo que se usa en la pantalla "Consultar estrategias de apoyo".
    @Query("SELECT * FROM recomendacion WHERE situacionId = :situacionId ORDER BY prioridad ASC")
    fun observarPorSituacion(situacionId: Long): Flow<List<RecomendacionEntity>>

    // Solo la recomendación principal (prioridad 1) — para mostrarla de inmediato
    // sin esperar a que el usuario despliegue "ver más recomendaciones".
    @Query("SELECT * FROM recomendacion WHERE situacionId = :situacionId ORDER BY prioridad ASC LIMIT 1")
    suspend fun obtenerPrincipal(situacionId: Long): RecomendacionEntity?
}