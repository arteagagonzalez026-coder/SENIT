package com.example.cenit.domain.repository

import com.example.cenit.data.local.entity.RecomendacionEntity
import kotlinx.coroutines.flow.Flow

interface RecomendacionRepository {
    fun observarPorSituacion(situacionId: Long): Flow<List<RecomendacionEntity>>
    suspend fun obtenerPrincipal(situacionId: Long): RecomendacionEntity?
}
