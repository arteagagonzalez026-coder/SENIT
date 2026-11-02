package com.example.cenit.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.cenit.R
import com.example.cenit.data.local.entity.RutinaEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RutinaNotifier @Inject constructor(
    @ApplicationContext private val context: Context
) {
    @SuppressLint("MissingPermission")
    fun mostrar(rutina: RutinaEntity, tipo: TipoAlarma) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        crearCanal()

        val hora = "%02d:%02d".format(rutina.horaInicioMinutos / 60, rutina.horaInicioMinutos % 60)
        val titulo: String
        val detalle: String
        when (tipo) {
            TipoAlarma.AVISO -> {
                titulo = "En ${rutina.avisoAnticipadoMinutos} min: ${rutina.nombre}"
                detalle = "Empieza a las $hora · ${rutina.duracionMinutos} min"
            }
            TipoAlarma.INICIO -> {
                titulo = "Es hora de: ${rutina.nombre}"
                detalle = "${rutina.categoria} · ${rutina.duracionMinutos} min"
            }
        }
        val texto = if (rutina.importante) "Importante · $detalle" else detalle

        // Abre la app tal como está (sin reiniciar la navegación).
        val lanzar = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val abrirApp = lanzar?.let {
            PendingIntent.getActivity(
                context, 0, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        }

        val notificacion = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(abrirApp)
            .build()

        NotificationManagerCompat.from(context)
            .notify(RutinaScheduler.codigoSolicitud(rutina.id, tipo), notificacion)
    }

    private fun crearCanal() {
        val manager = context.getSystemService(NotificationManager::class.java)
        val canal = NotificationChannel(
            CANAL_ID, "Recordatorios de rutinas", NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Avisos antes de cada actividad y recordatorios de inicio"
        }
        manager.createNotificationChannel(canal)
    }

    private companion object {
        const val CANAL_ID = "rutinas"
    }
}
