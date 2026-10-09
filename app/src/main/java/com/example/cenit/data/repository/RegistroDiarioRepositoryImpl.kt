package com.example.cenit.data.repository

import com.example.cenit.data.local.dao.RegistroConSituacion
import com.example.cenit.data.local.dao.RegistroDiarioDao
import com.example.cenit.data.local.entity.RegistroDiarioEntity
import com.example.cenit.domain.repository.RegistroDiarioRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RegistroDiarioRepositoryImpl @Inject constructor(
    private val registroDiarioDao: RegistroDiarioDao
) : RegistroDiarioRepository {

    override suspend fun registrar(registro: RegistroDiarioEntity): Long =
        registroDiarioDao.insertar(registro)

    override fun observarRegistrosDelDia(perfilId: Long, fechaMedianoche: Long): Flow<List<RegistroConSituacion>> =
        registroDiarioDao.observarRegistrosDelDia(perfilId, fechaMedianoche)

    override fun observarRegistrosEnRango(perfilId: Long, desde: Long, hasta: Long): Flow<List<RegistroConSituacion>> =
        registroDiarioDao.observarRegistrosEnRango(perfilId, desde, hasta)
}