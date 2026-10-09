package com.example.cenit.presentation.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.cenit.data.local.entity.PerfilEntity
import androidx.compose.foundation.layout.width
@Composable
fun PerfilSelectionScreen(
    onPerfilSeleccionado: (perfilId: Long) -> Unit,
    viewModel: PerfilSelectionViewModel = hiltViewModel()
) {
    val perfiles by viewModel.perfiles.collectAsState()
    val formulario by viewModel.formulario.collectAsState()
    val evento by viewModel.eventos.collectAsState()

    LaunchedEffect(evento) {
        val eventoActual = evento
        if (eventoActual is PerfilEvent.PerfilSeleccionado) {
            onPerfilSeleccionado(eventoActual.perfilId)
            viewModel.eventoConsumido()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(Modifier.height(48.dp))

            Text(
                text = "¿A quién vamos a acompañar hoy?",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Elige un perfil o agrega uno nuevo",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(24.dp))

            if (perfiles.isEmpty()) {
                Text(
                    text = "Aún no has agregado ningún perfil. Toca \"Agregar niño\" para crear el primero.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(perfiles, key = { it.id }) { perfil ->
                        PerfilCard(
                            perfil = perfil,
                            onClick = { viewModel.seleccionarPerfil(perfil.id) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = viewModel::abrirFormulario,
                shape = RoundedCornerShape(100),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Agregar niño", style = MaterialTheme.typography.labelMedium)
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    if (formulario.mostrandoFormulario) {
        NuevoPerfilDialog(
            estado = formulario,
            onNombreChange = viewModel::onNombreChange,
            onEdadChange = viewModel::onEdadChange,
            onGradoChange = viewModel::onGradoChange,
            onConfirmar = viewModel::guardarNuevoPerfil,
            onCancelar = viewModel::cerrarFormulario
        )
    }
}

@Composable
private fun PerfilCard(perfil: PerfilEntity, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
        ) {
            Icon(
                Icons.Filled.ChildCare,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary
            )
        }
        Spacer(Modifier.width(16.dp))
        Column {
            Text(
                text = perfil.nombre,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${perfil.edad} años · ${perfil.grado}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun NuevoPerfilDialog(
    estado: NuevoPerfilUiState,
    onNombreChange: (String) -> Unit,
    onEdadChange: (String) -> Unit,
    onGradoChange: (String) -> Unit,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        title = { Text("Nuevo perfil", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column {
                OutlinedTextField(
                    value = estado.nombre,
                    onValueChange = onNombreChange,
                    label = { Text("Nombre del niño") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = estado.edad,
                    onValueChange = onEdadChange,
                    label = { Text("Edad") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = estado.grado,
                    onValueChange = onGradoChange,
                    label = { Text("Grado escolar") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (estado.error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = estado.error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirmar) {
                Text("Guardar", color = MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}
