package com.example.cenit.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.cenit.data.local.entity.RutinaEstadoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RutinaEstadoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(estado: RutinaEstadoEntity)

    @Query("DELETE FROM rutina_estado WHERE rutinaId = :rutinaId AND fecha = :fecha")
    suspend fun eliminar(rutinaId: Long, fecha: Long)

    @Query("SELECT * FROM rutina_estado WHERE rutinaId = :rutinaId AND fecha = :fecha LIMIT 1")
    suspend fun obtener(rutinaId: Long, fecha: Long): RutinaEstadoEntity?

    @Query(
        "SELECT e.* FROM rutina_estado e INNER JOIN rutina r ON e.rutinaId = r.id " +
            "WHERE r.perfilId = :perfilId AND e.fecha = :fecha"
    )
    fun observarDelDia(perfilId: Long, fecha: Long): Flow<List<RutinaEstadoEntity>>
}
