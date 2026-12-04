package com.agrosoft.app

import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.session.AppRole
import com.agrosoft.app.core.session.SessionManager
import com.agrosoft.app.core.session.SessionUser
import com.agrosoft.app.core.sync.OutboxRepository
import com.agrosoft.app.core.sync.SyncEngine
import com.agrosoft.app.core.sync.SyncResult
import com.agrosoft.app.core.ui.components.NoticeTone
import com.agrosoft.app.data.notificaciones.ConteoDto
import com.agrosoft.app.data.notificaciones.NotificacionDto
import com.agrosoft.app.data.notificaciones.NotificacionEntity
import com.agrosoft.app.data.notificaciones.NotificacionesApi
import com.agrosoft.app.data.notificaciones.NotificacionesDao
import com.agrosoft.app.data.notificaciones.NotificacionesMetaEntity
import com.agrosoft.app.data.notificaciones.NotificacionesRepository
import com.agrosoft.app.data.notificaciones.NotificacionesSyncHandler
import com.agrosoft.app.feature.notificaciones.noticeTone
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

private class FakeNotificacionesDao : NotificacionesDao {
    val rows = MutableStateFlow<List<NotificacionEntity>>(emptyList())
    val meta = MutableStateFlow<List<NotificacionesMetaEntity>>(emptyList())

    override fun observe(userId: Int): Flow<List<NotificacionEntity>> =
        rows.map { l -> l.filter { it.ownerId == userId }.sortedByDescending { it.fecha } }
    override fun observeUnread(userId: Int) = rows.map { l -> l.count { it.ownerId == userId && !it.leida } }
    override fun observePendingRead(userId: Int) = rows.map { l -> l.count { it.ownerId == userId && it.pendingRead } }
    override fun observeServerUnread(userId: Int) = meta.map { l -> l.filter { it.ownerId == userId }.map { it.noLeidas } }
    override suspend fun get(id: Long) = rows.value.firstOrNull { it.id == id }
    override suspend fun count(userId: Int) = rows.value.count { it.ownerId == userId }
    override suspend fun pendingReadIds(userId: Int) = rows.value.filter { it.ownerId == userId && it.pendingRead }.map { it.id }
    override suspend fun insertIgnoring(items: List<NotificacionEntity>) {
        rows.value = rows.value + items.filter { n -> rows.value.none { it.id == n.id } }
    }
    override suspend fun deleteSynced(userId: Int) { rows.value = rows.value.filterNot { it.ownerId == userId && !it.pendingRead } }
    override suspend fun deleteAllSynced() { rows.value = rows.value.filter { it.pendingRead } }
    override suspend fun delete(id: Long) { rows.value = rows.value.filterNot { it.id == id } }
    override suspend fun markRead(id: Long) { rows.value = rows.value.map { if (it.id == id) it.copy(leida = true, pendingRead = true) else it } }
    override suspend fun confirmRead(id: Long) { rows.value = rows.value.map { if (it.id == id) it.copy(pendingRead = false) else it } }
    override suspend fun putMeta(meta: NotificacionesMetaEntity) {
        this.meta.value = this.meta.value.filterNot { it.ownerId == meta.ownerId } + meta
    }
    override fun observeUpdatedAt(userId: Int) = meta.map { l -> l.filter { it.ownerId == userId }.map { it.updatedAt } }
    override suspend fun setUnread(userId: Int, count: Int) {
        meta.value = meta.value.map { if (it.ownerId == userId) it.copy(noLeidas = count) else it }
    }
    override suspend fun serverUnread(userId: Int) = meta.value.firstOrNull { it.ownerId == userId }?.noLeidas
    override suspend fun deleteMeta() { meta.value = emptyList() }
}

private class FakeNotificacionesApi : NotificacionesApi {
    var server = mutableListOf<NotificacionDto>()
    var conteo = 0
    var failure: Throwable? = null
    val read = mutableListOf<Long>()

    override suspend fun listar(limite: Int): List<NotificacionDto> { failure?.let { throw it }; return server.toList() }
    override suspend fun conteo(): ConteoDto = ConteoDto(conteo)
    override suspend fun marcarLeida(id: Long): NotificacionDto {
        failure?.let { throw it }
        read += id
        return server.first { it.id == id }.copy(leida = true)
    }
}

private fun aviso(id: Long, leida: Boolean = false, tipo: String? = "actividad_asignada", fecha: String = "2026-10-23T12:00:00Z") =
    NotificacionDto(id, "Título $id", "Mensaje $id", leida, tipo, fecha)

private class NotiEnv {
    val api = FakeNotificacionesApi()
    val dao = FakeNotificacionesDao()
    val outboxDao = FakeOutboxDao()
    var user: Int? = 1
    private val session = SessionManager(FakeSessionStore(), clock = { 0L })
    private val caller = ApiCaller({ true })
    val outbox = OutboxRepository(outboxDao, session, FakeScheduler(), clock = { 0L })
    val repository = NotificacionesRepository(api, dao, outbox, caller, userId = { user })
    val engine = SyncEngine(outboxDao, listOf(NotificacionesSyncHandler(api, dao, caller)))

    suspend fun open() = session.open("token", SessionUser(1, "Carlos", "Prueba", "t@a.co", "ENCARGADO_TECNICO"), AppRole.TECNICO)
}

private suspend fun notiEnv() = NotiEnv().also { it.open() }

class NotificacionesTest {

    @Test
    fun `descargar guarda la lista y el conteo, y se ve sin internet`() = runTest {
        val e = notiEnv()
        e.api.server = mutableListOf(aviso(1), aviso(2, leida = true, fecha = "2026-10-24T12:00:00Z"))
        e.api.conteo = 1

        assertTrue(e.repository.refresh() is ApiResult.Success)
        e.api.failure = IOException("sin red")

        assertTrue(e.repository.refresh() is ApiResult.Failure) // sin red se conserva lo guardado
        val shown = e.repository.observe().first()
        assertEquals(listOf(2L, 1L), shown.map { it.id }) // más reciente primero
        assertEquals("Título 1", shown.last().titulo)
        assertEquals("Mensaje 1", shown.last().mensaje)
        assertFalse(shown.last().leida)
        assertTrue(e.repository.hasData())
    }

    @Test
    fun `tocar un aviso sin internet lo deja leido y en la cola, y despues se envia`() = runTest {
        val e = notiEnv()
        e.api.server = mutableListOf(aviso(1), aviso(2))
        e.api.conteo = 2
        e.repository.refresh()

        e.repository.markRead(1)

        assertTrue(e.repository.observe().first().first { it.id == 1L }.leida)
        assertEquals(1, e.outboxDao.rows.value.count { it.module == "notificaciones" && it.localId == 1L })
        assertTrue(e.api.read.isEmpty())

        assertEquals(SyncResult.DONE, e.engine.run(1))

        assertEquals(listOf(1L), e.api.read)
        assertTrue(e.outboxDao.rows.value.none { it.module == "notificaciones" })
        assertFalse(e.dao.get(1)!!.pendingRead)
    }

    @Test
    fun `una notificacion leida sin enviar sigue leida cuando se vuelve a descargar`() = runTest {
        val e = notiEnv()
        e.api.server = mutableListOf(aviso(1), aviso(2))
        e.api.conteo = 2
        e.repository.refresh()
        e.repository.markRead(1)

        e.repository.refresh() // el servidor todavía la tiene sin leer

        assertTrue(e.dao.get(1)!!.leida)
        assertTrue(e.dao.get(1)!!.pendingRead)
    }

    @Test
    fun `tocar una ya leida no vuelve a encolar nada`() = runTest {
        val e = notiEnv()
        e.api.server = mutableListOf(aviso(1, leida = true))
        e.repository.refresh()

        e.repository.markRead(1)

        assertTrue(e.outboxDao.rows.value.isEmpty())
    }

    @Test
    fun `sin red el envio se reintenta y si la notificacion ya no existe se da por enviado`() = runTest {
        val e = notiEnv()
        e.api.server = mutableListOf(aviso(1), aviso(2))
        e.repository.refresh()
        e.repository.markRead(1)
        e.repository.markRead(2)

        e.api.failure = IOException("sin red")
        assertEquals(SyncResult.RETRY, e.engine.run(1))
        assertEquals(2, e.outboxDao.rows.value.count { it.module == "notificaciones" })

        e.api.failure = HttpException(Response.error<Any>(404, """{"message":"Notificación no encontrada"}""".toResponseBody()))
        assertEquals(SyncResult.DONE, e.engine.run(1))
        assertNull(e.dao.get(1)) // la eliminaron en el servidor
        assertTrue(e.outboxDao.rows.value.none { it.module == "notificaciones" })
    }

    @Test
    fun `el numero del menu usa el conteo del servidor con internet y lo guardado sin internet`() = runTest {
        val e = notiEnv()
        e.api.server = mutableListOf(aviso(1), aviso(2))
        e.api.conteo = 7 // el servidor tiene más sin leer que las 2 guardadas (la lista trae un máximo)
        e.repository.refresh()

        assertEquals(7, e.repository.observeBadge(MutableStateFlow(true)).first())
        assertEquals(2, e.repository.observeBadge(MutableStateFlow(false)).first())

        e.repository.markRead(1) // leída sin avisar: baja en ambos casos
        assertEquals(6, e.repository.observeBadge(MutableStateFlow(true)).first())
        assertEquals(1, e.repository.observeBadge(MutableStateFlow(false)).first())

        e.engine.run(1) // confirmado: el conteo del servidor baja una y ya no hay pendientes
        assertEquals(6, e.repository.observeBadge(MutableStateFlow(true)).first())
    }

    @Test
    fun `cada usuario ve solo sus notificaciones y cerrar sesion conserva lo leido sin enviar`() = runTest {
        val e = notiEnv()
        e.api.server = mutableListOf(aviso(1), aviso(2))
        e.repository.refresh()
        e.repository.markRead(1)

        e.user = 2
        assertTrue(e.repository.observe().first().isEmpty())
        e.repository.markRead(2) // no es suya: no hace nada
        assertFalse(e.dao.get(2)!!.leida)

        e.repository.clearSynced()

        assertNotNull(e.dao.get(1)) // leída sin enviar: se conserva
        assertNull(e.dao.get(2))
        assertEquals(0, e.dao.meta.value.size)
    }

    @Test
    fun `colores por tipo de aviso`() {
        listOf("actividad_asignada", "actividad_proxima", "actividad_vencida").forEach { assertEquals(NoticeTone.Amber, noticeTone(it)) }
        listOf("contingencia_fitosanitaria", "alerta_sensor").forEach { assertEquals(NoticeTone.Red, noticeTone(it)) }
        listOf(
            "tratamiento_pendiente", "tratamiento_aprobado", "tratamiento_rechazado", "stock_bajo", "reserva_vencida",
            "factura_por_vencer", "factura_vencida", "cosecha_proxima", "riego_pendiente", null, "otro_tipo_nuevo",
        ).forEach { assertEquals(NoticeTone.Green, noticeTone(it)) }
    }

    @Test
    fun `la descarga guarda la hora para Ultima actualizacion y se conserva sin internet`() = runTest {
        val e = notiEnv()
        assertNull(e.repository.observeUpdatedAt().first()) // nunca descargada: el aviso no se muestra
        e.api.server = mutableListOf(aviso(1))
        e.api.conteo = 1

        e.repository.refresh()
        val saved = e.repository.observeUpdatedAt().first()
        assertNotNull(saved)

        e.api.failure = IOException("sin red")
        e.repository.refresh() // sin red no cambia la hora guardada
        assertEquals(saved, e.repository.observeUpdatedAt().first())
    }

    @Test
    fun `marcar un aviso como leido no borra la hora de la ultima descarga`() = runTest {
        val e = notiEnv()
        e.api.server = mutableListOf(aviso(1), aviso(2))
        e.api.conteo = 2
        e.repository.refresh()
        val saved = e.repository.observeUpdatedAt().first()
        e.repository.markRead(1)

        e.engine.run(1) // el envío confirmado baja el conteo del servidor

        assertEquals(saved, e.repository.observeUpdatedAt().first())
    }
}
