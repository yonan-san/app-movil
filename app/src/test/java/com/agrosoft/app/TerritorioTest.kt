package com.agrosoft.app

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
    override suspend fun deleteCultivos() { cultivos.value = emptyList() }
    override suspend fun deleteResponsables() { responsables.value = emptyList() }
    override suspend fun deleteMeta() { meta.value = emptyList() }
    override suspend fun insertUnidades(items: List<UnidadEntity>) { unidades.value = items }
    override suspend fun insertLotes(items: List<LoteEntity>) { lotes.value = items }
    override suspend fun insertSublotes(items: List<SubloteEntity>) { sublotes.value = items }
    override suspend fun insertCultivos(items: List<CultivoEntity>) { cultivos.value = items }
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

    override suspend fun usuarios(): List<ResponsableDto> {
        usersFailure?.let { throw it }
        return listOf(ResponsableDto(20, "Carlos", "Prueba"))
    }
}

class TerritorioTest {

    private val dao = FakeTerritorioDao()
    private val api = FakeTerritorioApi()
    private val repository = TerritorioRepository(api, dao, ApiCaller({ true }), now = { 1_000L })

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
