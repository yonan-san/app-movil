package com.agrosoft.app

import com.agrosoft.app.core.notifications.SyncNotifier
import com.agrosoft.app.core.session.AppRole
import com.agrosoft.app.core.session.SessionUser
import com.agrosoft.app.core.sync.SyncEngine
import com.agrosoft.app.core.sync.SyncResult
import com.agrosoft.app.data.territorio.CultivoInput
import com.agrosoft.app.data.territorio.TerritorioSyncHandler
import com.agrosoft.app.data.territorio.ubicaciones
import com.agrosoft.app.feature.territorio.parseCostoTotal
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response
import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.network.ApiError
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.ui.components.StatusTone
import com.agrosoft.app.data.territorio.CultivoDto
import com.agrosoft.app.data.territorio.CultivoEntity
import com.agrosoft.app.data.territorio.LoteDto
import com.agrosoft.app.data.territorio.LoteEntity
import com.agrosoft.app.data.territorio.ResponsableDto
import com.agrosoft.app.data.territorio.ResponsableEntity
import com.agrosoft.app.data.territorio.SubloteDto
import com.agrosoft.app.data.territorio.SubloteEntity
import com.agrosoft.app.data.territorio.TerritorioApi
import com.agrosoft.app.data.territorio.TerritorioDao
import com.agrosoft.app.data.territorio.TerritorioMetaEntity
import com.agrosoft.app.data.territorio.TerritorioRepository
import com.agrosoft.app.data.territorio.TerritorioSnapshot
import com.agrosoft.app.data.territorio.UnidadDto
import com.agrosoft.app.data.territorio.UnidadEntity
import com.agrosoft.app.data.territorio.cultivoDetalle
import com.agrosoft.app.data.territorio.unidadDetalle
import com.agrosoft.app.data.territorio.unidadesResumen
import com.agrosoft.app.feature.territorio.formatDate
import com.agrosoft.app.feature.territorio.formatHectares
import com.agrosoft.app.feature.territorio.formatMoney
import com.agrosoft.app.feature.territorio.statusLabel
import com.agrosoft.app.feature.territorio.statusTone
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeTerritorioDao : TerritorioDao {
    val unidades = MutableStateFlow<List<UnidadEntity>>(emptyList())
    val lotes = MutableStateFlow<List<LoteEntity>>(emptyList())
    val sublotes = MutableStateFlow<List<SubloteEntity>>(emptyList())
    val cultivos = MutableStateFlow<List<CultivoEntity>>(emptyList())
    val responsables = MutableStateFlow<List<ResponsableEntity>>(emptyList())
    val meta = MutableStateFlow<List<Long>>(emptyList())

    override fun observeUnidades(): Flow<List<UnidadEntity>> = unidades
    override fun observeLotes(): Flow<List<LoteEntity>> = lotes
    override fun observeSublotes(): Flow<List<SubloteEntity>> = sublotes
    override fun observeCultivos(): Flow<List<CultivoEntity>> = cultivos
    override fun observeResponsables(): Flow<List<ResponsableEntity>> = responsables
    override fun observeUpdatedAt(): Flow<List<Long>> = meta

    override suspend fun deleteUnidades() { unidades.value = emptyList() }
    override suspend fun deleteLotes() { lotes.value = emptyList() }
    override suspend fun deleteSublotes() { sublotes.value = emptyList() }
    override suspend fun deleteCultivos() { cultivos.value = cultivos.value.filterNot { it.syncState == "SYNCED" } }
    override suspend fun getCultivo(id: Long) = cultivos.value.firstOrNull { it.id == id }
    override suspend fun syncedCultivoIds() = cultivos.value.filter { it.syncState == "SYNCED" }.map { it.id }
    override suspend fun upsertCultivo(item: CultivoEntity) { cultivos.value = cultivos.value.filterNot { it.id == item.id } + item }
    override suspend fun deleteCultivo(id: Long) { cultivos.value = cultivos.value.filterNot { it.id == id } }
    override suspend fun deleteResponsables() { responsables.value = emptyList() }
    override suspend fun deleteMeta() { meta.value = emptyList() }
    override suspend fun insertUnidades(items: List<UnidadEntity>) { unidades.value = items }
    override suspend fun insertLotes(items: List<LoteEntity>) { lotes.value = items }
    override suspend fun insertSublotes(items: List<SubloteEntity>) { sublotes.value = items }
    override suspend fun insertCultivos(items: List<CultivoEntity>) { cultivos.value = cultivos.value.filterNot { o -> items.any { it.id == o.id } } + items }
    override suspend fun insertResponsables(items: List<ResponsableEntity>) { responsables.value = items }
    override suspend fun insertMeta(meta: TerritorioMetaEntity) { this.meta.value = listOf(meta.updatedAt) }

    override suspend fun replaceAll(
        unidades: List<UnidadEntity>,
        lotes: List<LoteEntity>,
        sublotes: List<SubloteEntity>,
        cultivos: List<CultivoEntity>,
        responsables: List<ResponsableEntity>?,
        updatedAt: Long,
    ) {
        insertUnidades(unidades)
        insertLotes(lotes)
        insertSublotes(sublotes)
        insertCultivos(cultivos)
        if (responsables != null) insertResponsables(responsables)
        insertMeta(TerritorioMetaEntity(updatedAt = updatedAt))
    }

    override suspend fun clear() {
        deleteUnidades(); deleteLotes(); deleteSublotes(); deleteCultivos(); deleteResponsables(); deleteMeta()
    }
}

private class FakeTerritorioApi : TerritorioApi {
    var failure: Throwable? = null
    var usersFailure: Throwable? = null

    // Las áreas llegan como texto y el costo como número, tal como responde el backend real.
    override suspend fun unidades(): List<UnidadDto> {
        failure?.let { throw it }
        return listOf(UnidadDto(1, "Unidad Prueba", "Descripción", responsableId = 20, estado = "activa"))
    }

    override suspend fun lotes() = listOf(LoteDto(1, "Lote 1", unidadId = 1, areaHa = JsonPrimitive("1.2270"), estado = "activo"))
    override suspend fun sublotes() = listOf(SubloteDto(1, "Sublote 1A", loteId = 1, areaHa = JsonPrimitive("0.1104"), estado = "activo"))
    override suspend fun cultivos() = listOf(
        CultivoDto(
            id = 1, nombreCultivo = "Fríjol", tipoCultivo = "Leguminosa", loteId = 1, subloteId = 1, encargadoId = 20,
            fechaSiembra = "2026-09-01", costoTotal = JsonPrimitive(150000), estado = "activo",
        ),
        CultivoDto(id = 2, nombreCultivo = "Tomate", loteId = 1, estado = "finalizado"),
    )

    var created: CultivoDto? = null
    var createFailure: Throwable? = null
    val createdBodies = mutableListOf<com.agrosoft.app.data.territorio.CrearCultivoBody>()

    override suspend fun crearCultivo(body: com.agrosoft.app.data.territorio.CrearCultivoBody): CultivoDto {
        createFailure?.let { throw it }
        createdBodies += body
        return created ?: CultivoDto(
            id = 50, nombreCultivo = body.nombreCultivo, tipoCultivo = body.tipoCultivo, loteId = body.loteId,
            subloteId = body.subloteId, encargadoId = body.encargadoId, fechaSiembra = body.fechaSiembra,
            costoTotal = JsonPrimitive(body.costoTotal), estado = body.estado,
        )
    }

    override suspend fun usuarios(): List<ResponsableDto> {
        usersFailure?.let { throw it }
        return listOf(ResponsableDto(20, "Carlos", "Prueba"))
    }
}

class TerritorioTest {

    private val dao = FakeTerritorioDao()
    private val api = FakeTerritorioApi()
    private val outboxDao = FakeOutboxDao()
    private val session = com.agrosoft.app.core.session.SessionManager(FakeSessionStore(), clock = { 0L })
    private val outbox = com.agrosoft.app.core.sync.OutboxRepository(outboxDao, session, FakeScheduler(), clock = { 0L })
    private var user: Int? = 1
    private val repository = TerritorioRepository(api, dao, ApiCaller({ true }), outbox, userId = { user }, now = { 1_000L })

    @Test
    fun `refresh guarda todo y calcula resumen, área y cultivos activos`() = runTest {
        assertTrue(repository.refresh() is ApiResult.Success)

        val snapshot = repository.snapshot.first()
        assertEquals(1_000L, snapshot.updatedAt)
        val unit = snapshot.unidadesResumen().single()
        assertEquals("Carlos Prueba", unit.responsable)
        assertEquals(1.227, unit.areaHa, 0.0001)
        assertEquals(1, unit.cultivosActivos) // el finalizado no cuenta
        assertEquals(1, unit.lotes)
        assertEquals(1, unit.sublotes)
    }

    @Test
    fun `detalle de cultivo trae ubicación, encargado y costo`() = runTest {
        repository.refresh()
        val crop = repository.snapshot.first().cultivoDetalle(1)!!
        assertEquals("Lote 1 · Sublote 1A", crop.ubicacion)
        assertEquals("Carlos Prueba", crop.encargado)
        assertEquals(150000.0, crop.costoTotal!!, 0.0)
        assertEquals("Unidad Prueba", crop.unidad)
        assertNull(repository.snapshot.first().cultivoDetalle(999))
    }

    @Test
    fun `detalle de unidad agrupa lotes, sublotes y cultivos`() = runTest {
        repository.refresh()
        val detail = repository.snapshot.first().unidadDetalle(1)!!
        assertEquals(listOf("Sublote 1A"), detail.lotes.single().sublotes.map { it.nombre })
        assertEquals(listOf("Fríjol", "Tomate"), detail.cultivos.map { it.nombre })
        assertNull(repository.snapshot.first().unidadDetalle(999))
    }

    @Test
    fun `sin conexión el caché anterior se conserva`() = runTest {
        repository.refresh()
        api.failure = IOException("sin red")

        val result = repository.refresh()

        assertTrue(result is ApiResult.Failure)
        val snapshot = repository.snapshot.first()
        assertEquals(1, snapshot.unidades.size)
        assertEquals(1_000L, snapshot.updatedAt)
    }

    @Test
    fun `un 403 se informa y no toca el caché`() = runTest {
        repository.refresh()
        api.failure = httpError(403, """{"message":"Sin permiso"}""")

        val result = repository.refresh() as ApiResult.Failure

        assertEquals(ApiError.Http(403, "Sin permiso"), result.error)
        assertEquals(1, repository.snapshot.first().unidades.size)
    }

    @Test
    fun `si fallan los nombres de usuarios se conservan los guardados`() = runTest {
        repository.refresh()
        api.usersFailure = IOException("sin red")

        assertTrue(repository.refresh() is ApiResult.Success)

        assertEquals("Carlos Prueba", repository.snapshot.first().unidadesResumen().single().responsable)
    }

    @Test
    fun `clear borra todo el caché`() = runTest {
        repository.refresh()
        repository.clear()

        val snapshot = repository.snapshot.first()
        assertTrue(snapshot.unidades.isEmpty())
        assertNull(snapshot.updatedAt)
    }

    @Test
    fun `una instantánea vacía no tiene unidades`() {
        assertTrue(TerritorioSnapshot().unidadesResumen().isEmpty())
    }

    @Test
    fun `formatos de fecha, área, dinero y estado`() {
        assertEquals("01/09/2026", formatDate("2026-09-01"))
        assertEquals("15/11/2026", formatDate("2026-11-15T00:00:00.000Z"))
        assertNull(formatDate(null))
        assertNull(formatDate("no es fecha"))
        assertEquals("1,23 ha", formatHectares(1.227))
        assertEquals("$ 150.000", formatMoney(150000.0))
        assertEquals("En desarrollo", statusLabel("en_desarrollo"))
        assertEquals("Activa", statusLabel("activa"))
        assertEquals(StatusTone.Positive, statusTone("activo"))
        assertEquals(StatusTone.Warning, statusTone("en_seguimiento"))
        assertEquals(StatusTone.Danger, statusTone("cancelado"))
        assertEquals(StatusTone.Neutral, statusTone("finalizado"))
    }

    @Test
    fun `el flujo de caché emite lo que se guarda`() = runTest {
        dao.unidades.value = listOf(UnidadEntity(7, "X", "", null, "activa"))
        val ids = repository.snapshot.map { s -> s.unidades.map { it.id } }.first()
        assertEquals(listOf(7L), ids)
    }

    // --- Registrar cultivos sin internet ---

    private val input = CultivoInput(
        nombre = "Cebolla", categoria = "Hortaliza", loteId = 1, subloteId = 1, encargadoId = 20,
        fechaSiembra = "2026-12-03", costoTotal = 412500.0,
    )

    private suspend fun openSession(id: Int = 1) {
        session.open("token", SessionUser(id, "Carlos", "Prueba", "t@a.co", "ENCARGADO_TECNICO"), AppRole.TECNICO)
        user = id
    }

    private class Notices : SyncNotifier {
        val rejected = mutableListOf<Pair<String, String>>()
        override fun rejected(subject: String, reason: String) { rejected += subject to reason }
    }

    private fun handler(notices: SyncNotifier = Notices()) = TerritorioSyncHandler(
        api, dao, FakeActividadesDao(), FakeContingenciasDao(), outboxDao, ApiCaller({ true }), notices,
    )

    @Test
    fun `registrar un cultivo lo guarda pendiente con id local, aparece de inmediato y queda en la cola`() = runTest {
        openSession()
        repository.refresh()

        val id = repository.createCultivo(input)!!

        assertTrue(id < 0)
        val row = dao.getCultivo(id)!!
        assertEquals("PENDING", row.syncState)
        assertEquals("activo", row.estado)
        assertEquals(1, outboxDao.rows.value.count { it.module == "territorio" && it.localId == id })
        val visible = repository.snapshot.first().cultivoDetalle(id)!!
        assertEquals("Cebolla", visible.nombre)
        assertEquals("PENDING", visible.syncState)
        assertEquals(412500.0, visible.costoTotal!!, 0.001)
        assertTrue(api.createdBodies.isEmpty()) // nada se envía hasta que corre la cola
    }

    @Test
    fun `sin sesion no se registra el cultivo`() = runTest {
        user = null
        assertNull(repository.createCultivo(input))
    }

    @Test
    fun `una descarga nueva no borra los cultivos pendientes`() = runTest {
        openSession()
        val id = repository.createCultivo(input)!!

        repository.refresh()

        assertEquals(setOf(id, 1L, 2L), repository.snapshot.first().cultivos.map { it.id }.toSet())
    }

    @Test
    fun `los pendientes de otra cuenta no se ven`() = runTest {
        openSession(1)
        val id = repository.createCultivo(input)!!

        user = 2

        assertNull(repository.snapshot.first().cultivoDetalle(id))
    }

    @Test
    fun `al sincronizar el cultivo local pasa a tener el id y los datos del servidor y lo hecho sobre el pasa a apuntar a el`() = runTest {
        openSession()
        val id = repository.createCultivo(input)!!
        // Una actividad registrada sobre el cultivo mientras era local, con su envío en cola.
        outbox.enqueue("actividades", "CREATE", """{"nombre":"Riego","cultivoId":$id,"fecha":"x"}""", -5)
        outbox.enqueue("fitosanitario", "CREATE", """{"cultivoId":$id}""", -6)
        val engine = SyncEngine(outboxDao, listOf(handler()))

        engine.run(1)

        assertNull(dao.getCultivo(id))
        val confirmed = dao.getCultivo(50)!!
        assertEquals("SYNCED", confirmed.syncState)
        assertEquals("Cebolla", confirmed.nombre)
        assertEquals(1, api.createdBodies.size)
        assertEquals("2026-12-03", api.createdBodies.single().fechaSiembra)
        assertEquals(412500.0, api.createdBodies.single().costoTotal!!, 0.001)
        assertTrue(outboxDao.rows.value.any { it.module == "actividades" && it.payload.contains("\"cultivoId\":50,") })
        assertTrue(outboxDao.rows.value.any { it.module == "fitosanitario" && it.payload.contains("\"cultivoId\":50}") })
        assertTrue(outboxDao.rows.value.none { it.module == "territorio" })
    }

    @Test
    fun `sin red el cultivo sigue pendiente y se reintenta`() = runTest {
        openSession()
        val id = repository.createCultivo(input)!!
        api.createFailure = IOException("sin red")

        val result = SyncEngine(outboxDao, listOf(handler())).run(1)

        assertEquals(SyncResult.RETRY, result)
        assertEquals("PENDING", dao.getCultivo(id)!!.syncState)
        assertEquals(1, outboxDao.rows.value.count { it.module == "territorio" })
    }

    @Test
    fun `si el servidor lo rechaza queda rechazado con el motivo y se avisa`() = runTest {
        openSession()
        val id = repository.createCultivo(input)!!
        api.createFailure = HttpException(Response.error<Any>(400, """{"message":"loteId inválido"}""".toResponseBody()))
        val notices = Notices()

        SyncEngine(outboxDao, listOf(handler(notices))).run(1)

        val row = dao.getCultivo(id)!!
        assertEquals("REJECTED", row.syncState)
        assertEquals("loteId inválido", row.syncError)
        assertEquals(listOf("Cebolla" to "loteId inválido"), notices.rejected)
    }

    @Test
    fun `descartar un cultivo pendiente lo quita junto con su envio`() = runTest {
        openSession()
        val id = repository.createCultivo(input)!!

        repository.discardCultivo(id)

        assertNull(dao.getCultivo(id))
        assertTrue(outboxDao.rows.value.none { it.module == "territorio" })
    }

    @Test
    fun `las ubicaciones son los lotes y sublotes de la unidad`() = runTest {
        repository.refresh()

        val options = repository.snapshot.first().ubicaciones(1)

        assertEquals(listOf("Lote 1", "Lote 1 · Sublote 1A"), options.map { it.etiqueta })
        assertNull(options[0].subloteId)
        assertEquals(1L, options[1].subloteId)
    }

    @Test
    fun `el costo se escribe como en el diseno`() {
        assertEquals(412500.0, parseCostoTotal("412.500,00")!!, 0.001)
        assertEquals(412500.0, parseCostoTotal("\$ 412.500")!!, 0.001)
        assertEquals(1500.5, parseCostoTotal("1.500,5")!!, 0.001)
        assertNull(parseCostoTotal(""))
        assertNull(parseCostoTotal("abc"))
    }
}

class PermisosStoreCacheTest {
    private class FakePermisosDao : com.agrosoft.app.data.permisos.PermisosDao {
        var rows = listOf("territorio.ver")
        override suspend fun keys() = rows
        override fun observeKeys() = kotlinx.coroutines.flow.flowOf(rows)
        override suspend fun deleteAll() { rows = emptyList() }
        override suspend fun insertAll(items: List<com.agrosoft.app.data.permisos.PermisoEntity>) { rows = items.map { it.clave } }
    }

    @Test
    fun `los permisos leídos quedan en memoria para dibujar sin esperar a Room`() = runTest {
        val store = com.agrosoft.app.data.permisos.RoomPermisosStore(FakePermisosDao())
        assertEquals(emptyList<String>(), store.current) // antes de la primera lectura

        store.keys()
        assertEquals(listOf("territorio.ver"), store.current)

        store.replace(listOf("a.ver", "b.ver"))
        assertEquals(listOf("a.ver", "b.ver"), store.current)

        store.clear()
        assertEquals(emptyList<String>(), store.current)
    }
}
