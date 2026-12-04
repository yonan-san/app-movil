package com.agrosoft.app

import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.notifications.SyncNotifier
import com.agrosoft.app.core.session.AppRole
import com.agrosoft.app.core.session.SessionManager
import com.agrosoft.app.core.session.SessionUser
import com.agrosoft.app.core.sync.OutboxRepository
import com.agrosoft.app.core.sync.SyncEngine
import com.agrosoft.app.core.sync.SyncResult
import com.agrosoft.app.data.actividades.SyncState
import com.agrosoft.app.data.ventas.ClienteDto
import com.agrosoft.app.data.ventas.ClienteEntity
import com.agrosoft.app.data.ventas.CosechaDto
import com.agrosoft.app.data.ventas.CosechaEntity
import com.agrosoft.app.data.ventas.CosechaOpcion
import com.agrosoft.app.data.ventas.CrearVentaBody
import com.agrosoft.app.data.ventas.VentaDetalleDto
import com.agrosoft.app.data.ventas.VentaDto
import com.agrosoft.app.data.ventas.VentaEntity
import com.agrosoft.app.data.ventas.VentaInput
import com.agrosoft.app.data.ventas.VentasApi
import com.agrosoft.app.data.ventas.VentasDao
import com.agrosoft.app.data.ventas.VentasRepository
import com.agrosoft.app.data.ventas.VentasSyncHandler
import com.agrosoft.app.feature.ventas.formatKg
import com.agrosoft.app.feature.ventas.formatSaleDateTime
import com.agrosoft.app.feature.ventas.formulario.VentaFormularioViewModel
import com.agrosoft.app.feature.ventas.parseDecimal
import com.agrosoft.app.feature.ventas.saleStatusTone
import com.agrosoft.app.core.ui.components.StatusTone
import java.io.IOException
import java.time.ZoneId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonPrimitive
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

private class FakeVentasDao : VentasDao {
    val ventas = MutableStateFlow<List<VentaEntity>>(emptyList())
    val clientes = MutableStateFlow<List<ClienteEntity>>(emptyList())
    val cosechas = MutableStateFlow<List<CosechaEntity>>(emptyList())

    override fun observeByCultivo(cultivoId: Long, userId: Int): Flow<List<VentaEntity>> = ventas.map { list ->
        list.filter { it.cultivoId == cultivoId && (it.syncState == "SYNCED" || it.ownerId == userId) }
    }
    override fun observeAll(userId: Int): Flow<List<VentaEntity>> = ventas.map { list ->
        list.filter { it.syncState == "SYNCED" || it.ownerId == userId }
    }
    override suspend fun get(id: Long) = ventas.value.filter { it.id == id }
    override suspend fun synced() = ventas.value.filter { it.syncState == "SYNCED" }
    override fun observeClientes(): Flow<List<ClienteEntity>> = clientes
    override fun observeCosechas(cultivoId: Long): Flow<List<CosechaEntity>> =
        cosechas.map { list -> list.filter { it.cultivoId == cultivoId && it.stockKg > 0 } }
    override suspend fun clienteCount() = clientes.value.size
    override suspend fun cosechaCount() = cosechas.value.size
    override suspend fun upsert(items: List<VentaEntity>) {
        ventas.value = ventas.value.filterNot { o -> items.any { it.id == o.id && it.cultivoId == o.cultivoId } } + items
    }
    override suspend fun insertIgnoring(items: List<VentaEntity>) {
        ventas.value = ventas.value + items.filter { n -> ventas.value.none { it.id == n.id && it.cultivoId == n.cultivoId } }
    }
    override suspend fun insertClientes(items: List<ClienteEntity>) { clientes.value = items }
    override suspend fun insertCosechas(items: List<CosechaEntity>) { cosechas.value = items }
    override suspend fun deleteSynced() { ventas.value = ventas.value.filterNot { it.syncState == "SYNCED" } }
    override suspend fun delete(id: Long) { ventas.value = ventas.value.filterNot { it.id == id } }
    override suspend fun deleteClientes() { clientes.value = emptyList() }
    override suspend fun deleteCosechas() { cosechas.value = emptyList() }
}

private class FakeVentasApi : VentasApi {
    var server = mutableListOf<VentaDto>()
    var createFailure: Throwable? = null
    var createCalls = 0
    var sent: CrearVentaBody? = null
    var clientes = listOf(ClienteDto(7, "Restaurante El Fogón"), ClienteDto(8, "Tienda La Cosecha"))
    var cosechas = listOf(
        CosechaDto(1, cultivoId = 1, calidad = "excelente", stockDisponibleKg = JsonPrimitive("120.00"), precioSugeridoKg = JsonPrimitive(4200)),
        CosechaDto(2, cultivoId = 1, calidad = "buena", stockDisponibleKg = JsonPrimitive(0)),
        CosechaDto(3, cultivoId = 2, calidad = "buena", stockDisponibleKg = JsonPrimitive(30)),
    )

    override suspend fun ventas() = server.toList()
    override suspend fun crear(body: CrearVentaBody): VentaDto {
        createCalls++
        sent = body
        createFailure?.let { throw it }
        val line = body.detalles.single()
        return VentaDto(
            id = 500, fecha = body.fecha, clienteId = body.clienteId, cliente = "Restaurante El Fogón",
            total = JsonPrimitive(line.cantidadKg * line.precioUnitarioKg), estado = "pendiente_pago",
            detalles = listOf(
                VentaDetalleDto(
                    line.loteProduccionId, cultivoId = 1, producto = "Fríjol", cantidadKg = JsonPrimitive(line.cantidadKg),
                    precioUnitarioKg = JsonPrimitive(line.precioUnitarioKg),
                    precioTotal = JsonPrimitive(line.cantidadKg * line.precioUnitarioKg),
                ),
            ),
        )
    }
    override suspend fun clientes() = clientes
    override suspend fun cosechas() = cosechas
}

private class VentaNotices : SyncNotifier {
    val sent = mutableListOf<Pair<String, String>>()
    override fun rejected(subject: String, reason: String) { sent += subject to reason }
}

private val ventaInput = VentaInput(
    cultivoId = 1, cosechaId = 1, producto = "Fríjol · Excelente", clienteId = 7, cliente = "Restaurante El Fogón",
    cantidadKg = 40.0, precioKg = 4200.0,
)

private class VentaEnv {
    val api = FakeVentasApi()
    val dao = FakeVentasDao()
    val outboxDao = FakeOutboxDao()
    val notices = VentaNotices()
    var user: Int? = 1
    private val session = SessionManager(FakeSessionStore(), clock = { 0L })
    private val caller = ApiCaller({ true })
    val outbox = OutboxRepository(outboxDao, session, FakeScheduler(), clock = { 0L })
    val repository = VentasRepository(api, dao, outbox, caller, userId = { user }, clock = { 1_000L })
    val engine = SyncEngine(outboxDao, listOf(VentasSyncHandler(api, dao, caller, notices)))

    suspend fun open(id: Int = 1) {
        session.open("token", SessionUser(id, "Carlos", "Prueba", "t@a.co", "ENCARGADO_TECNICO"), AppRole.TECNICO)
        user = id
    }
}

private suspend fun ventaEnv() = VentaEnv().also { it.open() }

class VentasTest {

    @Test
    fun `registrar sin internet guarda la venta pendiente de pago, aparece de inmediato y queda en la cola`() = runTest {
        val e = ventaEnv()

        val id = e.repository.create(ventaInput)!!

        assertTrue(id < 0)
        val row = e.dao.get(id).single()
        assertEquals("PENDING", row.syncState)
        assertEquals("pendiente_pago", row.estado)
        assertEquals(168_000.0, row.total, 0.001)
        assertEquals(1, e.outboxDao.rows.value.count { it.module == "ventas" && it.localId == id })
        val shown = e.repository.observeByCultivo(1).first().single()
        assertEquals("Restaurante El Fogón", shown.cliente)
        assertEquals(SyncState.PENDING, shown.syncState)
        assertEquals(0, e.api.createCalls) // nada se envía hasta que corre la cola
    }

    @Test
    fun `sin sesion no se registra la venta`() = runTest {
        val e = VentaEnv()
        e.user = null
        assertNull(e.repository.create(ventaInput))
    }

    @Test
    fun `la venta enviada no lleva estado y usa la cosecha, el cliente, la cantidad y el precio elegidos`() = runTest {
        val e = ventaEnv()
        e.repository.create(ventaInput)

        e.engine.run(1)

        val body = e.api.sent!!
        assertEquals(7L, body.clienteId)
        assertEquals("1970-01-01T00:00:01Z", body.fecha)
        val line = body.detalles.single()
        assertEquals(1L, line.loteProduccionId)
        assertEquals(40.0, line.cantidadKg, 0.001)
        assertEquals(4200.0, line.precioUnitarioKg, 0.001)
    }

    @Test
    fun `al sincronizar la venta local pasa a tener el id del servidor y sale de la cola`() = runTest {
        val e = ventaEnv()
        val id = e.repository.create(ventaInput)!!

        val result = e.engine.run(1)

        assertEquals(SyncResult.DONE, result)
        assertTrue(e.dao.get(id).isEmpty())
        val confirmed = e.dao.get(500).single()
        assertEquals("SYNCED", confirmed.syncState)
        assertEquals(1L, confirmed.cultivoId)
        assertTrue(e.outboxDao.rows.value.none { it.module == "ventas" })
    }

    @Test
    fun `sin red la venta sigue pendiente y se reintenta`() = runTest {
        val e = ventaEnv()
        val id = e.repository.create(ventaInput)!!
        e.api.createFailure = IOException("sin red")

        val result = e.engine.run(1)

        assertEquals(SyncResult.RETRY, result)
        assertEquals("PENDING", e.dao.get(id).single().syncState)
        assertEquals(1, e.outboxDao.rows.value.count { it.module == "ventas" })
    }

    @Test
    fun `si un intento anterior pudo llegar, se busca en el servidor antes de duplicar la venta`() = runTest {
        val e = ventaEnv()
        e.repository.create(ventaInput)
        e.api.createFailure = IOException("sin red")
        e.engine.run(1) // primer intento: el servidor pudo haberla recibido
        e.api.createFailure = null
        e.api.server += VentaDto(
            id = 900, fecha = "1970-01-01T00:00:01.000Z", clienteId = 7, cliente = "Restaurante El Fogón",
            total = JsonPrimitive(168000), estado = "pendiente_pago",
            detalles = listOf(VentaDetalleDto(1, cultivoId = 1, producto = "Fríjol", cantidadKg = JsonPrimitive(40), precioTotal = JsonPrimitive(168000))),
        )

        e.engine.run(1)

        assertEquals(1, e.api.createCalls) // solo el primer intento
        assertEquals(900L, e.dao.synced().single().id)
    }

    @Test
    fun `si el servidor la rechaza queda rechazada con el motivo y se avisa`() = runTest {
        val e = ventaEnv()
        val id = e.repository.create(ventaInput)!!
        e.api.createFailure = HttpException(
            Response.error<Any>(400, """{"message":"No hay suficiente stock en la cosecha 1"}""".toResponseBody()),
        )

        e.engine.run(1)

        val row = e.dao.get(id).single()
        assertEquals("REJECTED", row.syncState)
        assertEquals("No hay suficiente stock en la cosecha 1", row.syncError)
        assertEquals(listOf("Restaurante El Fogón" to "No hay suficiente stock en la cosecha 1"), e.notices.sent)
    }

    @Test
    fun `descartar una venta pendiente la quita junto con su envio`() = runTest {
        val e = ventaEnv()
        val id = e.repository.create(ventaInput)!!

        e.repository.discard(id)

        assertTrue(e.dao.get(id).isEmpty())
        assertTrue(e.outboxDao.rows.value.none { it.module == "ventas" })
    }

    @Test
    fun `los pendientes de otra cuenta no se ven`() = runTest {
        val e = ventaEnv()
        e.repository.create(ventaInput)

        e.user = 2

        assertTrue(e.repository.observeByCultivo(1).first().isEmpty())
    }

    @Test
    fun `descargar guarda ventas por cultivo, clientes y cosechas con stock, y conserva las pendientes`() = runTest {
        val e = ventaEnv()
        val pending = e.repository.create(ventaInput)!!
        e.api.server += VentaDto(
            id = 10, fecha = "2026-10-23T08:30:00.000Z", clienteId = 8, cliente = "Tienda La Cosecha", total = JsonPrimitive(270),
            estado = "pagada",
            detalles = listOf(
                VentaDetalleDto(1, cultivoId = 1, producto = "Fríjol", cantidadKg = JsonPrimitive("2.5"), precioTotal = JsonPrimitive(100)),
                VentaDetalleDto(3, cultivoId = 2, producto = "Maíz", cantidadKg = JsonPrimitive(10), precioTotal = JsonPrimitive(170)),
            ),
        )

        assertTrue(e.repository.refresh() is ApiResult.Success)

        assertEquals(setOf(pending, 10L), e.repository.observeByCultivo(1).first().map { it.id }.toSet())
        assertEquals(listOf(10L), e.repository.observeByCultivo(2).first().map { it.id })
        assertEquals(2.5, e.repository.observeByCultivo(1).first().first { it.id == 10L }.cantidadKg, 0.001)
        assertEquals(listOf("Restaurante El Fogón", "Tienda La Cosecha"), e.repository.observeClientes().first().map { it.nombre })
        // La cosecha 2 no tiene stock y la 3 es de otro cultivo.
        assertEquals(listOf(1L), e.repository.observeCosechas(1).first().map { it.id })
        assertTrue(e.repository.hasCatalogs())
    }

    @Test
    fun `sin red los selectores siguen mostrando lo guardado`() = runTest {
        val e = ventaEnv()
        e.repository.refresh()
        val offline = VentasRepository(
            api = object : VentasApi by e.api {
                override suspend fun ventas(): List<VentaDto> = throw IOException("sin red")
            },
            dao = e.dao, outbox = e.outbox, caller = ApiCaller({ false }), userId = { 1 },
        )

        assertTrue(offline.refresh() is ApiResult.Failure)

        assertEquals(2, offline.observeClientes().first().size)
        assertEquals(1, offline.observeCosechas(1).first().size)
    }

    @Test
    fun `las opciones de producto llevan el cultivo y la calidad, y la fecha si se repiten`() {
        with(VentaFormularioViewModel.Companion) {
            val unicas = listOf(CosechaOpcion(1, "excelente", null, null), CosechaOpcion(2, "buena", null, null)).toOptions("Fríjol")
            assertEquals(listOf("Fríjol · Excelente", "Fríjol · Buena"), unicas.map { it.etiqueta })

            val repetidas = listOf(
                CosechaOpcion(1, "buena", "2026-10-01", null),
                CosechaOpcion(2, "buena", "2026-10-15", null),
            ).toOptions("Fríjol")
            assertEquals(listOf("Fríjol · Buena · 01/10/2026", "Fríjol · Buena · 15/10/2026"), repetidas.map { it.etiqueta })
        }
    }

    @Test
    fun `formatos de la tarjeta de venta`() {
        assertEquals("23/10/2026 · 11:20", formatSaleDateTime("2026-10-23T11:20:00.000Z", ZoneId.of("UTC")))
        assertEquals("23/10/2026 · 06:20", formatSaleDateTime("2026-10-23T11:20:00.000Z", ZoneId.of("America/Bogota")))
        assertEquals("40 kg", formatKg(40.0))
        assertEquals("2,5 kg", formatKg(2.5))
        assertEquals(2.5, parseDecimal("2,5")!!, 0.0)
        assertEquals(2.5, parseDecimal("2.5")!!, 0.0)
        assertNull(parseDecimal(""))
        assertEquals(StatusTone.Warning, saleStatusTone("pendiente_pago"))
        assertEquals(StatusTone.Positive, saleStatusTone("pagada"))
    }
}
