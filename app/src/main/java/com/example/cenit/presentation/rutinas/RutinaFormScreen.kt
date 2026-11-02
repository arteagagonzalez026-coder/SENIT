package com.example.cenit.presentation.rutinas

import android.app.TimePickerDialog
import android.content.Context
import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.cenit.data.local.entity.CategoriaRutina
import com.example.cenit.data.local.entity.DiasSemana

private val ETIQUETAS_DIAS_CORTAS = listOf("Lu", "Ma", "Mi", "Ju", "Vi", "Sá", "Do")
private val OPCIONES_AVISO = listOf(0, 5, 10, 15, 30)

@Composable
fun RutinaFormScreen(
    onTerminado: () -> Unit,
    onVolver: () -> Unit,
    viewModel: RutinaFormViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsState()
    val evento by viewModel.eventos.collectAsState()
    val context = LocalContext.current
    var mostrarSelectorSituacion by remember { mutableStateOf(false) }
    var mostrarConfirmacionEliminar by remember { mutableStateOf(false) }

    LaunchedEffect(evento) {
        if (evento is RutinaFormEvent.Terminado) {
            onTerminado()
            viewModel.eventoConsumido()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (estado.cargando) {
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
                    if (estado.esEdicion) "Editar rutina" else "Nueva rutina",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(20.dp))

                // --- Nombre ---
                Etiqueta("Nombre")
                OutlinedTextField(
                    value = estado.nombre,
                    onValueChange = viewModel::onNombreChange,
                    placeholder = { Text("Ej. Desayuno, hacer la tarea…") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = coloresCampo(),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(20.dp))

                // --- Categoría ---
                Etiqueta("Categoría")
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    CategoriaRutina.todas.forEach { categoria ->
                        FilterChip(
                            selected = estado.categoria == categoria,
                            onClick = { viewModel.onCategoriaChange(categoria) },
                            label = { Text(categoria) },
                            colors = coloresChip()
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                // --- Hora de inicio ---
                Etiqueta("Horario")
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(12.dp))
                        .clickable {
                            mostrarSelectorHora(context, estado.horaInicioMinutos, viewModel::onHoraChange)
                        }
                        .padding(16.dp)
                ) {
                    Icon(
                        Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Hora de inicio",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        formatearHora(estado.horaInicioMinutos),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(Modifier.height(8.dp))

                // --- Duración ---
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(12.dp))
                        .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp)
                ) {
                    Text(
                        "Duración",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { viewModel.onDuracionChange(estado.duracionMinutos - 5) }) {
                        Icon(
                            Icons.Filled.Remove,
                            contentDescription = "Menos tiempo",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        "${estado.duracionMinutos} min",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = { viewModel.onDuracionChange(estado.duracionMinutos + 5) }) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = "Más tiempo",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                // --- Días de repetición ---
                Etiqueta("Se repite")
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ETIQUETAS_DIAS_CORTAS.forEachIndexed { indice, letra ->
                        val activo = ((estado.diasSemana shr indice) and 1) == 1
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (activo) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceContainerHighest
                                )
                                .clickable { viewModel.onToggleDia(indice) }
                        ) {
                            Text(
                                letra,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (activo) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { viewModel.onDiasChange(DiasSemana.TODOS) }) {
                        Text("Todos los días", style = MaterialTheme.typography.labelSmall)
                    }
                    TextButton(onClick = { viewModel.onDiasChange(DiasSemana.ENTRE_SEMANA) }) {
                        Text("Entre semana", style = MaterialTheme.typography.labelSmall)
                    }
                    TextButton(onClick = { viewModel.onDiasChange(DiasSemana.FIN_DE_SEMANA) }) {
                        Text("Fin de semana", style = MaterialTheme.typography.labelSmall)
                    }
                }

                Spacer(Modifier.height(12.dp))

                // --- Prioridad ---
                FilaSwitch("Marcar como importante", estado.importante, viewModel::onImportanteChange)

                Spacer(Modifier.height(20.dp))

                // --- Notificaciones ---
                Etiqueta("Notificaciones")
                FilaSwitch(
                    "Recordar al iniciar la actividad",
                    estado.recordarAlInicio,
                    viewModel::onRecordarAlInicioChange
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Aviso anticipado",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    OPCIONES_AVISO.forEach { minutos ->
                        FilterChip(
                            selected = estado.avisoAnticipadoMinutos == minutos,
                            onClick = { viewModel.onAvisoChange(minutos) },
                            label = { Text(if (minutos == 0) "Sin aviso" else "$minutos min antes") },
                            colors = coloresChip()
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                // --- Situación relacionada ---
                Etiqueta("Situación relacionada (opcional)")
                val situacionElegida = estado.situaciones.firstOrNull { it.id == estado.situacionId }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(12.dp))
                        .clickable { mostrarSelectorSituacion = true }
                        .padding(16.dp)
                ) {
                    Text(
                        situacionElegida?.descripcion ?: "Ninguna",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (situacionElegida != null) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "Cambiar",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Si marcas esta rutina como pospuesta, podrás registrar esta situación con un toque y ver su recomendación.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (estado.error != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        estado.error ?: "",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = viewModel::guardar,
                    enabled = !estado.guardando,
                    shape = RoundedCornerShape(100),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text("Guardar rutina", style = MaterialTheme.typography.labelMedium)
                }

                if (estado.esEdicion) {
                    Spacer(Modifier.height(8.dp))
                    TextButton(
                        onClick = { mostrarConfirmacionEliminar = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Eliminar rutina",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
                Box(modifier = Modifier.navigationBarsPadding())
            }
        }
    }

    if (mostrarSelectorSituacion) {
        AlertDialog(
            onDismissRequest = { mostrarSelectorSituacion = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = { Text("Situación relacionada", color = MaterialTheme.colorScheme.onSurface) },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    item {
                        Text(
                            "Ninguna",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.onSituacionChange(null)
                                    mostrarSelectorSituacion = false
                                }
                                .padding(vertical = 12.dp)
                        )
                    }
                    items(estado.situaciones, key = { it.id }) { situacion ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.onSituacionChange(situacion.id)
                                    mostrarSelectorSituacion = false
                                }
                                .padding(vertical = 10.dp)
                        ) {
                            Text(
                                situacion.descripcion,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                situacion.categoria,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarSelectorSituacion = false }) {
                    Text("Cerrar", color = MaterialTheme.colorScheme.primary)
                }
            }
        )
    }

    if (mostrarConfirmacionEliminar) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmacionEliminar = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = { Text("¿Eliminar rutina?", color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Text(
                    "Se borrará también su historial de cumplimiento y se cancelarán sus recordatorios.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    mostrarConfirmacionEliminar = false
                    viewModel.eliminar()
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarConfirmacionEliminar = false }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

private fun mostrarSelectorHora(context: Context, minutosActuales: Int, alElegir: (Int) -> Unit) {
    TimePickerDialog(
        context,
        { _, hora, minuto -> alElegir(hora * 60 + minuto) },
        minutosActuales / 60,
        minutosActuales % 60,
        DateFormat.is24HourFormat(context)
    ).show()
}

@Composable
private fun Etiqueta(texto: String) {
    Text(
        texto,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun FilaSwitch(texto: String, activo: Boolean, alCambiar: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(12.dp))
            .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
    ) {
        Text(
            texto,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = activo,
            onCheckedChange = alCambiar,
            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.secondary)
        )
    }
}

@Composable
private fun coloresCampo() = OutlinedTextFieldDefaults.colors(
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
    unfocusedBorderColor = MaterialTheme.colorScheme.surfaceContainer
)

@Composable
private fun coloresChip() = FilterChipDefaults.filterChipColors(
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    selectedContainerColor = MaterialTheme.colorScheme.primary,
    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
)
