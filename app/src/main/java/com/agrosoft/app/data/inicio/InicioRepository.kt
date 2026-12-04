package com.agrosoft.app.data.inicio

import com.agrosoft.app.core.permissions.Permiso
import com.agrosoft.app.core.permissions.UserPermissions
import com.agrosoft.app.data.actividades.ActividadesRepository
import com.agrosoft.app.data.fitosanitario.FitosanitarioRepository
import com.agrosoft.app.data.territorio.TerritorioRepository
import com.agrosoft.app.data.ventas.VentasRepository
import java.time.YearMonth
import java.time.ZoneId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf

/**
 * Resumen de Inicio. Se calcula con lo guardado en Room (sin internet se ve lo de la última descarga);
 * con internet, [refresh] descarga cada módulo para el que el usuario tenga permiso.
 */
class InicioRepository(
    private val territorio: TerritorioRepository,
    private val ventas: VentasRepository,
    private val actividades: ActividadesRepository,
    private val fitosanitario: FitosanitarioRepository,
    private val permissions: () -> UserPermissions,
    private val zone: () -> ZoneId = { ZoneId.systemDefault() },
    private val today: () -> YearMonth = { YearMonth.now() },
) {

    fun observe(): Flow<ResumenInicio> = combine(
        territorio.snapshot,
        if (can(Permiso.VENTAS_VER)) ventas.observeAll() else flowOf(emptyList()),
        if (can(Permiso.ACTIVIDADES_VER)) actividades.observeAll() else flowOf(emptyList()),
        if (can(Permiso.FITOSANITARIO_VER)) fitosanitario.observeAll() else flowOf(emptyList()),
    ) { snapshot, sales, activities, contingencies ->
        val (salesCount, salesTotal) = ReglasInicio.ventasDelMes(sales, today(), zone())
        val (activitiesCount, pending) = ReglasInicio.actividades(activities)
        ResumenInicio(
            unidadesActivas = ReglasInicio.unidadesActivas(snapshot.unidades).takeIf { can(Permiso.TERRITORIO_VER) },
            ventas = salesCount.takeIf { can(Permiso.VENTAS_VER) },
            ventasTotal = salesTotal,
            actividades = activitiesCount.takeIf { can(Permiso.ACTIVIDADES_VER) },
            actividadesPendientes = pending,
            contingenciasAltas = ReglasInicio.contingenciasAltas(contingencies).takeIf { can(Permiso.FITOSANITARIO_VER) },
        )
    }

    /** Descarga lo que falta para el resumen; cada módulo falla por separado y conserva lo guardado. */
    suspend fun refresh() {
        if (can(Permiso.TERRITORIO_VER)) territorio.refresh()
        if (can(Permiso.VENTAS_VER)) ventas.refresh()
        if (can(Permiso.ACTIVIDADES_VER)) actividades.refresh()
        if (can(Permiso.FITOSANITARIO_VER)) fitosanitario.refresh()
    }

    private fun can(key: String) = permissions().can(key)
}
