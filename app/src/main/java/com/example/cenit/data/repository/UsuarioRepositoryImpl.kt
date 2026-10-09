package com.example.cenit.data.repository

import com.example.cenit.data.local.dao.UsuarioDao
import com.example.cenit.data.local.entity.UsuarioEntity
import com.example.cenit.domain.repository.UsuarioRepository
import javax.inject.Inject

class UsuarioRepositoryImpl @Inject constructor(
    private val usuarioDao: UsuarioDao
) : UsuarioRepository {

    override suspend fun registrar(usuario: UsuarioEntity): Long =
        usuarioDao.insertar(usuario)

    override suspend fun obtenerPorCorreo(correo: String): UsuarioEntity? =
        usuarioDao.obtenerPorCorreo(correo)

    override suspend fun obtenerPorId(id: Long): UsuarioEntity? =
        usuarioDao.obtenerPorId(id)
}
