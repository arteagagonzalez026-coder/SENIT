package com.example.cenit.notifications

import com.example.cenit.domain.repository.RutinaRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Permite a los BroadcastReceiver obtener dependencias de Hilt. */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface RutinaReceiverEntryPoint {
    fun rutinaRepository(): RutinaRepository
    fun scheduler(): RutinaScheduler
    fun notifier(): RutinaNotifier
}
