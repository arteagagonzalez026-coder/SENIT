package com.example.cenit.data.repository

import com.example.cenit.data.local.dao.RutinaDao
import com.example.cenit.data.local.dao.RutinaEstadoDao
import com.example.cenit.data.local.entity.EstadoRutina
import com.example.cenit.data.local.entity.RutinaEntity
import com.example.cenit.data.local.entity.RutinaEstadoEntity
import com.example.cenit.domain.repository.RutinaRepository
import com.example.cenit.notifications.RutinaScheduler
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RutinaRepositoryImpl @Inject constructor(
    private val rutinaDao: RutinaDao,
    private val rutinaEstadoDao: RutinaEstadoDao,
    private val scheduler: RutinaScheduler
) : RutinaRepository {

    override fun observarRutinas(perfilId: Long): Flow<List<RutinaEntity>> =
        rutinaDao.observarPorPerfil(perfilId)

    override fun observarEstadosDelDia(perfilId: Long, fecha: Long): Flow<List<RutinaEstadoEntity>> =
        rutinaEstadoDao.observarDelDia(perfilId, fecha)

    override suspend fun obtenerPorId(id: Long): RutinaEntity? = rutinaDao.obtenerPorId(id)

    override suspend fun obtenerEstado(rutinaId: Long, fecha: Long): RutinaEstadoEntity? =
        rutinaEstadoDao.obtener(rutinaId, fecha)

    override suspend fun obtenerActivas(): List<RutinaEntity> = rutinaDao.obtenerActivas()

    override suspend fun guardar(rutina: RutinaEntity): Long {
        val id = if (rutina.id == 0L) {
            rutinaDao.insertar(rutina)
        } else {
            rutinaDao.actualizar(rutina)
            rutina.id
        }
        // Cada vez que se guarda, se cancelan y vuelven a programar sus alarmas.
        scheduler.programar(rutina.copy(id = id))
        return id
    }

    override suspend fun eliminar(rutina: RutinaEntity) {
        scheduler.cancelar(rutina.id)
        rutinaDao.eliminar(rutina)
    }

    override suspend fun marcarEstado(rutinaId: Long, fecha: Long, estado: String) {
        if (estado == EstadoRutina.PENDIENTE) {
            rutinaEstadoDao.eliminar(rutinaId, fecha)
        } else {
            rutinaEstadoDao.guardar(
                RutinaEstadoEntity(
                    rutinaId = rutinaId,
                    fecha = fecha,
                    estado = estado,
                    actualizadoEn = System.currentTimeMillis()
                )
            )
        }
    }
}
