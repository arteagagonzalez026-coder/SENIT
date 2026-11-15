package com.example.cenit.pdf

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.cenit.presentation.progreso.CategoriaFrecuente
import com.example.cenit.presentation.progreso.DiaProgreso
import com.example.cenit.presentation.progreso.EventoReciente
import com.example.cenit.presentation.progreso.ProgresoUiState
import java.io.OutputStream
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private const val ANCHO_PAGINA = 595
private const val ALTO_PAGINA = 842
private const val MARGEN = 40f
private const val ANCHO_UTIL = 515f
private const val LIMITE_INFERIOR = 796f

private val AZUL_OSCURO = Color.parseColor("#031427")
private val AZUL_CLARO = Color.parseColor("#ADC6FF")
private val VERDE = Color.parseColor("#00A572")
private val AMBAR = Color.parseColor("#CA8100")
private val TEXTO = Color.parseColor("#1B2433")
private val GRIS = Color.parseColor("#5B6475")
private val GRIS_CLARO = Color.parseColor("#C2C6D6")
private val FONDO_SUAVE = Color.parseColor("#F1F4F9")
private val LINEA = Color.parseColor("#D9DEE8")

private fun pincel(color: Int): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }

private fun trazo(): Paint = pincel(LINEA).apply { strokeWidth = 0.8f }

private fun texto(tamano: Float, color: Int, negrita: Boolean = false): TextPaint =
    TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = tamano
        this.color = color
        typeface = if (negrita) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
    }

/** Genera el PDF del resumen semanal de Progreso, sin librerías externas (PdfDocument de Android). */
object ResumenSemanalPdf {

    fun generar(
        salida: OutputStream,
        nombrePerfil: String,
        estado: ProgresoUiState,
        desde: LocalDate,
        hasta: LocalDate
    ) {
        val documento = Documento()
        try {
            val formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy")
            val generado = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))

            documento.encabezado(
                perfil = nombrePerfil.take(30),
                rango = "Del ${desde.format(formatoFecha)} al ${hasta.format(formatoFecha)}",
                generado = generado
            )

            documento.seccion("Resumen de la semana")
            documento.tarjetas(
                listOf(
                    "EVENTOS" to estado.totalEventos.toString(),
                    "POSITIVOS" to "${estado.porcentajePositivos}%",
                    "SUEÑO PROMEDIO" to (estado.promedioSueno?.let { "%.1f h".format(it) } ?: "—")
                )
            )

            documento.seccion("Actividad por día")
            documento.graficaSemanal(estado.dias, estado.maxEventosDia)

            if (estado.categorias.isNotEmpty()) {
                documento.seccion("Categorías más frecuentes")
                documento.categorias(estado.categorias)
            }

            documento.seccion("Lo que muestran los registros")
            documento.parrafo(estado.insight, texto(10.5f, TEXTO))
            documento.parrafo(
                "Es una referencia basada solo en lo que se registró. No es un diagnóstico ni reemplaza la valoración de un profesional.",
                texto(9f, GRIS)
            )

            documento.seccion("Detalle de eventos de la semana")
            if (estado.eventosSemana.isEmpty()) {
                documento.parrafo("No hay eventos registrados en esta semana.", texto(10f, GRIS))
            } else {
                documento.eventos(estado.eventosSemana)
            }

            documento.terminar(salida)
        } finally {
            documento.cerrar()
        }
    }
}

private class Documento {
    private val pdf = PdfDocument()
    private var pagina: PdfDocument.Page? = null
    private var numeroPagina = 0
    private lateinit var canvas: Canvas
    private var y = MARGEN

    init {
        nuevaPagina()
    }

    private fun nuevaPagina() {
        cerrarPagina()
        numeroPagina += 1
        val info = PdfDocument.PageInfo.Builder(ANCHO_PAGINA, ALTO_PAGINA, numeroPagina).create()
        val nueva = pdf.startPage(info)
        pagina = nueva
        canvas = nueva.canvas
        y = MARGEN
    }

    private fun cerrarPagina() {
        val actual = pagina ?: return
        dibujarPie()
        pdf.finishPage(actual)
        pagina = null
    }

    private fun asegurarEspacio(altura: Float) {
        if (y + altura > LIMITE_INFERIOR) nuevaPagina()
    }

    private fun dibujarPie() {
        val pie = texto(8f, GRIS)
        canvas.drawLine(MARGEN, 806f, ANCHO_PAGINA - MARGEN, 806f, trazo())
        canvas.drawText(
            "CENIT · Referencia basada en los registros del cuidador. No es un diagnóstico.",
            MARGEN, 822f, pie
        )
        val etiqueta = "Página $numeroPagina"
        canvas.drawText(etiqueta, ANCHO_PAGINA - MARGEN - pie.measureText(etiqueta), 822f, pie)
    }

    fun terminar(salida: OutputStream) {
        cerrarPagina()
        pdf.writeTo(salida)
    }

    fun cerrar() {
        pdf.close()
    }

    fun encabezado(perfil: String, rango: String, generado: String) {
        canvas.drawRect(0f, 0f, ANCHO_PAGINA.toFloat(), 98f, pincel(AZUL_OSCURO))
        canvas.drawText("CENIT", MARGEN, 44f, texto(24f, AZUL_CLARO, true))
        canvas.drawText("Resumen semanal de seguimiento", MARGEN, 66f, texto(12f, Color.WHITE))

        val negrita = texto(11f, Color.WHITE, true)
        val suave = texto(9.5f, GRIS_CLARO)
        val textoPerfil = "Perfil: $perfil"
        val textoGenerado = "Generado: $generado"
        canvas.drawText(textoPerfil, ANCHO_PAGINA - MARGEN - negrita.measureText(textoPerfil), 44f, negrita)
        canvas.drawText(rango, ANCHO_PAGINA - MARGEN - suave.measureText(rango), 62f, suave)
        canvas.drawText(textoGenerado, ANCHO_PAGINA - MARGEN - suave.measureText(textoGenerado), 78f, suave)
        y = 98f + 14f
    }

    fun seccion(titulo: String) {
        asegurarEspacio(46f)
        y += 14f
        canvas.drawText(titulo, MARGEN, y + 12f, texto(13f, AZUL_OSCURO, true))
        y += 22f
        canvas.drawLine(MARGEN, y, MARGEN + ANCHO_UTIL, y, trazo())
        y += 10f
    }

    fun parrafo(
        contenido: String,
        paint: TextPaint,
        x: Float = MARGEN,
        ancho: Float = ANCHO_UTIL,
        despues: Float = 6f
    ) {
        val layout = StaticLayout.Builder
            .obtain(contenido, 0, contenido.length, paint, ancho.toInt())
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2f, 1f)
            .build()
        asegurarEspacio(layout.height.toFloat())
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        y += layout.height + despues
    }

    fun tarjetas(datos: List<Pair<String, String>>) {
        val separacion = 10f
        val ancho = (ANCHO_UTIL - separacion * (datos.size - 1)) / datos.size
        val alto = 58f
        asegurarEspacio(alto)
        datos.forEachIndexed { indice, (titulo, valor) ->
            val x = MARGEN + indice * (ancho + separacion)
            canvas.drawRoundRect(RectF(x, y, x + ancho, y + alto), 10f, 10f, pincel(FONDO_SUAVE))
            canvas.drawText(titulo, x + 12f, y + 20f, texto(8.5f, GRIS, true))
            canvas.drawText(valor, x + 12f, y + 44f, texto(20f, TEXTO, true))
        }
        y += alto + 6f
    }

    private fun textoCentrado(contenido: String, centroX: Float, baseY: Float, paint: TextPaint) {
        canvas.drawText(contenido, centroX - paint.measureText(contenido) / 2f, baseY, paint)
    }

    fun graficaSemanal(dias: List<DiaProgreso>, maximoEventos: Int) {
        val altoGrafica = 110f
        asegurarEspacio(altoGrafica + 76f)

        val columna = ANCHO_UTIL / dias.size
        val anchoBarra = 26f
        val tope = maxOf(maximoEventos, 1)
        val baseY = y + 16f + altoGrafica

        canvas.drawLine(MARGEN, baseY, MARGEN + ANCHO_UTIL, baseY, trazo())

        dias.forEachIndexed { indice, dia ->
            val centro = MARGEN + columna * indice + columna / 2f
            val izquierda = centro - anchoBarra / 2f
            val altoPositivos = altoGrafica * dia.positivos / tope
            val altoOtros = altoGrafica * dia.otros / tope

            if (altoPositivos > 0f) {
                canvas.drawRect(izquierda, baseY - altoPositivos, izquierda + anchoBarra, baseY, pincel(VERDE))
            }
            if (altoOtros > 0f) {
                canvas.drawRect(
                    izquierda, baseY - altoPositivos - altoOtros,
                    izquierda + anchoBarra, baseY - altoPositivos, pincel(AMBAR)
                )
            }

            val total = dia.positivos + dia.otros
            if (total > 0) {
                textoCentrado(total.toString(), centro, baseY - altoPositivos - altoOtros - 4f, texto(9f, TEXTO, true))
            }
            textoCentrado("${dia.etiqueta} ${dia.fecha.dayOfMonth}", centro, baseY + 14f, texto(9f, TEXTO, true))
            textoCentrado(dia.estadoAnimo ?: "—", centro, baseY + 26f, texto(8f, GRIS))
        }

        y = baseY + 38f
        canvas.drawRect(MARGEN, y, MARGEN + 8f, y + 8f, pincel(VERDE))
        canvas.drawText("Positivos", MARGEN + 13f, y + 8f, texto(9f, GRIS))
        canvas.drawRect(MARGEN + 85f, y, MARGEN + 93f, y + 8f, pincel(AMBAR))
        canvas.drawText("Otros eventos", MARGEN + 98f, y + 8f, texto(9f, GRIS))
        y += 18f

        parrafo(
            "Debajo de cada día aparece el estado de ánimo registrado al iniciar el día.",
            texto(8.5f, GRIS),
            despues = 4f
        )
    }

    fun categorias(lista: List<CategoriaFrecuente>) {
        val maximo = lista.maxOfOrNull { it.total } ?: 1
        val anchoMaximo = 260f
        lista.forEach { categoria ->
            asegurarEspacio(22f)
            val xBarra = MARGEN + 150f
            val ancho = anchoMaximo * categoria.total / maximo
            canvas.drawText(categoria.categoria, MARGEN, y + 10f, texto(10f, TEXTO))
            canvas.drawRoundRect(
                RectF(xBarra, y + 2f, xBarra + ancho, y + 12f), 4f, 4f,
                pincel(if (categoria.positiva) VERDE else AMBAR)
            )
            canvas.drawText(categoria.total.toString(), xBarra + ancho + 8f, y + 11f, texto(10f, GRIS, true))
            y += 22f
        }
    }

    fun eventos(lista: List<EventoReciente>) {
        val paint = texto(10f, TEXTO)
        val anchoTexto = ANCHO_UTIL - 90f
        lista.forEach { evento ->
            val layout = StaticLayout.Builder
                .obtain(evento.descripcion, 0, evento.descripcion.length, paint, anchoTexto.toInt())
                .build()
            val alto = maxOf(layout.height.toFloat(), 12f) + 8f
            asegurarEspacio(alto)

            canvas.drawCircle(MARGEN + 4f, y + 6f, 3.5f, pincel(if (evento.positivo) VERDE else AMBAR))
            canvas.drawText(evento.momento, MARGEN + 14f, y + 10f, texto(9f, GRIS))
            canvas.save()
            canvas.translate(MARGEN + 90f, y)
            layout.draw(canvas)
            canvas.restore()
            y += alto
        }
    }
}
