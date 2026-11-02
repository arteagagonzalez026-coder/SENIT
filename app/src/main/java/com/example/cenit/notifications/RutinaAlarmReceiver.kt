package com.example.cenit.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.cenit.data.local.entity.EstadoRutina
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

// Si la alarma llega con más retraso que esto, se omite la notificación (ya no es útil).
private const val TOLERANCIA_MS = 30 * 60 * 1000L

class RutinaAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != RutinaScheduler.ACCION_RUTINA) return

        val rutinaId = intent.getLongExtra(RutinaScheduler.EXTRA_RUTINA_ID, -1L)
        val tipo = runCatching {
            TipoAlarma.valueOf(intent.getStringExtra(RutinaScheduler.EXTRA_TIPO) ?: "")
        }.getOrNull()
        val disparo = intent.getLongExtra(RutinaScheduler.EXTRA_DISPARO, 0L)
        if (rutinaId < 0 || tipo == null) return

        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext, RutinaReceiverEntryPoint::class.java
        )
        val pendiente = goAsync()

        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            try {
                val repositorio = entryPoint.rutinaRepository()
                val rutina = repositorio.obtenerPorId(rutinaId)
                if (rutina != null && rutina.activa) {
                    val ahora = System.currentTimeMillis()
                    val enTiempo = disparo == 0L || (ahora - disparo) <= TOLERANCIA_MS
                    if (enTiempo) {
                        val hoy = LocalDate.now()
                            .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                        val estado = repositorio.obtenerEstado(rutinaId, hoy)?.estado
                        if (estado != EstadoRutina.COMPLETADA) {
                            entryPoint.notifier().mostrar(rutina, tipo)
                        }
                    }
                    // Agenda la siguiente ocurrencia (siempre posterior al disparo y a "ahora").
                    entryPoint.scheduler().programarSiguiente(rutina, tipo, maxOf(disparo, ahora))
                }
            } catch (e: Exception) {
                Log.e("CenitRutinas", "Error procesando la alarma", e)
            } finally {
                pendiente.finish()
            }
        }
    }
}
