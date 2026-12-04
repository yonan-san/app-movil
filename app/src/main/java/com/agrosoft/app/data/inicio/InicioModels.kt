package com.agrosoft.app.data.inicio

import com.agrosoft.app.data.actividades.ActividadEstado
import com.agrosoft.app.data.actividades.ActividadResumen
import com.agrosoft.app.data.fitosanitario.ContingenciaResumen
import com.agrosoft.app.data.territorio.UnidadEntity
import com.agrosoft.app.data.ventas.VentaResumen
import java.time.OffsetDateTime
import java.time.YearMonth
import java.time.ZoneId

/** Cifras de las cuatro tarjetas de Inicio. Cada una es nula si el usuario no tiene el permiso `.ver` de su módulo. */
data class ResumenInicio(
    val unidadesActivas: Int? = null,
    val ventas: Int? = null,
    val ventasTotal: Double = 0.0,
    val actividades: Int? = null,
    val actividadesPendientes: Int = 0,
    val contingenciasAltas: Int? = null,
)

/** Reglas de las tarjetas (ver CLAUDE.md, "Inicio del Encargado técnico"). */
object ReglasInicio {
    /** Territorio: unidades con estado `activa`. */
    fun unidadesActivas(unidades: List<UnidadEntity>): Int = unidades.count { it.estado == "activa" }

    /**
     * Ventas: las del mes en curso (hora del teléfono) sin las anuladas. Una venta con cosechas de varios
     * cultivos viene en varias filas: se cuenta una sola vez y el total suma todas sus filas.
     */
    fun ventasDelMes(ventas: List<VentaResumen>, hoy: YearMonth, zone: ZoneId): Pair<Int, Double> {
        val delMes = ventas.filter { it.estado != "anulada" && it.mes(zone) == hoy }
        return delMes.map { it.id }.distinct().size to delMes.sumOf { it.total }
    }

    /** Actividades: el total y cuántas están pendientes o en progreso. */
    fun actividades(actividades: List<ActividadResumen>): Pair<Int, Int> =
        actividades.size to actividades.count { it.estado == ActividadEstado.PENDIENTE || it.estado == ActividadEstado.EN_PROGRESO }

    /** Contingencias: abiertas (`activa` o `en_seguimiento`) con gravedad `alta` o `critica`. */
    fun contingenciasAltas(contingencias: List<ContingenciaResumen>): Int = contingencias.count {
        it.gravedad in GRAVEDADES_ALTAS && it.estado in ESTADOS_ABIERTOS
    }

    private val GRAVEDADES_ALTAS = setOf("alta", "critica")
    private val ESTADOS_ABIERTOS = setOf("activa", "en_seguimiento")

    private fun VentaResumen.mes(zone: ZoneId): YearMonth? =
        runCatching { YearMonth.from(OffsetDateTime.parse(fecha).atZoneSameInstant(zone)) }.getOrNull()
}
