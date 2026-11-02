package com.example.cenit.data.repository

import com.example.cenit.data.local.dao.DiaSeguimientoDao
import com.example.cenit.data.local.entity.DiaSeguimientoEntity
import com.example.cenit.domain.repository.DiaSeguimientoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class DiaSeguimientoRepositoryImpl @Inject constructor(
    private val diaSeguimientoDao: DiaSeguimientoDao
) : DiaSeguimientoRepository {

    override suspend fun iniciarDia(dia: DiaSeguimientoEntity): Long =
        diaSeguimientoDao.insertar(dia)

    override suspend fun actualizar(dia: DiaSeguimientoEntity) =
        diaSeguimientoDao.actualizar(dia)

    override fun observarDelDia(perfilId: Long, fechaMedianoche: Long): Flow<DiaSeguimientoEntity?> =
        diaSeguimientoDao.observarDelDia(perfilId, fechaMedianoche)

    override suspend fun obtenerDelDia(perfilId: Long, fechaMedianoche: Long): DiaSeguimientoEntity? =
        diaSeguimientoDao.obtenerDelDia(perfilId, fechaMedianoche)

    override fun observarEnRango(perfilId: Long, desde: Long, hasta: Long): Flow<List<DiaSeguimientoEntity>> =
        diaSeguimientoDao.observarEnRango(perfilId, desde, hasta)
}
