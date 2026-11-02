package com.example.cenit.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Las alarmas se pierden al reiniciar o actualizar la app: aquí se vuelven a programar. */
class ReinicioReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val accion = intent.action
        if (accion != Intent.ACTION_BOOT_COMPLETED && accion != Intent.ACTION_MY_PACKAGE_REPLACED) return

        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext, RutinaReceiverEntryPoint::class.java
        )
        val pendiente = goAsync()

        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            try {
                val activas = entryPoint.rutinaRepository().obtenerActivas()
                entryPoint.scheduler().reprogramarTodas(activas)
            } catch (e: Exception) {
                Log.e("CenitRutinas", "Error reprogramando alarmas", e)
            } finally {
                pendiente.finish()
            }
        }
    }
}
