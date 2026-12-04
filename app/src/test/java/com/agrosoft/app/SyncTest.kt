package com.agrosoft.app

import com.agrosoft.app.core.permissions.Permiso
import com.agrosoft.app.core.permissions.UserPermissions
import com.agrosoft.app.core.session.SessionManager
import com.agrosoft.app.core.session.SessionUser
import com.agrosoft.app.core.session.StoredSession
import com.agrosoft.app.core.sync.OutboxDao
import com.agrosoft.app.core.sync.OutboxEntity
import com.agrosoft.app.core.sync.OutboxRepository
import com.agrosoft.app.core.sync.OutboxStatus
import com.agrosoft.app.core.sync.SyncEngine
import com.agrosoft.app.core.sync.SyncHandler
import com.agrosoft.app.core.sync.SyncOutcome
import com.agrosoft.app.core.sync.SyncResult
import com.agrosoft.app.core.sync.SyncScheduler
import com.agrosoft.app.feature.main.tecnico.TecnicoTab
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

internal class FakeOutboxDao : OutboxDao {
    val rows = MutableStateFlow<List<OutboxEntity>>(emptyList())
    private var nextId = 1L

    override suspend fun insert(entry: OutboxEntity): Long {
        val saved = entry.copy(id = nextId++)
        rows.value = rows.value + saved
        return saved.id
    }

    override fun observeCount(userId: Int): Flow<Int> = rows.map { list -> list.count { it.userId == userId } }
    override fun observeAll(userId: Int): Flow<List<OutboxEntity>> = rows.map { list -> list.filter { it.userId == userId } }

    override suspend fun nextPending(userId: Int, afterId: Long) =
        rows.value.filter { it.userId == userId && it.status == OutboxStatus.PENDING.name && it.id > afterId }.minByOrNull { it.id }

    override suspend fun delete(id: Long) { rows.value = rows.value.filterNot { it.id == id } }
    override suspend fun recordAttempt(id: Long, error: String?) = update(id) { it.copy(attempts = it.attempts + 1, lastError = error) }
    override suspend fun markError(id: Long, error: String) =
        update(id) { it.copy(status = OutboxStatus.ERROR.name, attempts = it.attempts + 1, lastError = error) }

    override suspend fun retryErrors(userId: Int) {
        rows.value = rows.value.map {
            if (it.userId == userId && it.status == OutboxStatus.ERROR.name) it.copy(status = OutboxStatus.PENDING.name, lastError = null) else it
        }
    }

    override suspend fun pendingCount(userId: Int) =
        rows.value.count { it.userId == userId && it.status == OutboxStatus.PENDING.name }

    override suspend fun findOpen(userId: Int, module: String, operation: String, localId: Long) =
        rows.value.firstOrNull {
            it.userId == userId && it.module == module && it.operation == operation && it.localId == localId
        }

    override suspend fun updatePayload(id: Long, payload: String) =
        update(id) { it.copy(payload = payload, status = OutboxStatus.PENDING.name, lastError = null) }

    override suspend fun deleteForLocal(userId: Int, module: String, localId: Long) {
        rows.value = rows.value.filterNot { it.userId == userId && it.module == module && it.localId == localId }
    }

    override suspend fun rewritePayload(userId: Int, module: String, old: String, new: String) {
        rows.value = rows.value.map {
            if (it.userId == userId && it.module == module) it.copy(payload = it.payload.replace(old, new)) else it
        }
    }

    override suspend fun remapLocalId(userId: Int, module: String, oldId: Long, newId: Long) {
        rows.value = rows.value.map {
            if (it.userId == userId && it.module == module && it.localId == oldId) it.copy(localId = newId) else it
        }
    }

    override suspend fun countOthers(userId: Int, module: String, localId: Long, exceptId: Long, ignoredOperation: String) =
        rows.value.count {
            it.userId == userId && it.module == module && it.localId == localId && it.id != exceptId &&
                it.operation != ignoredOperation
        }

    private fun update(id: Long, change: (OutboxEntity) -> OutboxEntity) {
        rows.value = rows.value.map { if (it.id == id) change(it) else it }
    }
}

private class FakeHandler(
    override val module: String = "actividades",
    private val outcome: (OutboxEntity) -> SyncOutcome,
) : SyncHandler {
    val sent = mutableListOf<Long>()
    override suspend fun send(entry: OutboxEntity): SyncOutcome { sent += entry.id; return outcome(entry) }
}

internal class FakeScheduler : SyncScheduler {
    var requests = 0
    override fun requestSync() { requests++ }
}

private fun entry(userId: Int, module: String = "actividades") =
    OutboxEntity(userId = userId, module = module, operation = "CREATE", payload = "{}", createdAt = 0)

class SyncTest {

    @Test
    fun `envia en orden y vacia la cola`() = runTest {
        val dao = FakeOutboxDao().apply { insert(entry(1)); insert(entry(1)) }
        val handler = FakeHandler { SyncOutcome.Success }

        val result = SyncEngine(dao, listOf(handler)).run(1)

        assertEquals(SyncResult.DONE, result)
        assertEquals(listOf(1L, 2L), handler.sent)
        assertTrue(dao.rows.value.isEmpty())
    }

    @Test
    fun `sin red se detiene y conserva todo`() = runTest {
        val dao = FakeOutboxDao().apply { insert(entry(1)); insert(entry(1)) }
        val handler = FakeHandler { SyncOutcome.RetryLater }

        val result = SyncEngine(dao, listOf(handler)).run(1)

        assertEquals(SyncResult.RETRY, result)
        // No salta a la segunda: se respeta el orden.
        assertEquals(listOf(1L), handler.sent)
        assertEquals(2, dao.rows.value.size)
        assertEquals(1, dao.rows.value.first().attempts)
    }

    @Test
    fun `un rechazo queda con error y sigue con la siguiente`() = runTest {
        val dao = FakeOutboxDao().apply { insert(entry(1)); insert(entry(1)) }
        val handler = FakeHandler { if (it.id == 1L) SyncOutcome.Rejected("Datos inválidos") else SyncOutcome.Success }

        val result = SyncEngine(dao, listOf(handler)).run(1)

        assertEquals(SyncResult.DONE, result)
        val left = dao.rows.value.single()
        assertEquals(OutboxStatus.ERROR.name, left.status)
        assertEquals("Datos inválidos", left.lastError)
    }

    @Test
    fun `token vencido detiene la cola sin borrar nada`() = runTest {
        val dao = FakeOutboxDao().apply { insert(entry(1)) }

        val result = SyncEngine(dao, listOf(FakeHandler { SyncOutcome.Unauthorized })).run(1)

        assertEquals(SyncResult.UNAUTHORIZED, result)
        assertEquals(1, dao.rows.value.size)
        assertEquals(OutboxStatus.PENDING.name, dao.rows.value.single().status)
    }

    @Test
    fun `solo envia los pendientes del usuario con sesion`() = runTest {
        val dao = FakeOutboxDao().apply { insert(entry(1)); insert(entry(2)) }
        val handler = FakeHandler { SyncOutcome.Success }

        SyncEngine(dao, listOf(handler)).run(1)

        assertEquals(listOf(1L), handler.sent)
        assertEquals(2, dao.rows.value.single().userId)
    }

    @Test
    fun `modulo sin manejador queda con error`() = runTest {
        val dao = FakeOutboxDao().apply { insert(entry(1, module = "desconocido")) }

        val result = SyncEngine(dao, emptyList()).run(1)

        assertEquals(SyncResult.DONE, result)
        assertEquals(OutboxStatus.ERROR.name, dao.rows.value.single().status)
    }

    @Test
    fun `la cola cuenta por usuario y se conserva al cerrar sesion`() = runTest {
        val dao = FakeOutboxDao()
        val scheduler = FakeScheduler()
        val store = FakeSessionStore(StoredSession("token", SessionUser(1, "Ana", "Pérez", "a@a.com", "ENCARGADO_TECNICO")))
        val session = SessionManager(store, clock = { 0L })
        val outbox = OutboxRepository(dao, session, scheduler, clock = { 0L })

        // Sin sesión abierta no se guarda nada.
        assertFalse(outbox.enqueue("actividades", "CREATE", "{}"))

        val user = SessionUser(1, "Ana", "Pérez", "a@a.com", "ENCARGADO_TECNICO")
        session.open("token", user, com.agrosoft.app.core.session.AppRole.TECNICO)
        assertTrue(outbox.enqueue("actividades", "CREATE", "{}"))
        assertEquals(1, outbox.pendingCount.first())
        assertEquals(1, scheduler.requests)

        // Otro usuario no ve los pendientes de la cuenta anterior, y estos siguen guardados.
        session.close(com.agrosoft.app.core.session.LogoutReason.USER)
        assertEquals(0, outbox.pendingCount.first())
        assertEquals(1, dao.rows.value.size)
        session.open("token", user.copy(id = 2), com.agrosoft.app.core.session.AppRole.TECNICO)
        assertEquals(0, outbox.pendingCount.first())
        session.open("token", user, com.agrosoft.app.core.session.AppRole.TECNICO)
        assertEquals(1, outbox.pendingCount.first())
    }

    @Test
    fun `las pestanas del tecnico dependen de sus permisos`() {
        assertEquals(
            listOf(TecnicoTab.HOME, TecnicoTab.NOTIFICATIONS),
            TecnicoTab.visibleFor(UserPermissions()),
        )
        assertEquals(
            listOf(TecnicoTab.HOME, TecnicoTab.TERRITORY, TecnicoTab.NOTIFICATIONS),
            TecnicoTab.visibleFor(UserPermissions(setOf(Permiso.TERRITORIO_VER))),
        )
    }
}
