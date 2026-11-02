package com.example.cenit.presentation.rutinas

import com.example.cenit.data.local.entity.DiasSemana

fun formatearHora(minutos: Int): String = "%02d:%02d".format(minutos / 60, minutos % 60)

fun rangoHorario(inicioMinutos: Int, duracionMinutos: Int): String =
    "${formatearHora(inicioMinutos)} – ${formatearHora((inicioMinutos + duracionMinutos) % 1440)}"

private val ETIQUETAS_DIAS = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")

fun descripcionDias(mascara: Int): String = when (mascara) {
    DiasSemana.TODOS -> "Todos los días"
    DiasSemana.ENTRE_SEMANA -> "Lun a Vie"
    DiasSemana.FIN_DE_SEMANA -> "Fin de semana"
    else -> ETIQUETAS_DIAS
        .filterIndexed { indice, _ -> ((mascara shr indice) and 1) == 1 }
        .joinToString(", ")
}
