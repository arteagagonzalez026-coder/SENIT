package com.example.cenit.data.local

import com.example.cenit.data.local.entity.RecomendacionEntity
import com.example.cenit.data.local.entity.SituacionEntity

/**
 * Catálogo inicial de CENIT: las 24 situaciones observables definidas en la
 * investigación, junto con su recomendación principal (prioridad = 1).
 *
 * El id de cada RecomendacionEntity.situacionId coincide con el id de su
 * SituacionEntity correspondiente (mismo número, 1 a 24).
 *
 * Nota: el campo `url` se dejó vacío ("") porque la tabla fuente solo
 * incluye el nombre de la fuente (ej. "Understood", "NIH", "KidsHealth"),
 * no el enlace exacto. Se puede completar más adelante sin afectar el resto
 * del esquema.
 */
object SeedData {

    val situaciones = listOf(
        SituacionEntity(id = 1, categoria = "Atención", descripcion = "Se distrajo durante una actividad", contexto = "Casa / Escuela"),
        SituacionEntity(id = 2, categoria = "Atención", descripcion = "Le cuesta mantener la concentración", contexto = "Casa / Escuela"),
        SituacionEntity(id = 3, categoria = "Atención", descripcion = "Se queda distraído o \"soñando despierto\"", contexto = "Escuela"),
        SituacionEntity(id = 4, categoria = "Atención", descripcion = "Necesita moverse para mantenerse enfocado", contexto = "Escuela / Tarea"),
        SituacionEntity(id = 5, categoria = "Organización", descripcion = "Olvidó completar una actividad", contexto = "Casa / Escuela"),
        SituacionEntity(id = 6, categoria = "Organización", descripcion = "Olvidó materiales o pasos de una actividad", contexto = "Escuela"),
        SituacionEntity(id = 7, categoria = "Tareas", descripcion = "Tiene dificultad para comenzar una tarea", contexto = "Casa / Escuela"),
        SituacionEntity(id = 8, categoria = "Tareas", descripcion = "No terminó una actividad", contexto = "Casa / Escuela"),
        SituacionEntity(id = 9, categoria = "Tareas", descripcion = "Necesita varios recordatorios para continuar", contexto = "Casa / Escuela"),
        SituacionEntity(id = 10, categoria = "Rutinas", descripcion = "Tiene dificultad para seguir un horario", contexto = "Casa / Escuela"),
        SituacionEntity(id = 11, categoria = "Transiciones", descripcion = "Tiene dificultad para cambiar de actividad", contexto = "Casa / Escuela"),
        SituacionEntity(id = 12, categoria = "Regulación emocional", descripcion = "Se frustró ante una actividad difícil", contexto = "Casa / Escuela"),
        SituacionEntity(id = 13, categoria = "Regulación emocional", descripcion = "Se enojó durante una actividad", contexto = "Casa / Escuela"),
        SituacionEntity(id = 14, categoria = "Regulación emocional", descripcion = "Tuvo dificultad para expresar lo que siente", contexto = "Casa / Escuela"),
        SituacionEntity(id = 15, categoria = "Conducta", descripcion = "Interrumpió constantemente", contexto = "Escuela / Casa"),
        SituacionEntity(id = 16, categoria = "Conducta", descripcion = "Actuó impulsivamente ante una situación", contexto = "Casa / Escuela"),
        SituacionEntity(id = 17, categoria = "Conducta", descripcion = "Presentó una conducta agresiva durante el enojo", contexto = "Casa"),
        SituacionEntity(id = 18, categoria = "Movimiento", descripcion = "Presentó exceso de energía", contexto = "Casa / Escuela"),
        SituacionEntity(id = 19, categoria = "Sueño", descripcion = "Tuvo dificultad para dormir", contexto = "Casa"),
        SituacionEntity(id = 20, categoria = "Sueño", descripcion = "Presentó cansancio durante el día", contexto = "Casa / Escuela"),
        SituacionEntity(id = 21, categoria = "Positivo", descripcion = "Completó una actividad exitosamente", contexto = "Casa / Escuela"),
        SituacionEntity(id = 22, categoria = "Positivo", descripcion = "Manejó adecuadamente una situación difícil", contexto = "Casa / Escuela"),
        SituacionEntity(id = 23, categoria = "Positivo", descripcion = "Siguió correctamente una rutina", contexto = "Casa"),
        SituacionEntity(id = 24, categoria = "Positivo", descripcion = "Mantuvo una buena concentración", contexto = "Casa / Escuela")
    )

    val recomendaciones = listOf(
        RecomendacionEntity(id = 1, situacionId = 1, recomendacion = "Reducir distractores y dividir la actividad en periodos cortos", persona = "Padre / Docente", fuente = "Understood + NIH", url = "", prioridad = 1),
        RecomendacionEntity(id = 2, situacionId = 2, recomendacion = "Incorporar pausas breves y acompañamiento durante la actividad", persona = "Padre / Docente", fuente = "NIH", url = "", prioridad = 1),
        RecomendacionEntity(id = 3, situacionId = 3, recomendacion = "Dar instrucciones claras y verificar que comprendió la actividad", persona = "Docente", fuente = "Understood", url = "", prioridad = 1),
        RecomendacionEntity(id = 4, situacionId = 4, recomendacion = "Permitir pausas breves de movimiento", persona = "Padre / Docente", fuente = "NIH + Understood", url = "", prioridad = 1),
        RecomendacionEntity(id = 5, situacionId = 5, recomendacion = "Utilizar apoyo práctico para organizar tareas y actividades", persona = "Padre / Docente", fuente = "NIH + Understood", url = "", prioridad = 1),
        RecomendacionEntity(id = 6, situacionId = 6, recomendacion = "Dividir las instrucciones en pasos sencillos", persona = "Docente", fuente = "Understood", url = "", prioridad = 1),
        RecomendacionEntity(id = 7, situacionId = 7, recomendacion = "Dividir la tarea en pasos pequeños y comenzar con una acción concreta", persona = "Padre / Docente", fuente = "Understood", url = "", prioridad = 1),
        RecomendacionEntity(id = 8, situacionId = 8, recomendacion = "Acompañar durante el trabajo y establecer pausas breves", persona = "Padre / Docente", fuente = "NIH + Understood", url = "", prioridad = 1),
        RecomendacionEntity(id = 9, situacionId = 9, recomendacion = "Utilizar recordatorios claros y apoyo durante la actividad", persona = "Padre / Docente", fuente = "NIH", url = "", prioridad = 1),
        RecomendacionEntity(id = 10, situacionId = 10, recomendacion = "Utilizar una rutina visible y anticipar las actividades", persona = "Padre / Docente", fuente = "Understood + KidsHealth", url = "", prioridad = 1),
        RecomendacionEntity(id = 11, situacionId = 11, recomendacion = "Avisar con anticipación antes de realizar el cambio", persona = "Padre / Docente", fuente = "KidsHealth + Understood", url = "", prioridad = 1),
        RecomendacionEntity(id = 12, situacionId = 12, recomendacion = "Mantener una actitud calmada y ayudarle a expresar lo que siente", persona = "Padre / Docente", fuente = "KidsHealth + NIH", url = "", prioridad = 1),
        RecomendacionEntity(id = 13, situacionId = 13, recomendacion = "Dar espacio para recuperar la calma antes de hablar sobre lo ocurrido", persona = "Padre", fuente = "KidsHealth", url = "", prioridad = 1),
        RecomendacionEntity(id = 14, situacionId = 14, recomendacion = "Ayudarle a identificar y expresar sus emociones con palabras", persona = "Padre / Docente", fuente = "KidsHealth", url = "", prioridad = 1),
        RecomendacionEntity(id = 15, situacionId = 15, recomendacion = "Establecer reglas claras y reforzar positivamente el comportamiento adecuado", persona = "Padre / Docente", fuente = "Understood + KidsHealth", url = "", prioridad = 1),
        RecomendacionEntity(id = 16, situacionId = 16, recomendacion = "Mantener reglas claras y enseñar alternativas para responder", persona = "Padre / Docente", fuente = "Understood + KidsHealth", url = "", prioridad = 1),
        RecomendacionEntity(id = 17, situacionId = 17, recomendacion = "Mantener la calma, establecer límites claros y ofrecer alternativas seguras", persona = "Padre", fuente = "KidsHealth", url = "", prioridad = 1),
        RecomendacionEntity(id = 18, situacionId = 18, recomendacion = "Incorporar actividad física o pausas activas", persona = "Padre / Docente", fuente = "KidsHealth", url = "", prioridad = 1),
        RecomendacionEntity(id = 19, situacionId = 19, recomendacion = "Considerar el descanso dentro del seguimiento diario", persona = "Padre", fuente = "Understood + KidsHealth", url = "", prioridad = 1),
        RecomendacionEntity(id = 20, situacionId = 20, recomendacion = "Revisar los hábitos de descanso y observar su relación con el comportamiento", persona = "Padre / Docente", fuente = "Understood + KidsHealth", url = "", prioridad = 1),
        RecomendacionEntity(id = 21, situacionId = 21, recomendacion = "Reconocer específicamente el logro y el esfuerzo realizado", persona = "Padre / Docente", fuente = "KidsHealth", url = "", prioridad = 1),
        RecomendacionEntity(id = 22, situacionId = 22, recomendacion = "Reconocer la estrategia utilizada y reforzar positivamente el comportamiento", persona = "Padre / Docente", fuente = "KidsHealth", url = "", prioridad = 1),
        RecomendacionEntity(id = 23, situacionId = 23, recomendacion = "Reconocer el cumplimiento y reforzar el hábito", persona = "Padre", fuente = "KidsHealth", url = "", prioridad = 1),
        RecomendacionEntity(id = 24, situacionId = 24, recomendacion = "Reconocer el esfuerzo y la estrategia que ayudó a mantener la atención", persona = "Padre / Docente", fuente = "KidsHealth", url = "", prioridad = 1)
    )
}