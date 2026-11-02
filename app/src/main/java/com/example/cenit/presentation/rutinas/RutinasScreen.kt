package com.example.cenit.presentation.rutinas

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.cenit.data.local.entity.EstadoRutina

@Composable
fun RutinasScreen(
    onVolver: () -> Unit,
    onNuevaRutina: () -> Unit,
    onEditarRutina: (rutinaId: Long) -> Unit,
    onIrARecomendacion: (situacionId: Long) -> Unit,
    viewModel: RutinasViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val evento by viewModel.eventos.collectAsState()
    val context = LocalContext.current

    // Android 13+ exige pedir permiso para mostrar notificaciones.
    val lanzadorPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            lanzadorPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(evento) {
        val actual = evento
        if (actual is RutinasEvent.IrARecomendacion) {
            onIrARecomendacion(actual.situacionId)
            viewModel.eventoConsumido()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (uiState.cargando) {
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

                Text(
                    "RUTINAS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    "Rutinas de hoy",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    uiState.fechaTexto,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(20.dp))

                // --- Avance del día ---
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(24.dp))
                        .padding(20.dp)
                ) {
                    if (uiState.total == 0) {
                        Text(
                            "Hoy no hay rutinas programadas. Crea la primera con el botón de abajo.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    "PROGRESO DE HOY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    when {
                                        uiState.completadas == uiState.total -> "¡Todo completado!"
                                        uiState.completadas == 0 -> "Empecemos el día"
                                        else -> "¡Vas muy bien!"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    "${uiState.completadas} de ${uiState.total} completadas",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Text(
                                "${uiState.porcentaje}%",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { uiState.porcentaje / 100f },
                            color = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = onNuevaRutina,
                    shape = RoundedCornerShape(100),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Nueva rutina", style = MaterialTheme.typography.labelMedium)
                }

                Spacer(Modifier.height(24.dp))

                // --- Rutinas de hoy ---
                uiState.items.forEach { item ->
                    TarjetaRutina(
                        item = item,
                        onEstado = { estado -> viewModel.marcarEstado(item.rutina.id, estado) },
                        onEditar = { onEditarRutina(item.rutina.id) },
                        onRegistrarSituacion = { viewModel.registrarSituacionRelacionada(item) }
                    )
                }

                // --- Otras rutinas (no son de hoy) ---
                if (uiState.otras.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "OTRAS RUTINAS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    uiState.otras.forEach { rutina ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(12.dp))
                                .clickable { onEditarRutina(rutina.id) }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    rutina.nombre,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    "${formatearHora(rutina.horaInicioMinutos)} · ${descripcionDias(rutina.diasSemana)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = "Editar rutina",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
                Box(modifier = Modifier.navigationBarsPadding())
            }
        }
    }
}

@Composable
private fun TarjetaRutina(
    item: RutinaItem,
    onEstado: (String) -> Unit,
    onEditar: () -> Unit,
    onRegistrarSituacion: () -> Unit
) {
    val completada = item.estado == EstadoRutina.COMPLETADA

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    rangoHorario(item.rutina.horaInicioMinutos, item.rutina.duracionMinutos),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (item.rutina.importante) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = "Importante",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        item.rutina.nombre,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (completada) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface,
                        textDecoration = if (completada) TextDecoration.LineThrough else null
                    )
                }
            }
            IconButton(onClick = onEditar) {
                Icon(
                    Icons.Filled.Edit,
                    contentDescription = "Editar rutina",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            "${item.rutina.categoria} · ${item.rutina.duracionMinutos} min",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            ChipEstado(
                "Completada", item.estado == EstadoRutina.COMPLETADA,
                MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.onSecondary
            ) { onEstado(EstadoRutina.COMPLETADA) }
            ChipEstado(
                "Pendiente", item.estado == EstadoRutina.PENDIENTE,
                MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary
            ) { onEstado(EstadoRutina.PENDIENTE) }
            ChipEstado(
                "Pospuesta", item.estado == EstadoRutina.POSPUESTA,
                MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.onTertiary
            ) { onEstado(EstadoRutina.POSPUESTA) }
        }

        // Relación con situaciones: si se pospuso, se puede registrar la situación ligada.
        val situacion = item.situacionRelacionada
        if (situacion != null && item.estado == EstadoRutina.POSPUESTA) {
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onRegistrarSituacion) {
                Text(
                    "Registrar: ${situacion.descripcion}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun RowScope.ChipEstado(
    texto: String,
    seleccionado: Boolean,
    colorSeleccion: Color,
    colorTexto: Color,
    onClick: () -> Unit
) {
    FilterChip(
        selected = seleccionado,
        onClick = onClick,
        label = { Text(texto, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = colorSeleccion,
            selectedLabelColor = colorTexto
        ),
        modifier = Modifier.weight(1f)
    )
}
