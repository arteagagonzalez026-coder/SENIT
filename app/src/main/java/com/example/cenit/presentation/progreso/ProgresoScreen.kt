package com.example.cenit.presentation.progreso

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun ProgresoScreen(
    onVolver: () -> Unit,
    viewModel: ProgresoViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val generando by viewModel.generandoPdf.collectAsState()
    val evento by viewModel.eventos.collectAsState()
    val context = LocalContext.current

    // Abre el diálogo del sistema "Guardar como": no necesita permisos de almacenamiento.
    val lanzadorPdf = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { destino ->
        if (destino != null) viewModel.guardarPdf(destino)
    }

    LaunchedEffect(evento) {
        when (evento) {
            ProgresoEvent.PdfGuardado ->
                Toast.makeText(context, "PDF guardado", Toast.LENGTH_LONG).show()
            ProgresoEvent.PdfError ->
                Toast.makeText(context, "No se pudo guardar el PDF", Toast.LENGTH_LONG).show()
            null -> return@LaunchedEffect
        }
        viewModel.eventoConsumido()
    }

    val actual = uiState.actual
    val anterior = uiState.anterior

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (uiState.cargando || actual == null || anterior == null) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(Modifier.height(8.dp))

                IconButton(onClick = onVolver) {
                    Icon(
                        Icons.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // ===================== ESTA SEMANA =====================
                Text(
                    "ESTA SEMANA",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    "Tu progreso",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    actual.rangoTexto,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(16.dp))

                BotonPdf(
                    texto = "Descargar resumen en PDF",
                    generando = generando,
                    destacado = true,
                    onClick = {
                        lanzadorPdf.launch(viewModel.nombreArchivoSugerido(SemanaPdf.ACTUAL))
                    }
                )

                Spacer(Modifier.height(20.dp))

                TarjetaGrafica(actual)

                Spacer(Modifier.height(12.dp))

                FilaDatos(actual)

                if (actual.categorias.isNotEmpty()) {
                    Spacer(Modifier.height(24.dp))
                    BloqueCategorias(actual.categorias)
                }

                Spacer(Modifier.height(24.dp))
                BloquePatron(actual.insight)

                if (actual.eventosSemana.isNotEmpty()) {
                    Spacer(Modifier.height(24.dp))
                    BloqueEventosRecientes(actual.eventosSemana.take(5))
                }

                // ===================== RESUMEN ANTERIOR =====================
                Spacer(Modifier.height(32.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
                Spacer(Modifier.height(24.dp))

                Text(
                    "RESUMEN ANTERIOR",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    "Semana pasada",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    anterior.rangoTexto,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(16.dp))

                val anteriorTieneDatos = anterior.totalEventos > 0 || anterior.promedioSueno != null
                if (anteriorTieneDatos) {
                    TarjetaGrafica(anterior)

                    Spacer(Modifier.height(12.dp))

                    FilaDatos(anterior)

                    if (anterior.categorias.isNotEmpty()) {
                        Spacer(Modifier.height(24.dp))
                        BloqueCategorias(anterior.categorias)
                    }

                    Spacer(Modifier.height(16.dp))

                    BotonPdf(
                        texto = "Descargar PDF de la semana anterior",
                        generando = generando,
                        destacado = false,
                        onClick = {
                            lanzadorPdf.launch(viewModel.nombreArchivoSugerido(SemanaPdf.ANTERIOR))
                        }
                    )
                } else {
                    Text(
                        "No hay registros en la semana anterior.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    )
                }

                Spacer(Modifier.height(24.dp))
                Box(modifier = Modifier.navigationBarsPadding())
            }
        }
    }
}

@Composable
private fun BotonPdf(
    texto: String,
    generando: Boolean,
    destacado: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = !generando,
        shape = RoundedCornerShape(100),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (destacado) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = if (destacado) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (generando) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(Modifier.width(10.dp))
            Text("Generando PDF…", style = MaterialTheme.typography.labelMedium)
        } else {
            Icon(Icons.Filled.Download, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(texto, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun TarjetaGrafica(semana: SemanaResumen) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        GraficaSemanal(dias = semana.dias, maxEventos = semana.maxEventosDia)
        Spacer(Modifier.height(16.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LeyendaItem("Positivos", MaterialTheme.colorScheme.secondary)
            LeyendaItem("Otros eventos", MaterialTheme.colorScheme.tertiary)
        }
    }
}

@Composable
private fun FilaDatos(semana: SemanaResumen) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        TarjetaDato(
            titulo = "EVENTOS",
            valor = "${semana.totalEventos}",
            detalle = "${semana.porcentajePositivos}% positivos"
        )
        TarjetaDato(
            titulo = "SUEÑO PROMEDIO",
            valor = semana.promedioSueno?.let { "%.1f h".format(it) } ?: "—",
            detalle = "Al iniciar el día"
        )
    }
}

@Composable
private fun BloqueCategorias(categorias: List<CategoriaFrecuente>) {
    Text(
        "CATEGORÍAS MÁS FRECUENTES",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(8.dp))

    val maximo = categorias.maxOf { it.total }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        categorias.forEachIndexed { indice, categoria ->
            if (indice > 0) Spacer(Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    categoria.categoria,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "${categoria.total}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { categoria.total / maximo.toFloat() },
                color = if (categoria.positiva) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.tertiary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )
        }
    }
}

@Composable
private fun BloquePatron(insight: String) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Icon(
            Icons.Filled.Lightbulb,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                "LO QUE MUESTRAN TUS REGISTROS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                insight,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Es una referencia basada solo en lo que registraste. No es un diagnóstico.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BloqueEventosRecientes(eventos: List<EventoReciente>) {
    Text(
        "EVENTOS RECIENTES",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(8.dp))
    eventos.forEach { evento ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(
                        if (evento.positivo) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.tertiary,
                        CircleShape
                    )
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    evento.descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    evento.momento,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun GraficaSemanal(dias: List<DiaProgreso>, maxEventos: Int) {
    val alturaMaxima = 120.dp
    val maximo = maxOf(maxEventos, 1)

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.fillMaxWidth()
    ) {
        dias.forEach { dia ->
            // Los días que todavía no llegan se ven atenuados.
            val colorEtiqueta = when {
                dia.esHoy -> MaterialTheme.colorScheme.primary
                dia.esFuturo -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    contentAlignment = Alignment.BottomCenter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(alturaMaxima)
                ) {
                    if (dia.positivos + dia.otros == 0) {
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .height(4.dp)
                                .background(
                                    if (dia.esFuturo) MaterialTheme.colorScheme.surfaceContainerHigh
                                    else MaterialTheme.colorScheme.surfaceContainerHighest,
                                    RoundedCornerShape(2.dp)
                                )
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .width(18.dp)
                                .clip(RoundedCornerShape(6.dp))
                        ) {
                            if (dia.positivos > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(alturaMaxima * dia.positivos / maximo)
                                        .background(MaterialTheme.colorScheme.secondary)
                                )
                            }
                            if (dia.otros > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(alturaMaxima * dia.otros / maximo)
                                        .background(MaterialTheme.colorScheme.tertiary)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    dia.etiqueta,
                    style = MaterialTheme.typography.labelSmall,
                    color = colorEtiqueta
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    dia.emojiAnimo ?: "·",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorEtiqueta
                )
            }
        }
    }
}

@Composable
private fun LeyendaItem(texto: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            texto,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RowScope.TarjetaDato(titulo: String, valor: String, detalle: String) {
    Column(
        modifier = Modifier
            .weight(1f)
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(
            titulo,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Text(
            valor,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            detalle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
