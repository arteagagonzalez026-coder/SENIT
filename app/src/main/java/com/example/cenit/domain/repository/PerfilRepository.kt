package com.example.cenit.domain.repository

import com.example.cenit.data.local.entity.PerfilEntity
import kotlinx.coroutines.flow.Flow

interface PerfilRepository {
    suspend fun registrar(perfil: PerfilEntity): Long
    suspend fun obtenerPorId(id: Long): PerfilEntity?
    fun observarPerfilesDeUsuario(usuarioId: Long): Flow<List<PerfilEntity>>
}