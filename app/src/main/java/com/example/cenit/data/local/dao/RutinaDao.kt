package com.example.cenit.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.cenit.data.local.entity.RutinaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RutinaDao {

    @Insert
    suspend fun insertar(rutina: RutinaEntity): Long

    @Update
    suspend fun actualizar(rutina: RutinaEntity)

    @Delete
    suspend fun eliminar(rutina: RutinaEntity)

    @Query("SELECT * FROM rutina WHERE id = :id")
    suspend fun obtenerPorId(id: Long): RutinaEntity?

    @Query("SELECT * FROM rutina WHERE perfilId = :perfilId ORDER BY horaInicioMinutos ASC")
    fun observarPorPerfil(perfilId: Long): Flow<List<RutinaEntity>>

    // Todas las rutinas activas de todos los perfiles (para reprogramar alarmas tras reiniciar)
    @Query("SELECT * FROM rutina WHERE activa = 1")
    suspend fun obtenerActivas(): List<RutinaEntity>
}
