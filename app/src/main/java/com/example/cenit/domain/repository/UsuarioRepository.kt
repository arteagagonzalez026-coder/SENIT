package com.example.cenit.domain.repository

import com.example.cenit.data.local.entity.UsuarioEntity

interface UsuarioRepository {
    suspend fun registrar(usuario: UsuarioEntity): Long
    suspend fun obtenerPorCorreo(correo: String): UsuarioEntity?
    suspend fun obtenerPorId(id: Long): UsuarioEntity?
}