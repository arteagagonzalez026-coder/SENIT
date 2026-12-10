package com.example.cenit.presentation.login

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun LoginScreen(
    onLoginExitoso: (usuarioId: Long) -> Unit,
    onIrACrearCuenta: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val evento by viewModel.eventos.collectAsState()
    val focusManager = LocalFocusManager.current
    val colores = MaterialTheme.colorScheme

    var mostrarPassword by remember { mutableStateOf(false) }

    LaunchedEffect(evento) {
        val eventoActual = evento
        if (eventoActual is LoginEvent.LoginExitoso) {
            onLoginExitoso(eventoActual.usuarioId)
            viewModel.eventoConsumido()
        }
    }

    val hayError = uiState.error != null
    val formularioCompleto = uiState.correo.isNotBlank() &&
            uiState.password.isNotBlank() &&
            uiState.grado != null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colores.background)
            .systemBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ENCABEZADO
            Text(
                text = "CENIT",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color = colores.primary
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Bienvenido de nuevo",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = colores.onBackground
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Acompañando el día a día de tu hijo\ncon calma y claridad.",
                style = MaterialTheme.typography.bodyMedium,
                color = colores.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            // TARJETA DEL FORMULARIO
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = colores.surface,
                tonalElevation = 2.dp,
                shadowElevation = 6.dp
            ) {
                Column(modifier = Modifier.padding(20.dp)) {

                    Text(
                        text = "Iniciar sesión",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colores.onSurface
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "Ingresa tus datos para continuar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colores.onSurfaceVariant
                    )

                    Spacer(Modifier.height(20.dp))

                    // CORREO
                    OutlinedTextField(
                        value = uiState.correo,
                        onValueChange = viewModel::onCorreoChange,
                        label = { Text("Correo electrónico") },
                        placeholder = { Text("ejemplo@correo.com") },
                        leadingIcon = {
                            Icon(Icons.Filled.Mail, contentDescription = null)
                        },
                        isError = hayError,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(16.dp))

                    // CONTRASEÑA
                    OutlinedTextField(
                        value = uiState.password,
                        onValueChange = viewModel::onPasswordChange,
                        label = { Text("Contraseña") },
                        placeholder = { Text("Ingresa tu contraseña") },
                        leadingIcon = {
                            Icon(Icons.Filled.Lock, contentDescription = null)
                        },
                        trailingIcon = {
                            IconButton(onClick = { mostrarPassword = !mostrarPassword }) {
                                Icon(
                                    imageVector = if (mostrarPassword)
                                        Icons.Filled.VisibilityOff
                                    else
                                        Icons.Filled.Visibility,
                                    contentDescription = if (mostrarPassword)
                                        "Ocultar contraseña"
                                    else
                                        "Mostrar contraseña"
                                )
                            }
                        },
                        visualTransformation = if (mostrarPassword)
                            VisualTransformation.None
                        else
                            PasswordVisualTransformation(),
                        isError = hayError,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(16.dp))

                    // GRADO DEL ALUMNO
                    SelectorGrado(
                        gradoSeleccionado = uiState.grado,
                        onGradoSeleccionado = viewModel::onGradoChange,
                        isError = hayError && uiState.grado == null
                    )

                    // ERROR
                    if (uiState.error != null) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = uiState.error ?: "",
                            color = colores.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(Modifier.height(24.dp))

                    // BOTÓN
                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            viewModel.iniciarSesion()
                        },
                        enabled = formularioCompleto && !uiState.cargando,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        if (uiState.cargando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = colores.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Iniciar sesión", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // CREAR CUENTA
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "¿Primera vez en CENIT? ",
                    color = colores.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Crear cuenta",
                    color = colores.secondary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .clickable { onIrACrearCuenta() }
                        .padding(vertical = 8.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorGrado(
    gradoSeleccionado: GradoEscolar?,
    onGradoSeleccionado: (GradoEscolar) -> Unit,
    isError: Boolean,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { expandido = !expandido },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = gradoSeleccionado?.etiqueta ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("Grado del alumno") },
            placeholder = { Text("Selecciona de 1.º a 6.º") },
            leadingIcon = {
                Icon(Icons.Filled.School, contentDescription = null)
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido)
            },
            isError = isError,
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            GradoEscolar.entries.forEach { grado ->
                DropdownMenuItem(
                    text = { Text(grado.etiqueta) },
                    onClick = {
                        onGradoSeleccionado(grado)
                        expandido = false
                    }
                )
            }
        }
    }
}