package com.example.cenit.di

import com.example.cenit.data.repository.DiaSeguimientoRepositoryImpl
import com.example.cenit.data.repository.PerfilRepositoryImpl
import com.example.cenit.data.repository.RecomendacionRepositoryImpl
import com.example.cenit.data.repository.RegistroDiarioRepositoryImpl
import com.example.cenit.data.repository.RutinaRepositoryImpl
import com.example.cenit.data.repository.SituacionRepositoryImpl
import com.example.cenit.data.repository.UsuarioRepositoryImpl
import com.example.cenit.domain.repository.DiaSeguimientoRepository
import com.example.cenit.domain.repository.PerfilRepository
import com.example.cenit.domain.repository.RecomendacionRepository
import com.example.cenit.domain.repository.RegistroDiarioRepository
import com.example.cenit.domain.repository.RutinaRepository
import com.example.cenit.domain.repository.SituacionRepository
import com.example.cenit.domain.repository.UsuarioRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUsuarioRepository(impl: UsuarioRepositoryImpl): UsuarioRepository

    @Binds
    @Singleton
    abstract fun bindPerfilRepository(impl: PerfilRepositoryImpl): PerfilRepository

    @Binds
    @Singleton
    abstract fun bindDiaSeguimientoRepository(impl: DiaSeguimientoRepositoryImpl): DiaSeguimientoRepository

    @Binds
    @Singleton
    abstract fun bindRegistroDiarioRepository(impl: RegistroDiarioRepositoryImpl): RegistroDiarioRepository

    @Binds
    @Singleton
    abstract fun bindSituacionRepository(impl: SituacionRepositoryImpl): SituacionRepository

    @Binds
    @Singleton
    abstract fun bindRecomendacionRepository(impl: RecomendacionRepositoryImpl): RecomendacionRepository

    @Binds
    @Singleton
    abstract fun bindRutinaRepository(impl: RutinaRepositoryImpl): RutinaRepository
}
