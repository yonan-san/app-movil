package com.agrosoft.app

import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.notifications.SyncNotifier
import com.agrosoft.app.core.session.AppRole
import com.agrosoft.app.core.session.SessionManager
import com.agrosoft.app.core.session.SessionUser
import com.agrosoft.app.core.sync.OutboxRepository
import com.agrosoft.app.core.sync.OutboxStatus
import com.agrosoft.app.core.sync.SyncEngine
import com.agrosoft.app.data.actividades.EvidenceFiles
import com.agrosoft.app.data.actividades.SyncState
import com.agrosoft.app.data.fitosanitario.ContingenciaDto
import com.agrosoft.app.data.fitosanitario.ContingenciaEntity
import com.agrosoft.app.data.fitosanitario.ContingenciaInput
import com.agrosoft.app.data.fitosanitario.ContingenciasDao
import com.agrosoft.app.data.fitosanitario.ContingenciasMetaEntity
import com.agrosoft.app.data.fitosanitario.CrearContingenciaBody
import com.agrosoft.app.data.fitosanitario.FitosanitarioApi
import com.agrosoft.app.data.fitosanitario.FitosanitarioRepository
import com.agrosoft.app.data.fitosanitario.FitosanitarioSyncHandler
import com.agrosoft.app.data.fitosanitario.TIPO_CONTINGENCIA
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

internal class FakeContingenciasDao : ContingenciasDao {
    val rows = MutableStateFlow<List<ContingenciaEntity>>(emptyList())
    val meta = MutableStateFlow<List<Long>>(emptyList())

    override fun observeByCultivo(cultivoId: Long, userId: Int): Flow<List<ContingenciaEntity>> = rows.map { list ->
        list.filter { it.cultivoId == cultivoId && (it.syncState == SyncState.SYNCED.name || it.ownerId == userId) }
    }
    override fun observeAll(userId: Int): Flow<List<ContingenciaEntity>> = rows.map { list ->
        list.filter { it.syncState == SyncState.SYNCED.name || it.ownerId == userId }
    }

    override fun observe(id: Long) = rows.map { list -> list.firstOrNull { it.id == id } }
    override suspend fun get(id: Long) = rows.value.firstOrNull { it.id == id }
    override suspend fun synced() = rows.value.filter { it.syncState == SyncState.SYNCED.name }
    override fun observeUpdatedAt(): Flow<List<Long>> = meta
    override suspend fun upsert(item: ContingenciaEntity) { rows.value = rows.value.filterNot { it.id == item.id } + item }
    override suspend fun insertIgnoring(items: List<ContingenciaEntity>) {
        rows.value = rows.value + items.filter { n -> rows.value.none { it.id == n.id } }
    }
    override suspend fun insertMeta(meta: ContingenciasMetaEntity) { this.meta.value = listOf(meta.updatedAt) }
    override suspend fun deleteSynced() { rows.value = rows.value.filterNot { it.syncState == SyncState.SYNCED.name } }
    override suspend fun delete(id: Long) { rows.value = rows.value.filterNot { it.id == id } }
    override suspend fun deleteMeta() { meta.value = emptyList() }
    override suspend fun remapCultivo(oldId: Long, newId: Long) {
        rows.value = rows.value.map { if (it.cultivoId == oldId) it.copy(cultivoId = newId) else it }
    }
}

private class FakeContingenciaFiles : EvidenceFiles {
    val stored = mutableMapOf<String, ByteArray>()
    override fun save(bytes: ByteArray): String = "foto${stored.size + 1}.jpg".also { stored[it] = bytes }
    override fun saveDataUrl(dataUrl: String): String = save(dataUrl.toByteArray())
    override fun read(name: String) = stored[name]
    override fun readDataUrl(name: String) = stored[name]?.let { "data:image/jpeg;base64,$name" }
    override fun delete(names: List<String>) { names.forEach { stored.remove(it) } }
}

private class FakeFitosanitarioApi : FitosanitarioApi {
    var server = mutableListOf<ContingenciaDto>()
    var onCrear: (CrearContingenciaBody) -> ContingenciaDto = { contingencia(100, it.nombre) }
    var sent: CrearContingenciaBody? = null
    var createCalls = 0

    override suspend fun contingencias() = server.toList()
    override suspend fun contingencia(id: Long) = server.first { it.id == id }
    override suspend fun crear(body: CrearContingenciaBody): ContingenciaDto {
        createCalls++
        sent = body
        return onCrear(body)
    }
}

private fun contingencia(id: Long, nombre: String = "Áfidos", cultivoId: Long = 1) = ContingenciaDto(
    id = id, nombre = nombre, tipo = TIPO_CONTINGENCIA, cultivoId = cultivoId, cultivo = "Fríjol", unidad = "Pancoger",
    lote = "Lote 1", sublote = "Sublote 1A", fecha = "2026-12-02", gravedad = "alta", estado = "activa",
    descripcion = "Presencia de áfidos", totalEvidencias = 1,
)

private class ContingenciaNotices : SyncNotifier {
    val sent = mutableListOf<Pair<String, String>>()
    override fun rejected(subject: String, reason: String) { sent += subject to reason }
}

private val contingenciaInput = ContingenciaInput(
    epa = "Áfidos", gravedad = "alta", estado = "activa", descripcion = "Presencia de áfidos",
    photos = listOf(byteArrayOf(1, 2)), cultivo = "Fríjol", unidad = "Pancoger", lote = "Lote 1 · Sublote 1A",
)

private class FitoEnv {
    val api = FakeFitosanitarioApi()
    val dao = FakeContingenciasDao()
    val files = FakeContingenciaFiles()
    val outboxDao = FakeOutboxDao()
    val notices = ContingenciaNotices()
    private var tick = 1_000L
    private val user = SessionUser(1, "Carlos", "Prueba", "t@a.co", "ENCARGADO_TECNICO")
    private val session = SessionManager(FakeSessionStore(), clock = { 0L })
    private val caller = ApiCaller({ true })
    val outbox = OutboxRepository(outboxDao, session, FakeScheduler(), clock = { 0L })
    val repository = FitosanitarioRepository(api, dao, outbox, files, caller, userId = { 1 }, clock = { tick++ }, today = { "2026-12-02" })
    val engine = SyncEngine(outboxDao, listOf(FitosanitarioSyncHandler(api, dao, files, caller, notices)))

    suspend fun open() { session.open("token", user, AppRole.TECNICO) }
}

private suspend fun fitoEnv(): FitoEnv = FitoEnv().also { it.open() }

class FitosanitarioTest {

    @Test
    fun `registrar sin internet guarda la contingencia pendiente con id local, tipo Otro y la encola`() = runTest {
        val e = fitoEnv()

        val id = e.repository.create(1, contingenciaInput)!!

        assertTrue(id < 0)
        val row = e.dao.get(id)!!
        assertEquals(SyncState.PENDING.name, row.syncState)
        assertEquals("Otro", row.tipo)
        assertEquals("2026-12-02", row.fecha)
        assertEquals(1, e.files.stored.size)
        val queued = e.outboxDao.rows.value.single()
        assertEquals("CREATE", queued.operation)
        assertEquals(id, queued.localId)
    }

    @Test
    fun `al volver la conexion se envia con las fotos y queda sincronizada con su id real`() = runTest {
        val e = fitoEnv()
        val id = e.repository.create(1, contingenciaInput)!!

        e.engine.run(1)

        val body = e.api.sent!!
        assertEquals("Áfidos", body.nombre)
        assertEquals("Otro", body.tipo)
        assertEquals(1L, body.cultivoId)
        assertEquals(1, body.evidencias!!.size)
        assertNull(e.dao.get(id))
        val confirmed = e.dao.get(100)!!
        assertEquals(SyncState.SYNCED.name, confirmed.syncState)
        assertEquals(1, e.files.stored.size) // las fotos siguen en el teléfono
        assertTrue(e.outboxDao.rows.value.isEmpty())
    }

    @Test
    fun `si el servidor rechaza no se pierde nada, queda rechazada con el motivo y se avisa`() = runTest {
        val e = fitoEnv()
        val id = e.repository.create(1, contingenciaInput)!!
        e.api.onCrear = { throw httpError(400, """{"message":"El cultivo está finalizado"}""") }

        e.engine.run(1)

        val row = e.dao.get(id)!!
        assertEquals(SyncState.REJECTED.name, row.syncState)
        assertEquals("El cultivo está finalizado", row.syncError)
        assertEquals(1, e.files.stored.size)
        assertEquals(OutboxStatus.ERROR.name, e.outboxDao.rows.value.single().status)
        assertEquals(listOf("Áfidos" to "El cultivo está finalizado"), e.notices.sent)
    }

    @Test
    fun `una rechazada se puede reintentar y llega al servidor`() = runTest {
        val e = fitoEnv()
        val id = e.repository.create(1, contingenciaInput)!!
        e.api.onCrear = { throw httpError(400, """{"message":"Rechazada"}""") }
        e.engine.run(1)
        e.api.onCrear = { contingencia(101, it.nombre) }

        e.repository.retry(id)
        e.engine.run(1)

        assertNull(e.dao.get(id))
        assertEquals(SyncState.SYNCED.name, e.dao.get(101)!!.syncState)
    }

    @Test
    fun `descartar una rechazada la borra con sus fotos y su pendiente`() = runTest {
        val e = fitoEnv()
        val id = e.repository.create(1, contingenciaInput)!!
        e.api.onCrear = { throw httpError(400, """{"message":"Rechazada"}""") }
        e.engine.run(1)

        e.repository.discard(id)

        assertNull(e.dao.get(id))
        assertTrue(e.files.stored.isEmpty())
        assertTrue(e.outboxDao.rows.value.isEmpty())
    }

    @Test
    fun `sin red se reintenta despues y no se duplica si el intento anterior si llego`() = runTest {
        val e = fitoEnv()
        e.repository.create(1, contingenciaInput)
        e.api.onCrear = { throw IOException("tiempo agotado") }
        e.engine.run(1)
        assertEquals(1, e.outboxDao.rows.value.size)

        // El primer intento sí llegó al servidor, pero la respuesta se perdió.
        e.api.server = mutableListOf(contingencia(77, "Áfidos"))
        e.api.onCrear = { contingencia(100, it.nombre) }
        e.engine.run(1)

        assertEquals(1, e.api.createCalls)
        assertNotNull(e.dao.get(77))
        assertTrue(e.outboxDao.rows.value.isEmpty())
    }

    @Test
    fun `actualizar conserva lo pendiente y las fotos ya bajadas`() = runTest {
        val e = fitoEnv()
        e.api.server = mutableListOf(contingencia(5).copy(evidencias = listOf("data:image/jpeg;base64,AAAA")))
        e.repository.refresh()
        e.repository.refreshPhotos(5)
        val pendiente = e.repository.create(1, contingenciaInput)!!

        e.repository.refresh()

        assertNotNull(e.dao.get(pendiente))
        assertEquals(SyncState.PENDING.name, e.dao.get(pendiente)!!.syncState)
        assertEquals(1, e.repository.observe(5).first()!!.fotos.size)
    }

    @Test
    fun `cada usuario ve solo sus pendientes y cerrar sesion conserva lo no enviado`() = runTest {
        val e = fitoEnv()
        e.api.server = mutableListOf(contingencia(5))
        e.repository.refresh()
        val pendiente = e.repository.create(1, contingenciaInput)!!
        e.dao.upsert(e.dao.get(pendiente)!!.copy(id = -1, ownerId = 2))

        val visibles = e.repository.observeByCultivo(1).first().map { it.id }
        assertTrue(5L in visibles)
        assertTrue(-1L !in visibles)

        e.repository.clearSynced()

        assertNull(e.dao.get(5))
        assertNotNull(e.dao.get(pendiente))
    }
}
