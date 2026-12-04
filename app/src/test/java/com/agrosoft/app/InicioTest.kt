package com.agrosoft.app

import com.agrosoft.app.data.actividades.ActividadResumen
import com.agrosoft.app.data.actividades.SyncState
import com.agrosoft.app.data.fitosanitario.ContingenciaResumen
import com.agrosoft.app.data.inicio.ReglasInicio
import com.agrosoft.app.data.territorio.UnidadEntity
import com.agrosoft.app.data.ventas.VentaDto
import com.agrosoft.app.data.ventas.VentaResumen
import com.agrosoft.app.data.ventas.VentasRepository
import com.agrosoft.app.feature.home.tecnico.formatHomeDate
import com.agrosoft.app.feature.home.tecnico.formatSummaryMoney
import java.time.LocalDate
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Test

class InicioTest {

    private fun venta(id: Long, fecha: String, total: Double, estado: String = "pendiente") =
        VentaResumen(id, "Cliente", fecha, "Producto", 1.0, total, estado, SyncState.SYNCED, null)

    @Test
    fun ventasCuentaTodasLasDelSistemaSinAnuladasYUnaVezPorVenta() {
        val ventas = listOf(
            venta(1, "2026-10-23T13:30:00Z", 168_000.0),
            venta(1, "2026-10-23T13:30:00Z", 20_000.0),
            venta(2, "2026-10-22T20:40:00Z", 81_000.0),
            venta(3, "2026-09-30T12:00:00Z", 50_000.0),
            venta(4, "2026-10-10T12:00:00Z", 99_000.0, estado = "anulada"),
        )
        val (count, total) = ReglasInicio.ventas(ventas)
        assertEquals(3, count)
        assertEquals(319_000.0, total, 0.0)
    }

    @Test
    fun ventaSinCultivoSeGuardaEnFilaSinCultivoYCuenta() {
        val dto = VentaDto(id = 9, fecha = "2026-10-23T13:30:00Z", total = JsonPrimitive(40_000), estado = "pendiente_pago")
        val rows = VentasRepository.rowsOf(dto)
        assertEquals(listOf(VentasRepository.SIN_CULTIVO), rows.map { it.cultivoId })
        assertEquals(40_000.0, rows.single().total, 0.0)
    }

    @Test
    fun actividadesCuentaPendientesYEnProgreso() {
        fun act(id: Long, estado: String) = ActividadResumen(
            id, 1, "A", "tipo", "", estado, "2026-10-23", "", null, 0.0, 0.0, emptyList(), SyncState.SYNCED, null,
        )
        val (total, pendientes) = ReglasInicio.actividades(
            listOf(act(1, "pendiente"), act(2, "en_progreso"), act(3, "completada")),
        )
        assertEquals(3, total)
        assertEquals(2, pendientes)
    }

    @Test
    fun contingenciasCuentaAbiertasDeCualquierGravedad() {
        fun c(id: Long, gravedad: String, estado: String) = ContingenciaResumen(
            id, 1, "Cultivo", "Unidad", "Lote", "EPA", "2026-10-23", gravedad, estado, "", emptyList(), 0, SyncState.SYNCED, null,
        )
        val n = ReglasInicio.contingenciasAbiertas(
            listOf(c(1, "alta", "activa"), c(2, "critica", "en_seguimiento"), c(3, "alta", "resuelta"), c(4, "media", "activa"), c(5, "baja", "cerrada")),
        )
        assertEquals(3, n)
    }

    @Test
    fun unidadesActivasSoloEstadoActiva() {
        fun u(id: Long, estado: String) = UnidadEntity(id, "U$id", "", null, estado)
        assertEquals(1, ReglasInicio.unidadesActivas(listOf(u(1, "activa"), u(2, "en_riesgo"), u(3, "inactiva"))))
    }

    @Test
    fun formatosComoElDiseno() {
        assertEquals("Viernes, 23 de octubre", formatHomeDate(LocalDate.of(2026, 10, 23)))
        assertEquals("$438.000", formatSummaryMoney(438_000.0))
    }
}
