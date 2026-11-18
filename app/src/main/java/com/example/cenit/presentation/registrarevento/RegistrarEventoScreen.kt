package com.example.cenit.presentation.registrarevento

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.cenit.data.local.entity.SituacionEntity

// Orden en que se muestran las categorías (las que no estén aquí van al final).
private val ORDEN_CATEGORIAS = listOf(
    "Atención", "Organización", "Tareas", "Rutinas", "Transiciones",
    "Regulación emocional", "Conducta", "Movimiento", "Sueño", "Positivo"
)

private fun iconoDeCategoria(categoria: String): ImageVector = when (categoria) {
    "Atención" -> Icons.Filled.Visibility
    "Organización" -> Icons.Filled.GridView
    "Tareas" -> Icons.Filled.Assignment
    "Rutinas" -> Icons.Filled.Repeat
    "Transiciones" -> Icons.Filled.SwapHoriz
    "Regulación emocional" -> Icons.Filled.Mood
    "Conducta" -> Icons.Filled.Psychology
    "Movimiento" -> Icons.Filled.Bolt
    "Sueño" -> Icons.Filled.Bedtime
    "Positivo" -> Icons.Filled.Star
    else -> Icons.Filled.Info
}

@Composable
private fun colorDeCategoria(categoria: String): Color = when (categoria) {
    "Atención", "Tareas", "Sueño" -> MaterialTheme.colorScheme.primary
    "Organización", "Transiciones", "Conducta" -> MaterialTheme.colorScheme.tertiary
    "Rutinas", "Movimiento", "Positivo" -> MaterialTheme.colorScheme.secondary
    "Regulación emocional" -> MaterialTheme.colorScheme.error
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
fun RegistrarEventoScreen(
    onEventoGuardado: (situacionId: Long) -> Unit,
    viewModel: RegistrarEventoViewModel = hiltViewModel()
) {
    val agrupadas by viewModel.situacionesAgrupadas.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val evento by viewModel.eventos.collectAsState()
    var categoriaExpandida by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(evento) {
        val eventoActual = evento
        if (eventoActual is RegistrarEventoEvent.EventoGuardado) {
            onEventoGuardado(eventoActual.situacionId)
            viewModel.eventoConsumido()
        }
    }

    val categorias = remember(agrupadas) {
        agrupadas.sortedBy {
            val posicion = ORDEN_CATEGORIAS.indexOf(it.categoria)
            if (posicion == -1) Int.MAX_VALUE else posicion
        }
    }
    val seleccion = uiState.situacionSeleccionada

    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BarraGuardar(
                seleccion = seleccion,
                guardando = uiState.guardando,
                error = uiState.error,
                onGuardar = viewModel::guardar
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(16.dp))

            Text(
                "Registrar evento",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "¿Qué está pasando ahora mismo? Abre una categoría y elige la situación que mejor lo describe.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(20.dp))

            if (categorias.isEmpty()) {
                Text(
                    "Cargando situaciones…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            categorias.forEach { grupo ->
                CategoriaAcordeon(
                    grupo = grupo,
                    expandida = categoriaExpandida == grupo.categoria,
                    seleccionId = seleccion?.id,
                    onToggle = {
                        categoriaExpandida =
                            if (categoriaExpandida == grupo.categoria) null else grupo.categoria
                    },
                    onElegir = viewModel::onSeleccionarSituacion
                )
                Spacer(Modifier.height(10.dp))
            }

            if (seleccion != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "Observación corta (opcional)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = uiState.observacion,
                    onValueChange = viewModel::onObservacionChange,
                    placeholder = { Text("Escribe detalles adicionales aquí...") },
                    minLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        unfocusedBorderColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun CategoriaAcordeon(
    grupo: SituacionesAgrupadas,
    expandida: Boolean,
    seleccionId: Long?,
    onToggle: () -> Unit,
    onElegir: (SituacionEntity) -> Unit
) {
    val color = colorDeCategoria(grupo.categoria)
    val elegidaAqui = grupo.situaciones.firstOrNull { it.id == seleccionId }
    val cantidad = grupo.situaciones.size

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        // --- Cabecera: toca para abrir o cerrar ---
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .background(color.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
            ) {
                Icon(iconoDeCategoria(grupo.categoria), contentDescription = null, tint = color)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    grupo.categoria,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = elegidaAqui?.descripcion
                        ?: if (cantidad == 1) "1 situación" else "$cantidad situaciones",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (elegidaAqui != null) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = if (expandida) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = if (expandida) "Cerrar categoría" else "Abrir categoría",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // --- Situaciones de la categoría ---
        AnimatedVisibility(visible = expandida) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
            ) {
                grupo.situaciones.forEach { situacion ->
                    val seleccionada = situacion.id == seleccionId
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (seleccionada) color.copy(alpha = 0.18f)
                                else MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                            .clickable { onElegir(situacion) }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        if (seleccionada) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = "Seleccionada",
                                tint = color,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .border(2.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                situacion.descripcion,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                situacion.contexto,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BarraGuardar(
    seleccion: SituacionEntity?,
    guardando: Boolean,
    error: String?,
    onGuardar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(
            text = seleccion?.let { "Seleccionada: ${it.descripcion}" }
                ?: "Elige una situación para continuar",
            style = MaterialTheme.typography.labelSmall,
            color = if (seleccion != null) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (error != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                error,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onGuardar,
            enabled = seleccion != null && !guardando,
            shape = RoundedCornerShape(100),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Guardar evento", style = MaterialTheme.typography.labelMedium)
        }
    }
}
