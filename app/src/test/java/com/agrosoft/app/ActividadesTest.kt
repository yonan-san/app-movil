package com.agrosoft.app

import com.agrosoft.app.core.media.firstThatFits
import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.notifications.SyncNotifier
import com.agrosoft.app.core.session.AppRole
import com.agrosoft.app.core.session.SessionManager
import com.agrosoft.app.core.session.SessionUser
import com.agrosoft.app.core.sync.OutboxRepository
import com.agrosoft.app.core.sync.SyncEngine
import com.agrosoft.app.data.actividades.ActividadDto
import com.agrosoft.app.data.actividades.ActividadEntity
import com.agrosoft.app.data.actividades.ActividadEstado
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
import com.agrosoft.app.data.actividades.SyncState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

internal class FakeActividadesDao : ActividadesDao {
    val rows = MutableStateFlow<List<ActividadEntity>>(emptyList())
    val evidences = MutableStateFlow<List<EvidenciaEntity>>(emptyList())
    val meta = MutableStateFlow<List<Long>>(emptyList())

    override fun observeByCultivo(cultivoId: Long, userId: Int): Flow<List<ActividadEntity>> = rows.map { list ->
        list.filter { it.cultivoId == cultivoId && (it.syncState == SyncState.SYNCED.name || it.ownerId == userId) }
    }
    override fun observeAll(userId: Int): Flow<List<ActividadEntity>> = rows.map { list ->
        list.filter { it.syncState == SyncState.SYNCED.name || it.ownerId == userId }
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

/** Una actividad pendiente de enviar, como la que dejaron versiones anteriores (la app ya no las crea). */
private fun pendiente(id: Long, owner: Int = 1) = ActividadEntity(
    id = id, cultivoId = 1, nombre = "Poda pendiente", tipo = "Mantenimiento", subtipo = "Poda",
    descripcion = "", estado = ActividadEstado.PENDIENTE, fecha = "2026-12-01T12:00:00", cantidadPlantas = 10,
    horas = 0.0, costoManoObra = 0.0, responsables = "[]", syncState = SyncState.PENDING.name, syncError = null,
    base = null, ownerId = owner,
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
    fun `actualizar el listado conserva lo pendiente y reemplaza lo ya sincronizado`() = runTest {
        val e = env()
        e.api.server = mutableListOf(dto(5, nombre = "Vieja"), dto(8, nombre = "Se borró en el servidor"))
        e.repository.refresh()
        e.dao.upsert(pendiente(-1))

        e.api.server = mutableListOf(dto(5, nombre = "Versión del servidor"), dto(6, nombre = "Nueva"))
        e.repository.refresh()

        assertEquals("Versión del servidor", e.dao.get(5)!!.nombre)
        assertNotNull(e.dao.get(-1)) // lo pendiente no se pierde
        assertEquals("Nueva", e.dao.get(6)!!.nombre)
        assertNull(e.dao.get(8)) // lo sincronizado se reemplaza completo
    }

    @Test
    fun `la lista se lee de lo guardado y cada usuario ve solo sus pendientes`() = runTest {
        val e = env()
        e.api.server = mutableListOf(dto(5))
        e.repository.refresh()
        e.dao.upsert(pendiente(-1))

        assertEquals(setOf(5L, -1L), e.dao.observeByCultivo(1, 1).first().map { it.id }.toSet())
        assertEquals(setOf(5L), e.dao.observeByCultivo(1, 2).first().map { it.id }.toSet())
    }

    @Test
    fun `cerrar sesion borra lo sincronizado pero nunca lo pendiente`() = runTest {
        val e = env()
        e.api.server = mutableListOf(dto(5))
        e.repository.refresh()
        e.dao.upsert(pendiente(-1))

        e.repository.clearSynced()

        assertNull(e.dao.get(5))
        assertNotNull(e.dao.get(-1))
    }

    @Test
    fun `la compresion elige la primera calidad que cabe en el limite`() {
        val sizes = mapOf(85 to 500, 75 to 450, 65 to 300, 55 to 200)
        assertEquals(300, firstThatFits(400, listOf(85, 75, 65, 55)) { ByteArray(sizes.getValue(it)) }!!.size)
        assertNull(firstThatFits(100, listOf(85, 75, 65, 55)) { ByteArray(sizes.getValue(it)) })
    }
}
