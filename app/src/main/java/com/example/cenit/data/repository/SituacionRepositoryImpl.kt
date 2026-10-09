package com.example.cenit.data.repository

import com.example.cenit.data.local.dao.SituacionDao
import com.example.cenit.data.local.entity.SituacionEntity
import com.example.cenit.domain.repository.SituacionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SituacionRepositoryImpl @Inject constructor(
    private val situacionDao: SituacionDao
) : SituacionRepository {

    override fun observarTodas(): Flow<List<SituacionEntity>> =
        situacionDao.observarTodas()

    override suspend fun obtenerPorId(id: Long): SituacionEntity? =
        situacionDao.obtenerPorId(id)
}
