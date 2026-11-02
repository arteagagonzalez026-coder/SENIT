package com.example.cenit.di

import android.content.Context
import android.util.Log
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.cenit.data.local.AppDatabase
import com.example.cenit.data.local.SeedData
import com.example.cenit.data.local.dao.DiaSeguimientoDao
import com.example.cenit.data.local.dao.PerfilDao
import com.example.cenit.data.local.dao.RecomendacionDao
import com.example.cenit.data.local.dao.RegistroDiarioDao
import com.example.cenit.data.local.dao.RutinaDao
import com.example.cenit.data.local.dao.RutinaEstadoDao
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
                // onOpen (y no onCreate) porque onCreate no se ejecuta cuando Room recrea las
                // tablas por migración destructiva. Los ids son fijos y el insert usa IGNORE,
                // así que repetirlo en cada apertura no duplica nada.
                override fun onOpen(db: SupportSQLiteDatabase) {
                    super.onOpen(db)
                    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                        try {
                            instance.situacionDao().insertarTodas(SeedData.situaciones)
                            instance.recomendacionDao().insertarTodas(SeedData.recomendaciones)
                        } catch (e: Exception) {
                            Log.e("CenitSeed", "Error insertando seed data", e)
                        }
                    }
                }
            })
            // TODO: reemplazar por migraciones reales antes de publicar la app.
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

    @Provides
    fun provideRutinaDao(db: AppDatabase): RutinaDao = db.rutinaDao()

    @Provides
    fun provideRutinaEstadoDao(db: AppDatabase): RutinaEstadoDao = db.rutinaEstadoDao()
}
