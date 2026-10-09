package com.example.cenit.data.repository

import com.example.cenit.data.local.dao.PerfilDao
import com.example.cenit.data.local.entity.PerfilEntity
import com.example.cenit.domain.repository.PerfilRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PerfilRepositoryImpl @Inject constructor(
    private val perfilDao: PerfilDao
) : PerfilRepository {

    override suspend fun registrar(perfil: PerfilEntity): Long =
        perfilDao.insertar(perfil)

    override suspend fun obtenerPorId(id: Long): PerfilEntity? =
        perfilDao.obtenerPorId(id)

    override fun observarPerfilesDeUsuario(usuarioId: Long): Flow<List<PerfilEntity>> =
        perfilDao.observarPorUsuario(usuarioId)
}
