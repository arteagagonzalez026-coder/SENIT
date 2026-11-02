package com.example.cenit.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.cenit.data.local.entity.DiaSeguimientoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DiaSeguimientoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(dia: DiaSeguimientoEntity): Long

    @Update
    suspend fun actualizar(dia: DiaSeguimientoEntity)

    @Query("SELECT * FROM dia_seguimiento WHERE perfilId = :perfilId AND fecha = :fechaMedianoche LIMIT 1")
    fun observarDelDia(perfilId: Long, fechaMedianoche: Long): Flow<DiaSeguimientoEntity?>

    @Query("SELECT * FROM dia_seguimiento WHERE perfilId = :perfilId AND fecha = :fechaMedianoche LIMIT 1")
    suspend fun obtenerDelDia(perfilId: Long, fechaMedianoche: Long): DiaSeguimientoEntity?

    // Días de seguimiento dentro de un rango (para las estadísticas de Progreso)
    @Query("SELECT * FROM dia_seguimiento WHERE perfilId = :perfilId AND fecha BETWEEN :desde AND :hasta ORDER BY fecha ASC")
    fun observarEnRango(perfilId: Long, desde: Long, hasta: Long): Flow<List<DiaSeguimientoEntity>>
}
