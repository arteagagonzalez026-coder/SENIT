package com.example.cenit.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.cenit.data.local.entity.PerfilEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PerfilDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(perfil: PerfilEntity): Long

    @Update
    suspend fun actualizar(perfil: PerfilEntity)

    @Query("SELECT * FROM perfil WHERE id = :id")
    suspend fun obtenerPorId(id: Long): PerfilEntity?

    // Flow para observar cambios reactivamente desde el ViewModel (ej. header "Buenos días, Diego")
    @Query("SELECT * FROM perfil WHERE id = :id")
    fun observarPorId(id: Long): Flow<PerfilEntity?>

    // Todos los perfiles (niños) que pertenecen a un usuario — para el selector
    // "cambiar de perfil" cuando un padre da seguimiento a más de un niño.
    @Query("SELECT * FROM perfil WHERE usuarioId = :usuarioId ORDER BY nombre")
    fun observarPorUsuario(usuarioId: Long): Flow<List<PerfilEntity>>

    @Query("SELECT * FROM perfil")
    fun observarTodos(): Flow<List<PerfilEntity>>
}