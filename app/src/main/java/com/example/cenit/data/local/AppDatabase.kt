package com.example.cenit.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.cenit.data.local.dao.DiaSeguimientoDao
import com.example.cenit.data.local.dao.PerfilDao
import com.example.cenit.data.local.dao.RecomendacionDao
import com.example.cenit.data.local.dao.RegistroDiarioDao
import com.example.cenit.data.local.dao.RutinaDao
import com.example.cenit.data.local.dao.RutinaEstadoDao
import com.example.cenit.data.local.dao.SituacionDao
import com.example.cenit.data.local.dao.UsuarioDao
import com.example.cenit.data.local.entity.DiaSeguimientoEntity
import com.example.cenit.data.local.entity.PerfilEntity
import com.example.cenit.data.local.entity.RecomendacionEntity
import com.example.cenit.data.local.entity.RegistroDiarioEntity
import com.example.cenit.data.local.entity.RutinaEntity
import com.example.cenit.data.local.entity.RutinaEstadoEntity
import com.example.cenit.data.local.entity.SituacionEntity
import com.example.cenit.data.local.entity.UsuarioEntity

@Database(
    entities = [
        UsuarioEntity::class,
        PerfilEntity::class,
        SituacionEntity::class,
        RecomendacionEntity::class,
        RegistroDiarioEntity::class,
        DiaSeguimientoEntity::class,
        RutinaEntity::class,
        RutinaEstadoEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun perfilDao(): PerfilDao
    abstract fun situacionDao(): SituacionDao
    abstract fun recomendacionDao(): RecomendacionDao
    abstract fun registroDiarioDao(): RegistroDiarioDao
    abstract fun diaSeguimientoDao(): DiaSeguimientoDao
    abstract fun rutinaDao(): RutinaDao
    abstract fun rutinaEstadoDao(): RutinaEstadoDao

    companion object {
        const val DATABASE_NAME = "cenit_database"
    }
}
