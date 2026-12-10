package com.example.cenit.presentation.recursos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cenit.ui.theme.CENITTheme

/**
 * Los seis recursos de la pantalla. Es público para que, cuando cada botón
 * tenga destino, el NavGraph pueda decidir qué hacer con cada uno.
 */
enum class Recurso {
    INFORMACION_TDAH,
    GUIAS_FAMILIAS,
    MATERIAL_EDUCATIVO,
    HERRAMIENTAS_PRACTICAS,
    DIRECTORIO_APOYO,
    MATERIAL_DESCARGABLE
}

private data class TarjetaRecurso(
    val recurso: Recurso,
    val titulo: String,
    val descripcion: String,
    val icono: ImageVector,
    val fondo: Color,   // color pastel de la tarjeta
    val acento: Color   // color del icono
)

private val TextoTarjeta = Color(0xFF1A1C1E)
private val TextoTarjetaSuave = Color(0xFF44474F)

private val Tarjetas = listOf(
    TarjetaRecurso(
        Recurso.INFORMACION_TDAH, "Información sobre TDAH",
        "Conceptos, características y orientación general.",
        Icons.Filled.Book, Color(0xFFE6EEFF), Color(0xFF2F5DA8)
    ),
    TarjetaRecurso(
        Recurso.GUIAS_FAMILIAS, "Guías para familias",
        "Consejos para acompañar al menor en casa.",
        Icons.Filled.Groups, Color(0xFFE3F4E8), Color(0xFF2E7D4F)
    ),
    TarjetaRecurso(
        Recurso.MATERIAL_EDUCATIVO, "Material educativo",
        "Orientaciones y estrategias para docentes.",
        Icons.Filled.School, Color(0xFFFFEFDD), Color(0xFFB26A12)
    ),
    TarjetaRecurso(
        Recurso.HERRAMIENTAS_PRACTICAS, "Herramientas prácticas",
        "Plantillas, rutinas y actividades organizativas.",
        Icons.Filled.EventAvailable, Color(0xFFEEE8FF), Color(0xFF6F4BB0)
    ),
    TarjetaRecurso(
        Recurso.DIRECTORIO_APOYO, "Directorio de apoyo",
        "Instituciones y especialistas de la región.",
        Icons.Filled.LocationOn, Color(0xFFDFF3F5), Color(0xFF1E7B86)
    ),
    TarjetaRecurso(
        Recurso.MATERIAL_DESCARGABLE, "Material descargable",
        "Documentos y recursos de consulta.",
        Icons.Filled.Description, Color(0xFFFBE4E6), Color(0xFFB0384A)
    )
)

@Composable
fun RecursosScreen(
    onRecursoClick: (Recurso) -> Unit = {},   // por ahora no redirige a ningún lado
    onVerMiDia: () -> Unit = {},
    onVerProgreso: () -> Unit = {},
    onVerPerfil: () -> Unit = {}
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BarraInferiorCenit(
                onVerMiDia = onVerMiDia,
                onVerProgreso = onVerProgreso,
                onVerPerfil = onVerPerfil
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
                text = "Recursos",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Información y herramientas para acompañar el día a día",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(24.dp))

            // Cuadrícula de 2 columnas; IntrinsicSize.Min hace que las dos tarjetas
            // de cada fila midan lo mismo aunque el texto tenga distinta longitud.
            Tarjetas.chunked(2).forEachIndexed { indice, fila ->
                if (indice > 0) Spacer(Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                ) {
                    fila.forEach { tarjeta ->
                        TarjetaRecursoItem(tarjeta) { onRecursoClick(tarjeta.recurso) }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun RowScope.TarjetaRecursoItem(
    tarjeta: TarjetaRecurso,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(RoundedCornerShape(24.dp))
            .background(tarjeta.fondo)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(16.dp)
    ) {
        Icon(
            imageVector = tarjeta.icono,
            contentDescription = null,
            tint = tarjeta.acento,
            modifier = Modifier.size(28.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = tarjeta.titulo,
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextoTarjeta
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = tarjeta.descripcion,
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = TextoTarjetaSuave
        )
    }
}

// ---------------------------------------------------------------------------
// Barra inferior (misma que la de Mi Día, con "Recursos" como pestaña activa).
// ---------------------------------------------------------------------------

private data class ItemBarra(
    val etiqueta: String,
    val icono: ImageVector,
    val activo: Boolean,
    val accion: (() -> Unit)?
)

@Composable
private fun BarraInferiorCenit(
    onVerMiDia: () -> Unit,
    onVerProgreso: () -> Unit,
    onVerPerfil: () -> Unit
) {
    val items = listOf(
        ItemBarra("Mi Día", Icons.Filled.CalendarToday, false, onVerMiDia),
        ItemBarra("Progreso", Icons.Filled.Analytics, false, onVerProgreso),
        ItemBarra("Recursos", Icons.Filled.AutoStories, true, null),
        ItemBarra("Evaluaciones", Icons.Filled.Assignment, false, null),
        ItemBarra("Perfil", Icons.Filled.Person, false, onVerPerfil)
    )

    Row(
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .navigationBarsPadding()
            .padding(vertical = 10.dp)
    ) {
        items.forEach { item ->
            val color = if (item.activo) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable(enabled = item.accion != null) { item.accion?.invoke() }
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Icon(item.icono, contentDescription = item.etiqueta, tint = color)
                Text(
                    text = item.etiqueta,
                    style = MaterialTheme.typography.labelSmall,
                    color = color
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF031427)
@Composable
private fun RecursosScreenPreview() {
    CENITTheme { RecursosScreen() }
}
