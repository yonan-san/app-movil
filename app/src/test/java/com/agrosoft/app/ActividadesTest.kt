package com.agrosoft.app

import com.agrosoft.app.core.media.firstThatFits
import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.notifications.SyncNotifier
import com.agrosoft.app.core.session.AppRole
import com.agrosoft.app.core.session.SessionManager
import com.agrosoft.app.core.session.SessionUser
import com.agrosoft.app.core.sync.OutboxRepository
import com.agrosoft.app.core.sync.OutboxStatus
import com.agrosoft.app.core.sync.SyncEngine
import com.agrosoft.app.core.sync.SyncResult
import com.agrosoft.app.data.actividades.ActividadDto
import com.agrosoft.app.data.actividades.ActividadEntity
import com.agrosoft.app.data.actividades.ActividadEstado
import com.agrosoft.app.data.actividades.ActividadInput
import com.agrosoft.app.data.actividades.ActividadesApi
import com.agrosoft.app.data.actividades.ActividadesDao
import com.agrosoft.app.data.actividades.ActividadesMetaEntity
import com.agrosoft.app.data.actividades.ActividadesRepository
import com.agrosoft.app.data.actividades.ActividadesSyncHandler
import com.agrosoft.app.data.actividades.ActualizarActividadBody
import com.agrosoft.app.data.actividades.CompletarBody
import com.agrosoft.app.data.actividades.CrearActividadBody
import com.agrosoft.app.data.actividades.EvidenceFiles
import com.agrosoft.app.data.actividades.EvidenciaBody
import com.agrosoft.app.data.actividades.EvidenciaDto
import com.agrosoft.app.data.actividades.EvidenciaEntity
import com.agrosoft.app.data.actividades.ResponsableActividad
import com.agrosoft.app.data.actividades.SyncState
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

internal class FakeActividadesDao : ActividadesDao {
    val rows = MutableStateFlow<List<ActividadEntity>>(emptyList())
    val evidences = MutableStateFlow<List<EvidenciaEntity>>(emptyList())
    val meta = MutableStateFlow<List<Long>>(emptyList())

    override fun observeByCultivo(cultivoId: Long, userId: Int): Flow<List<ActividadEntity>> = rows.map { list ->
        list.filter { it.cultivoId == cultivoId && (it.syncState == SyncState.SYNCED.name || it.ownerId == userId) }
    }

    override fun observe(id: Long) = rows.map { list -> list.firstOrNull { it.id == id } }
    override suspend fun get(id: Long) = rows.value.firstOrNull { it.id == id }
    override suspend fun syncedIds() = rows.value.filter { it.syncState == SyncState.SYNCED.name }.map { it.id }
    override fun observeRejectedCount(userId: Int) =
        rows.map { list -> list.count { it.syncState == SyncState.REJECTED.name && it.ownerId == userId } }

    override fun observeUpdatedAt(): Flow<List<Long>> = meta
    override suspend fun upsert(item: ActividadEntity) { rows.value = rows.value.filterNot { it.id == item.id } + item }
    override suspend fun insertIgnoring(items: List<ActividadEntity>) {
        rows.value = rows.value + items.filter { n -> rows.value.none { it.id == n.id } }
    }
    override suspend fun insertMeta(meta: ActividadesMetaEntity) { this.meta.value = listOf(meta.updatedAt) }
    override suspend fun deleteSynced() { rows.value = rows.value.filterNot { it.syncState == SyncState.SYNCED.name } }
    override suspend fun delete(id: Long) { rows.value = rows.value.filterNot { it.id == id } }
    override suspend fun deleteMeta() { meta.value = emptyList() }
    override suspend fun remapCultivo(oldId: Long, newId: Long) {
        rows.value = rows.value.map { if (it.cultivoId == oldId) it.copy(cultivoId = newId) else it }
    }
    override suspend fun changeId(oldId: Long, newId: Long) {
        rows.value = rows.value.map { if (it.id == oldId) it.copy(id = newId) else it }
    }
    override suspend fun changeEvidenceOwner(oldId: Long, newId: Long) {
        evidences.value = evidences.value.map { if (it.actividadId == oldId) it.copy(actividadId = newId) else it }
    }

    override fun observeEvidences(actividadId: Long, userId: Int) = evidences.map { list ->
        list.filter { it.actividadId == actividadId && (it.syncState == SyncState.SYNCED.name || it.ownerId == userId) }
    }
    override suspend fun getEvidence(id: Long) = evidences.value.firstOrNull { it.id == id }
    override suspend fun evidencesOf(actividadId: Long) = evidences.value.filter { it.actividadId == actividadId }
    override suspend fun syncedEvidences() = evidences.value.filter { it.syncState == SyncState.SYNCED.name }
    override suspend fun upsertEvidence(item: EvidenciaEntity) {
        evidences.value = evidences.value.filterNot { it.id == item.id } + item
    }
    override suspend fun deleteEvidence(id: Long) { evidences.value = evidences.value.filterNot { it.id == id } }
    override suspend fun deleteEvidencesOf(actividadId: Long) {
        evidences.value = evidences.value.filterNot { it.actividadId == actividadId }
    }
    override suspend fun deleteSyncedEvidences() {
        evidences.value = evidences.value.filterNot { it.syncState == SyncState.SYNCED.name }
    }
}

private class FakeFiles : EvidenceFiles {
    val stored = mutableMapOf<String, ByteArray>()
    override fun save(bytes: ByteArray): String = "foto${stored.size + 1}.jpg".also { stored[it] = bytes }
    override fun saveDataUrl(dataUrl: String): String = save(dataUrl.toByteArray())
    override fun read(name: String) = stored[name]
    override fun readDataUrl(name: String) = stored[name]?.let { "data:image/jpeg;base64,$name" }
    override fun delete(names: List<String>) { names.forEach { stored.remove(it) } }
}

private class FakeApi : ActividadesApi {
    var server = mutableListOf<ActividadDto>()
    var onCrear: (CrearActividadBody) -> ActividadDto = { dto(100, nombre = it.nombre, estado = it.estado ?: "pendiente") }
    var onActualizar: (Long, ActualizarActividadBody) -> ActividadDto = { id, b -> dto(id, nombre = b.nombre, estado = b.estado) }
    var onCompletar: (Long) -> ActividadDto = { id -> dto(id, estado = "completada") }
    var onEvidencia: (Long, EvidenciaBody) -> EvidenciaDto = { id, b -> EvidenciaDto(500, id, b.descripcion, b.imagenes.orEmpty(), "2026-12-01") }
    val calls = mutableListOf<String>()
    var evidenceSent: EvidenciaBody? = null

    override suspend fun actividades() = server.toList()
    override suspend fun crear(body: CrearActividadBody): ActividadDto { calls += "crear"; return onCrear(body) }
    override suspend fun actualizar(id: Long, body: ActualizarActividadBody): ActividadDto {
        calls += "actualizar:$id"; return onActualizar(id, body)
    }
    override suspend fun completar(id: Long, body: CompletarBody): ActividadDto { calls += "completar:$id"; return onCompletar(id) }
    override suspend fun evidencias(id: Long) = emptyList<EvidenciaDto>()
    override suspend fun crearEvidencia(id: Long, body: EvidenciaBody): EvidenciaDto {
        calls += "evidencia:$id"; evidenceSent = body; return onEvidencia(id, body)
    }
}

private fun dto(
    id: Long,
    nombre: String = "Poda de prueba",
    estado: String = "pendiente",
    cultivoId: Long = 1,
    creadoPor: Long? = 1,
) = ActividadDto(
    id = id, nombre = nombre, tipo = "Mantenimiento", subtipo = "Poda", cultivoId = cultivoId,
    fecha = "2026-12-01T12:00:00.000Z", descripcion = "", estado = estado, creadoPorUsuarioId = creadoPor,
)

private class Notices : SyncNotifier {
    val sent = mutableListOf<Pair<String, String>>()
    override fun rejected(subject: String, reason: String) { sent += subject to reason }
}

private val input = ActividadInput(
    nombre = "Poda de prueba", tipo = "Mantenimiento", subtipo = "Poda", estado = ActividadEstado.PENDIENTE,
    fecha = "2026-12-01T12:00:00", plantas = 10, descripcion = "",
    responsable = ResponsableActividad(usuarioId = 1, nombre = "Carlos Prueba"),
)

private class Env {
    val api = FakeApi()
    val dao = FakeActividadesDao()
    val files = FakeFiles()
    val outboxDao = FakeOutboxDao()
    val notices = Notices()
    private var tick = 1_000L
    private val user = SessionUser(1, "Carlos", "Prueba", "t@a.co", "ENCARGADO_TECNICO")
    private val session = SessionManager(FakeSessionStore(), clock = { 0L })
    private val caller = ApiCaller({ true })
    val outbox = OutboxRepository(outboxDao, session, FakeScheduler(), clock = { 0L })
    val repository = ActividadesRepository(api, dao, outbox, files, caller, userId = { 1 }, clock = { tick++ })
    val engine = SyncEngine(outboxDao, listOf(ActividadesSyncHandler(api, dao, outboxDao, files, caller, notices)))

    suspend fun open() { session.open("token", user, AppRole.TECNICO) }
}

private suspend fun env(): Env = Env().also { it.open() }

class ActividadesTest {

    @Test
    fun `crear sin internet guarda la actividad pendiente con id local y la encola`() = runTest {
        val e = env()

        val id = e.repository.create(1, input)!!

        assertTrue(id < 0)
        val row = e.dao.get(id)!!
        assertEquals(SyncState.PENDING.name, row.syncState)
        val queued = e.outboxDao.rows.value.single()
        assertEquals("CREATE", queued.operation)
        assertEquals(id, queued.localId)
        assertTrue(queued.payload.contains("\"usuarioId\":1"))
    }

    @Test
    fun `editar una actividad que aun no se creo se une a su creacion`() = runTest {
        val e = env()
        val id = e.repository.create(1, input)!!

        e.repository.update(id, input.copy(nombre = "Poda corregida"))

        assertEquals(1, e.outboxDao.rows.value.size)
        assertTrue(e.outboxDao.rows.value.single().payload.contains("Poda corregida"))
        // Conserva el responsable de la creación.
        assertTrue(e.outboxDao.rows.value.single().payload.contains("\"usuarioId\":1"))
        assertEquals("Poda corregida", e.dao.get(id)!!.nombre)
    }

    @Test
    fun `crear y completar sin internet se envian en orden y quedan sincronizadas`() = runTest {
        val e = env()
        val id = e.repository.create(1, input)!!
        assertTrue(e.repository.complete(id))
        // Antes de enviar: completada, pendiente de sincronizar.
        assertEquals(ActividadEstado.COMPLETADA, e.dao.get(id)!!.estado)
        assertEquals(SyncState.PENDING.name, e.dao.get(id)!!.syncState)
        assertEquals(listOf("CREATE", "COMPLETE"), e.outboxDao.rows.value.map { it.operation })

        val result = e.engine.run(1)

        assertEquals(SyncResult.DONE, result)
        assertEquals(listOf("crear", "completar:100"), e.api.calls)
        assertNull(e.dao.get(id))
        val synced = e.dao.get(100)!!
        assertEquals(SyncState.SYNCED.name, synced.syncState)
        assertEquals(ActividadEstado.COMPLETADA, synced.estado)
        assertTrue(e.outboxDao.rows.value.isEmpty())
    }

    @Test
    fun `si el servidor rechaza completar la actividad vuelve a su estado anterior con el motivo y se avisa`() = runTest {
        val e = env()
        e.api.server = mutableListOf(dto(5, estado = "en_progreso"))
        e.repository.refresh()
        assertTrue(e.repository.complete(5))
        assertEquals(ActividadEstado.COMPLETADA, e.dao.get(5)!!.estado)
        e.api.onCompletar = { throw httpError(400, """{"message":"No hay suficiente inventario del insumo 3"}""") }

        val result = e.engine.run(1)

        assertEquals(SyncResult.DONE, result)
        val row = e.dao.get(5)!! // no se pierde nada
        assertEquals("en_progreso", row.estado) // volvió a su estado anterior
        assertEquals(SyncState.REJECTED.name, row.syncState)
        assertEquals("No hay suficiente inventario del insumo 3", row.syncError) // motivo visible
        assertEquals(1, row.ownerId) // lo ve su dueño y cuenta en el aviso de la lista
        assertEquals(listOf("Poda de prueba" to "No hay suficiente inventario del insumo 3"), e.notices.sent) // aviso
        assertTrue(e.outboxDao.rows.value.isEmpty())
        assertEquals(1, e.dao.observeRejectedCount(1).first()) // cuenta en el aviso de la lista
    }

    @Test
    fun `el rechazo al completar una actividad creada sin red la deja como el servidor la creo`() = runTest {
        val e = env()
        val id = e.repository.create(1, input)!!
        e.repository.complete(id)
        e.api.onCompletar = { throw httpError(400, """{"message":"El cultivo está finalizado"}""") }

        e.engine.run(1)

        assertNull(e.dao.get(id))
        val row = e.dao.get(100)!!
        assertEquals(ActividadEstado.PENDIENTE, row.estado)
        assertEquals(SyncState.REJECTED.name, row.syncState)
        assertEquals("El cultivo está finalizado", row.syncError)
        assertEquals(1, e.notices.sent.size)
    }

    @Test
    fun `corregir una actividad rechazada y completarla otra vez la envia de nuevo`() = runTest {
        val e = env()
        e.api.server = mutableListOf(dto(5))
        e.repository.refresh()
        e.repository.complete(5)
        e.api.onCompletar = { throw httpError(400, """{"message":"Inventario insuficiente"}""") }
        e.engine.run(1)
        assertEquals(SyncState.REJECTED.name, e.dao.get(5)!!.syncState)

        e.api.onCompletar = { id -> dto(id, estado = "completada") }
        assertTrue(e.repository.complete(5))
        assertEquals(SyncState.PENDING.name, e.dao.get(5)!!.syncState)
        assertNull(e.dao.get(5)!!.syncError)
        e.engine.run(1)

        val row = e.dao.get(5)!!
        assertEquals(SyncState.SYNCED.name, row.syncState)
        assertEquals(ActividadEstado.COMPLETADA, row.estado)
    }

    @Test
    fun `sin red al completar se conserva todo y se reintenta despues`() = runTest {
        val e = env()
        e.api.server = mutableListOf(dto(5))
        e.repository.refresh()
        e.repository.complete(5)
        e.api.onCompletar = { throw IOException("sin red") }

        assertEquals(SyncResult.RETRY, e.engine.run(1))

        assertEquals(SyncState.PENDING.name, e.dao.get(5)!!.syncState)
        assertEquals(ActividadEstado.COMPLETADA, e.dao.get(5)!!.estado)
        assertEquals(1, e.outboxDao.rows.value.size)
        assertTrue(e.notices.sent.isEmpty())

        e.api.onCompletar = { id -> dto(id, estado = "completada") }
        assertEquals(SyncResult.DONE, e.engine.run(1))
        assertEquals(SyncState.SYNCED.name, e.dao.get(5)!!.syncState)
    }

    @Test
    fun `completar una actividad que el servidor ya tenia completada se da por enviada`() = runTest {
        val e = env()
        e.api.server = mutableListOf(dto(5))
        e.repository.refresh()
        e.repository.complete(5)
        e.api.onCompletar = { throw httpError(400, """{"message":"La actividad ya está completada"}""") }

        e.engine.run(1)

        val row = e.dao.get(5)!!
        assertEquals(SyncState.SYNCED.name, row.syncState)
        assertEquals(ActividadEstado.COMPLETADA, row.estado)
        assertTrue(e.notices.sent.isEmpty())
    }

    @Test
    fun `un intento de crear sin respuesta no duplica la actividad al reintentar`() = runTest {
        val e = env()
        val id = e.repository.create(1, input)!!
        e.api.onCrear = { throw IOException("tiempo agotado") }
        assertEquals(SyncResult.RETRY, e.engine.run(1))
        // En realidad el servidor sí la había creado.
        e.api.server = mutableListOf(dto(77))
        e.api.calls.clear()

        assertEquals(SyncResult.DONE, e.engine.run(1))

        assertFalse(e.api.calls.contains("crear")) // no se vuelve a crear
        assertNull(e.dao.get(id))
        assertEquals(SyncState.SYNCED.name, e.dao.get(77)!!.syncState)
    }

    @Test
    fun `una creacion rechazada se conserva en el telefono con su motivo y se puede reintentar o descartar`() = runTest {
        val e = env()
        val id = e.repository.create(1, input)!!
        e.repository.addEvidence(id, "Foto del daño", listOf(byteArrayOf(1, 2)))
        e.api.onCrear = { throw httpError(400, """{"message":"No se puede registrar en un cultivo finalizado"}""") }

        e.engine.run(1)

        val row = e.dao.get(id)!!
        assertEquals(SyncState.REJECTED.name, row.syncState)
        assertEquals("No se puede registrar en un cultivo finalizado", row.syncError)
        assertEquals(1, e.notices.sent.size)
        // La creación y lo que dependía de ella siguen en la cola, con error, sin perderse.
        assertEquals(listOf("CREATE", "EVIDENCE"), e.outboxDao.rows.value.map { it.operation })
        assertTrue(e.outboxDao.rows.value.all { it.status == OutboxStatus.ERROR.name })

        e.repository.retry(id)
        assertEquals(SyncState.PENDING.name, e.dao.get(id)!!.syncState)
        assertTrue(e.outboxDao.rows.value.all { it.status == OutboxStatus.PENDING.name })

        e.repository.discard(id)
        assertNull(e.dao.get(id))
        assertTrue(e.outboxDao.rows.value.isEmpty())
        assertTrue(e.dao.evidences.value.isEmpty())
        assertTrue(e.files.stored.isEmpty())
    }

    @Test
    fun `la evidencia espera a su actividad y se envia con el id real y las fotos en base64`() = runTest {
        val e = env()
        val id = e.repository.create(1, input)!!
        assertTrue(e.repository.addEvidence(id, "Planta sana", listOf(byteArrayOf(1), byteArrayOf(2))))
        assertEquals(listOf("CREATE", "EVIDENCE"), e.outboxDao.rows.value.map { it.operation })

        e.engine.run(1)

        assertEquals(listOf("crear", "evidencia:100"), e.api.calls)
        assertEquals(2, e.api.evidenceSent!!.imagenes!!.size)
        assertTrue(e.api.evidenceSent!!.imagenes!!.all { it.startsWith("data:image/jpeg;base64,") })
        val evidence = e.dao.evidences.value.single()
        assertEquals(500L, evidence.id)
        assertEquals(100L, evidence.actividadId)
        assertEquals(SyncState.SYNCED.name, evidence.syncState)
        assertEquals(2, e.files.stored.size) // las fotos siguen para verlas sin internet
    }

    @Test
    fun `una evidencia en cola no impide que la actividad quede sincronizada`() = runTest {
        val e = env()
        e.api.server = mutableListOf(dto(5))
        e.repository.refresh()
        e.repository.complete(5)
        e.repository.addEvidence(5, "Foto del riego", listOf(byteArrayOf(1)))

        e.engine.run(1)

        assertEquals(SyncState.SYNCED.name, e.dao.get(5)!!.syncState)
        assertEquals(SyncState.SYNCED.name, e.dao.evidences.value.single().syncState)
        assertTrue(e.outboxDao.rows.value.isEmpty())
    }

    @Test
    fun `una evidencia rechazada queda marcada con el motivo sin perderse`() = runTest {
        val e = env()
        e.api.server = mutableListOf(dto(5))
        e.repository.refresh()
        e.repository.addEvidence(5, "Foto", listOf(byteArrayOf(9)))
        e.api.onEvidencia = { _, _ -> throw httpError(400, """{"message":"Una imagen es demasiado grande"}""") }

        e.engine.run(1)

        val evidence = e.dao.evidences.value.single()
        assertEquals(SyncState.REJECTED.name, evidence.syncState)
        assertEquals("Una imagen es demasiado grande", evidence.syncError)
        assertEquals(1, e.notices.sent.size)
        assertEquals(1, e.files.stored.size)
    }

    @Test
    fun `actualizar el listado conserva lo pendiente y reemplaza lo ya sincronizado`() = runTest {
        val e = env()
        e.api.server = mutableListOf(dto(5, nombre = "Vieja"), dto(8, nombre = "Se borró en el servidor"))
        e.repository.refresh()
        val local = e.repository.create(1, input)!!
        e.repository.update(5, input.copy(nombre = "Editada sin red"))

        e.api.server = mutableListOf(dto(5, nombre = "Versión del servidor"), dto(6, nombre = "Nueva"))
        e.repository.refresh()

        assertEquals("Editada sin red", e.dao.get(5)!!.nombre) // el cambio pendiente no lo pisa el servidor
        assertNotNull(e.dao.get(local))
        assertEquals("Nueva", e.dao.get(6)!!.nombre)
        assertNull(e.dao.get(8)) // lo sincronizado se reemplaza completo
    }

    @Test
    fun `una actividad completada ya no se edita y cada usuario ve solo sus pendientes`() = runTest {
        val e = env()
        e.api.server = mutableListOf(dto(5, estado = "completada"))
        e.repository.refresh()
        assertFalse(e.repository.update(5, input))
        assertFalse(e.repository.complete(5))

        val id = e.repository.create(1, input)!!
        assertEquals(1, e.dao.observeByCultivo(1, 1).first().count { it.id == id })
        assertEquals(0, e.dao.observeByCultivo(1, 2).first().count { it.id == id })
    }

    @Test
    fun `cerrar sesion borra lo sincronizado pero nunca lo pendiente`() = runTest {
        val e = env()
        e.api.server = mutableListOf(dto(5))
        e.repository.refresh()
        val id = e.repository.create(1, input)!!

        e.repository.clearSynced()

        assertNull(e.dao.get(5))
        assertNotNull(e.dao.get(id))
        assertEquals(1, e.outboxDao.rows.value.size)
    }

    @Test
    fun `la compresion elige la primera calidad que cabe en el limite`() {
        val sizes = mapOf(85 to 500, 75 to 450, 65 to 300, 55 to 200)
        assertEquals(300, firstThatFits(400, listOf(85, 75, 65, 55)) { ByteArray(sizes.getValue(it)) }!!.size)
        assertNull(firstThatFits(100, listOf(85, 75, 65, 55)) { ByteArray(sizes.getValue(it)) })
    }
}
