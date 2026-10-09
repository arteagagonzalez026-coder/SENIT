package com.example.cenit.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.cenit.data.local.entity.SituacionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SituacionDao {

    // Para precargar las 24 situaciones iniciales desde un seed (ver AppDatabase)
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarTodas(situaciones: List<SituacionEntity>)

    @Query("SELECT * FROM situacion WHERE id = :id")
    suspend fun obtenerPorId(id: Long): SituacionEntity?

    @Query("SELECT * FROM situacion ORDER BY categoria")
    fun observarTodas(): Flow<List<SituacionEntity>>

    @Query("SELECT * FROM situacion WHERE categoria = :categoria ORDER BY descripcion")
    fun observarPorCategoria(categoria: String): Flow<List<SituacionEntity>>

    // Para el buscador dentro de "Registrar evento": el usuario escribe y filtra
    @Query("SELECT * FROM situacion WHERE descripcion LIKE '%' || :texto || '%'")
    fun buscarPorDescripcion(texto: String): Flow<List<SituacionEntity>>
}