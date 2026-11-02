package com.example.cenit.domain.repository

import com.example.cenit.data.local.entity.DiaSeguimientoEntity
import kotlinx.coroutines.flow.Flow

interface DiaSeguimientoRepository {
    suspend fun iniciarDia(dia: DiaSeguimientoEntity): Long
    suspend fun actualizar(dia: DiaSeguimientoEntity)
    fun observarDelDia(perfilId: Long, fechaMedianoche: Long): Flow<DiaSeguimientoEntity?>
    suspend fun obtenerDelDia(perfilId: Long, fechaMedianoche: Long): DiaSeguimientoEntity?
    fun observarEnRango(perfilId: Long, desde: Long, hasta: Long): Flow<List<DiaSeguimientoEntity>>
}
