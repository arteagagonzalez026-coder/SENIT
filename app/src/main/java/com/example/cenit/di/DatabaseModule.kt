package com.example.cenit.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.cenit.data.local.AppDatabase
import com.example.cenit.data.local.SeedData
import com.example.cenit.data.local.dao.DiaSeguimientoDao
import com.example.cenit.data.local.dao.PerfilDao
import com.example.cenit.data.local.dao.RecomendacionDao
import com.example.cenit.data.local.dao.RegistroDiarioDao
import com.example.cenit.data.local.dao.SituacionDao
import com.example.cenit.data.local.dao.UsuarioDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        lateinit var instance: AppDatabase

        instance = Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                        try {
                            instance.situacionDao().insertarTodas(SeedData.situaciones)
                            instance.recomendacionDao().insertarTodas(SeedData.recomendaciones)
                            android.util.Log.d("CenitSeed", "Seed insertado: ${SeedData.situaciones.size} situaciones, ${SeedData.recomendaciones.size} recomendaciones")
                        } catch (e: Exception) {
                            android.util.Log.e("CenitSeed", "Error insertando seed data", e)
                        }
                    }
                }
            })
            // TODO: reemplazar por migraciones reales (Migration(1, 2) {...}) antes de
            // lanzar a producción. Por ahora, mientras seguimos cambiando el esquema
            // durante el desarrollo, esto evita el crash de "no migration found" y
            // simplemente recrea la base de datos (se pierden los datos de prueba
            // cada vez que sube la versión — hay que desinstalar la app para probar).
            .fallbackToDestructiveMigration()
            .build()

        return instance
    }

    @Provides
    fun provideUsuarioDao(db: AppDatabase): UsuarioDao = db.usuarioDao()

    @Provides
    fun providePerfilDao(db: AppDatabase): PerfilDao = db.perfilDao()

    @Provides
    fun provideSituacionDao(db: AppDatabase): SituacionDao = db.situacionDao()

    @Provides
    fun provideRecomendacionDao(db: AppDatabase): RecomendacionDao = db.recomendacionDao()

    @Provides
    fun provideRegistroDiarioDao(db: AppDatabase): RegistroDiarioDao = db.registroDiarioDao()

    @Provides
    fun provideDiaSeguimientoDao(db: AppDatabase): DiaSeguimientoDao = db.diaSeguimientoDao()
}