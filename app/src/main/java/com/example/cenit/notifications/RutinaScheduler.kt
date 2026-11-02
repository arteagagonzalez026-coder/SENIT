package com.example.cenit.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.cenit.data.local.entity.RutinaEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

enum class TipoAlarma { AVISO, INICIO }

/**
 * Programa con AlarmManager la PRÓXIMA ocurrencia de cada aviso/recordatorio de una rutina.
 * Cuando una alarma se dispara, el receiver muestra la notificación y agenda la siguiente.
 */
@Singleton
class RutinaScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val alarmManager: AlarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    /** Cancela y vuelve a programar todas las alarmas de la rutina. */
    fun programar(rutina: RutinaEntity) {
        cancelar(rutina.id)
        if (!rutina.activa || rutina.diasSemana == 0) return
        val ahora = System.currentTimeMillis()
        if (rutina.avisoAnticipadoMinutos > 0) programarTipo(rutina, TipoAlarma.AVISO, ahora)
        if (rutina.recordarAlInicio) programarTipo(rutina, TipoAlarma.INICIO, ahora)
    }

    fun programarSiguiente(rutina: RutinaEntity, tipo: TipoAlarma, desde: Long) {
        if (!rutina.activa || rutina.diasSemana == 0) return
        if (tipo == TipoAlarma.AVISO && rutina.avisoAnticipadoMinutos <= 0) return
        if (tipo == TipoAlarma.INICIO && !rutina.recordarAlInicio) return
        programarTipo(rutina, tipo, desde)
    }

    fun cancelar(rutinaId: Long) {
        TipoAlarma.values().forEach { tipo ->
            val pendiente = crearPendingIntent(rutinaId, tipo, 0L, soloSiExiste = true)
            if (pendiente != null) {
                alarmManager.cancel(pendiente)
                pendiente.cancel()
            }
        }
    }

    fun reprogramarTodas(rutinas: List<RutinaEntity>) {
        rutinas.forEach { programar(it) }
    }

    private fun programarTipo(rutina: RutinaEntity, tipo: TipoAlarma, desde: Long) {
        val anticipacion = if (tipo == TipoAlarma.AVISO) rutina.avisoAnticipadoMinutos else 0
        val disparo = proximaOcurrencia(
            rutina.horaInicioMinutos, rutina.diasSemana, anticipacion, desde
        ) ?: return
        val pendiente = crearPendingIntent(rutina.id, tipo, disparo, soloSiExiste = false) ?: return
        programarAlarma(disparo, pendiente)
    }

    private fun programarAlarma(disparo: Long, pendiente: PendingIntent) {
        // Desde Android 12 las alarmas exactas requieren un permiso que el usuario puede negar.
        // Si no está concedido se usa una alarma inexacta (puede retrasarse unos minutos).
        val exactaPermitida =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        try {
            if (exactaPermitida) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, disparo, pendiente)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, disparo, pendiente)
            }
        } catch (e: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, disparo, pendiente)
        }
    }

    private fun crearPendingIntent(
        rutinaId: Long,
        tipo: TipoAlarma,
        disparo: Long,
        soloSiExiste: Boolean
    ): PendingIntent? {
        val intent = Intent(context, RutinaAlarmReceiver::class.java).apply {
            action = ACCION_RUTINA
            putExtra(EXTRA_RUTINA_ID, rutinaId)
            putExtra(EXTRA_TIPO, tipo.name)
            putExtra(EXTRA_DISPARO, disparo)
        }
        val flags = PendingIntent.FLAG_IMMUTABLE or
            (if (soloSiExiste) PendingIntent.FLAG_NO_CREATE else PendingIntent.FLAG_UPDATE_CURRENT)
        return PendingIntent.getBroadcast(context, codigoSolicitud(rutinaId, tipo), intent, flags)
    }

    companion object {
        const val ACCION_RUTINA = "com.example.cenit.ACCION_RUTINA"
        const val EXTRA_RUTINA_ID = "rutina_id"
        const val EXTRA_TIPO = "tipo"
        const val EXTRA_DISPARO = "disparo"

        fun codigoSolicitud(rutinaId: Long, tipo: TipoAlarma): Int =
            (rutinaId * 2 + tipo.ordinal).toInt()

        /**
         * Primer instante estrictamente posterior a [desde] en que debe sonar la alarma:
         * hora de inicio menos la anticipación, en alguno de los días marcados en la máscara.
         */
        fun proximaOcurrencia(
            horaInicioMinutos: Int,
            diasSemana: Int,
            anticipacionMinutos: Int,
            desde: Long
        ): Long? {
            val zona = ZoneId.systemDefault()
            val hoy = Instant.ofEpochMilli(desde).atZone(zona).toLocalDate()
            for (desplazamiento in 0..8) {
                val fecha = hoy.plusDays(desplazamiento.toLong())
                val bit = fecha.dayOfWeek.value - 1
                if (((diasSemana shr bit) and 1) == 0) continue
                val disparo = LocalDateTime
                    .of(fecha, LocalTime.ofSecondOfDay(horaInicioMinutos * 60L))
                    .minusMinutes(anticipacionMinutos.toLong())
                    .atZone(zona)
                    .toInstant()
                    .toEpochMilli()
                if (disparo > desde) return disparo
            }
            return null
        }
    }
}
