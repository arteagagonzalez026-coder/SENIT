package com.example.cenit.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * DESIGN.md — "Shapes": lenguaje de forma redondeado a propósito, para que
 * la app se sienta como un acompañante amigable, no una herramienta fría.
 * - Componentes estándar (botones, inputs pequeños): 8px
 * - Contenedores principales (cards, modales): 24px
 * - Indicadores de progreso: pill completo (full rounding) — se aplica
 *   directamente en el composable con CircleShape / percent 50, no aquí.
 */
val CenitShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)