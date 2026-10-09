package com.example.cenit.data.repository

import com.example.cenit.data.local.dao.RecomendacionDao
import com.example.cenit.data.local.entity.RecomendacionEntity
import com.example.cenit.domain.repository.RecomendacionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RecomendacionRepositoryImpl @Inject constructor(
    private val recomendacionDao: RecomendacionDao
) : RecomendacionRepository {

    override fun observarPorSituacion(situacionId: Long): Flow<List<RecomendacionEntity>> =
        recomendacionDao.observarPorSituacion(situacionId)

    override suspend fun obtenerPrincipal(situacionId: Long): RecomendacionEntity? =
        recomendacionDao.obtenerPrincipal(situacionId)
}
