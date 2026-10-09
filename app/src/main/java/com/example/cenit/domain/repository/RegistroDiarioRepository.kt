package com.example.cenit.domain.repository

import com.example.cenit.data.local.dao.RegistroConSituacion
import com.example.cenit.data.local.entity.RegistroDiarioEntity
import kotlinx.coroutines.flow.Flow

interface RegistroDiarioRepository {
    suspend fun registrar(registro: RegistroDiarioEntity): Long
    fun observarRegistrosDelDia(perfilId: Long, fechaMedianoche: Long): Flow<List<RegistroConSituacion>>
    fun observarRegistrosEnRango(perfilId: Long, desde: Long, hasta: Long): Flow<List<RegistroConSituacion>>
}