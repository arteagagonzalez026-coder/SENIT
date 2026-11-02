package com.example.cenit.domain.repository

import com.example.cenit.data.local.entity.RutinaEntity
import com.example.cenit.data.local.entity.RutinaEstadoEntity
import kotlinx.coroutines.flow.Flow

interface RutinaRepository {
    fun observarRutinas(perfilId: Long): Flow<List<RutinaEntity>>
    fun observarEstadosDelDia(perfilId: Long, fecha: Long): Flow<List<RutinaEstadoEntity>>
    suspend fun obtenerPorId(id: Long): RutinaEntity?
    suspend fun obtenerEstado(rutinaId: Long, fecha: Long): RutinaEstadoEntity?
    suspend fun obtenerActivas(): List<RutinaEntity>
    suspend fun guardar(rutina: RutinaEntity): Long
    suspend fun eliminar(rutina: RutinaEntity)
    suspend fun marcarEstado(rutinaId: Long, fecha: Long, estado: String)
}
