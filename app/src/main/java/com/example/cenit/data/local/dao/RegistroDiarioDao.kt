package com.example.cenit.data.local.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import com.example.cenit.data.local.entity.RegistroDiarioEntity
import com.example.cenit.data.local.entity.SituacionEntity
import kotlinx.coroutines.flow.Flow

/**
 * Combina un registro diario con el detalle de su situación,
 * para no tener que hacer un segundo query desde el ViewModel
 * al mostrar el historial o el resumen del día.
 */
data class RegistroConSituacion(
    @Embedded val registro: RegistroDiarioEntity,
    @Relation(
        parentColumn = "situacionId",
        entityColumn = "id"
    )
    val situacion: SituacionEntity
)

@Dao
interface RegistroDiarioDao {

    @Insert
    suspend fun insertar(registro: RegistroDiarioEntity): Long

    // Registros de un día específico para un perfil (pantalla "Dashboard del día")
    @Transaction
    @Query("""
        SELECT * FROM registro_diario 
        WHERE perfilId = :perfilId AND fecha = :fechaMedianoche
        ORDER BY hora ASC
    """)
    fun observarRegistrosDelDia(perfilId: Long, fechaMedianoche: Long): Flow<List<RegistroConSituacion>>

    // Rango de fechas para "Progreso semanal/mensual" y gráficas
    @Transaction
    @Query("""
        SELECT * FROM registro_diario 
        WHERE perfilId = :perfilId AND fecha BETWEEN :desde AND :hasta
        ORDER BY fecha ASC, hora ASC
    """)
    fun observarRegistrosEnRango(
        perfilId: Long,
        desde: Long,
        hasta: Long
    ): Flow<List<RegistroConSituacion>>

    // Conteo por categoría para las gráficas de estadísticas (ej. cuántos eventos de "Atención" vs "Conducta")
    @Query("""
        SELECT s.categoria as categoria, COUNT(*) as total
        FROM registro_diario r
        INNER JOIN situacion s ON r.situacionId = s.id
        WHERE r.perfilId = :perfilId AND r.fecha BETWEEN :desde AND :hasta
        GROUP BY s.categoria
    """)
    fun observarConteoPorCategoria(
        perfilId: Long,
        desde: Long,
        hasta: Long
    ): Flow<List<ConteoCategoria>>
}

data class ConteoCategoria(
    val categoria: String,
    val total: Int
)