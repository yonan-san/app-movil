package com.agrosoft.app.data.inicio

import com.agrosoft.app.data.actividades.ActividadEstado
import com.agrosoft.app.data.actividades.ActividadResumen
import com.agrosoft.app.data.fitosanitario.ContingenciaResumen
import com.agrosoft.app.data.territorio.UnidadEntity
import com.agrosoft.app.data.ventas.VentaResumen

/** Cifras de las cuatro tarjetas de Inicio. Cada una es nula si el usuario no tiene el permiso `.ver` de su módulo. */
data class ResumenInicio(
    val unidadesActivas: Int? = null,
    val ventas: Int? = null,
    val ventasTotal: Double = 0.0,
    val actividades: Int? = null,
    val actividadesPendientes: Int = 0,
    val contingenciasAbiertas: Int? = null,
)

/** Reglas de las tarjetas (ver CLAUDE.md, "Inicio del Encargado técnico"). */
object ReglasInicio {
    /** Territorio: unidades con estado `activa`. */
    fun unidadesActivas(unidades: List<UnidadEntity>): Int = unidades.count { it.estado == "activa" }

    /**
     * Ventas: todas las del sistema (de cualquier mes y cultivo) sin las anuladas. Una venta con cosechas de
     * varios cultivos viene en varias filas: se cuenta una sola vez y el total suma todas sus filas.
     */
    fun ventas(ventas: List<VentaResumen>): Pair<Int, Double> {
        val vigentes = ventas.filter { it.estado != "anulada" }
        return vigentes.map { it.id }.distinct().size to vigentes.sumOf { it.total }
    }

    /** Actividades: el total y cuántas están pendientes o en progreso. */
    fun actividades(actividades: List<ActividadResumen>): Pair<Int, Int> =
        actividades.size to actividades.count { it.estado == ActividadEstado.PENDIENTE || it.estado == ActividadEstado.EN_PROGRESO }

    /** Contingencias: las abiertas (`activa` o `en_seguimiento`), de cualquier gravedad. */
    fun contingenciasAbiertas(contingencias: List<ContingenciaResumen>): Int =
        contingencias.count { it.estado in ESTADOS_ABIERTOS }

    private val ESTADOS_ABIERTOS = setOf("activa", "en_seguimiento")
}
