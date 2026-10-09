package com.example.cenit.domain.repository

import com.example.cenit.data.local.entity.SituacionEntity
import kotlinx.coroutines.flow.Flow

interface SituacionRepository {
    fun observarTodas(): Flow<List<SituacionEntity>>
    suspend fun obtenerPorId(id: Long): SituacionEntity?
}
