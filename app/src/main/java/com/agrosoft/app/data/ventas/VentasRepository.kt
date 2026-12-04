package com.agrosoft.app.data.ventas

import com.agrosoft.app.core.network.AgrosoftJson
import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.sync.OutboxRepository
import com.agrosoft.app.data.actividades.SyncState
import com.agrosoft.app.data.territorio.asDouble
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * Ventas del cultivo con trabajo sin internet. Room es la fuente de verdad: lo que registra el técnico se
 * guarda primero en el teléfono, marcado como pendiente, y se envía por la cola cuando hay red. Los clientes
 * y las cosechas también se guardan para que los selectores del formulario funcionen sin conexión.
 */
class VentasRepository(
    private val api: VentasApi,
    private val dao: VentasDao,
    private val outbox: OutboxRepository,
    private val caller: ApiCaller,
    /** Usuario con la sesión abierta; nulo si no hay. */
    private val userId: () -> Int?,
    private val clock: () -> Long = System::currentTimeMillis,
) {

    fun observeByCultivo(cultivoId: Long): Flow<List<VentaResumen>> {
        val uid = userId() ?: return flowOf(emptyList())
        return dao.observeByCultivo(cultivoId, uid).map { rows -> rows.map { it.toResumen() } }
    }

    /** Todas las ventas del usuario, una fila por venta y cultivo. */
    fun observeAll(): Flow<List<VentaResumen>> {
        val uid = userId() ?: return flowOf(emptyList())
        return dao.observeAll(uid).map { rows -> rows.map { it.toResumen() } }
    }

    fun observeClientes(): Flow<List<ClienteOpcion>> =
        dao.observeClientes().map { rows -> rows.map { ClienteOpcion(it.id, it.nombre) } }

    fun observeCosechas(cultivoId: Long): Flow<List<CosechaOpcion>> =
        dao.observeCosechas(cultivoId).map { rows ->
            rows.map { CosechaOpcion(it.id, it.calidad, it.fechaCosecha, it.precioSugeridoKg) }
        }

    /** True si ya se descargó alguna vez la lista de clientes o de cosechas. */
    suspend fun hasCatalogs(): Boolean = dao.clienteCount() > 0 || dao.cosechaCount() > 0

    /**
     * Descarga ventas, clientes y cosechas. Si falla la lista de ventas se conserva lo guardado; los clientes
     * y las cosechas son un extra: si no llegan se conservan los anteriores.
     */
    suspend fun refresh(): ApiResult<Unit> {
        val ventas = when (val r = caller.call { api.ventas() }) {
            is ApiResult.Success -> r.value
            is ApiResult.Failure -> return r
        }
        dao.replaceSynced(ventas.flatMap(::rowsOf))
        (caller.call { api.clientes() } as? ApiResult.Success)?.value?.let { list ->
            dao.replaceClientes(list.map { ClienteEntity(it.id, it.nombre) })
        }
        (caller.call { api.cosechas() } as? ApiResult.Success)?.value?.let { list ->
            dao.replaceCosechas(
                list.map {
                    CosechaEntity(
                        id = it.id,
                        cultivoId = it.cultivoId,
                        calidad = it.calidad.orEmpty(),
                        fechaCosecha = it.fechaCosecha,
                        stockKg = it.stockDisponibleKg.asDouble() ?: 0.0,
                        precioSugeridoKg = it.precioSugeridoKg.asDouble(),
                    )
                },
            )
        }
        return ApiResult.Success(Unit)
    }

    /** Guarda la venta en el teléfono como pendiente y la deja en la cola. Devuelve su id local (negativo) o nulo sin sesión. */
    suspend fun create(input: VentaInput): Long? {
        val uid = userId() ?: return null
        var id = -clock()
        while (dao.get(id).isNotEmpty()) id--
        val entity = VentaEntity(
            id = id,
            cultivoId = input.cultivoId,
            clienteId = input.clienteId,
            cliente = input.cliente,
            fecha = Instant.ofEpochMilli(clock()).toString(),
            producto = input.producto,
            cantidadKg = input.cantidadKg,
            total = input.cantidadKg * input.precioKg,
            estado = ESTADO_VENTA_NUEVA,
            loteProduccionId = input.cosechaId,
            precioKg = input.precioKg,
            syncState = SyncState.PENDING.name,
            syncError = null,
            ownerId = uid,
        )
        dao.upsert(listOf(entity))
        outbox.enqueue(MODULE, OP_CREATE, AgrosoftJson.encodeToString(bodyOf(entity)), id)
        return id
    }

    /** El usuario pide reenviar una venta que el servidor rechazó. */
    suspend fun retry(id: Long) {
        val rows = dao.get(id)
        if (rows.isEmpty()) return
        dao.upsert(rows.map { it.copy(syncState = SyncState.PENDING.name, syncError = null) })
        outbox.retryFailed()
    }

    /** Descarta una venta que nunca llegó al servidor. */
    suspend fun discard(id: Long) {
        if (id > 0) return
        outbox.discard(MODULE, id)
        dao.delete(id)
    }

    /** Al cerrar sesión se borra lo ya sincronizado; lo pendiente de enviar nunca se toca. */
    suspend fun clearSynced() = dao.clearSynced()

    companion object {
        const val MODULE = "ventas"
        const val OP_CREATE = "CREATE_VENTA"

        fun bodyOf(v: VentaEntity) = CrearVentaBody(
            fecha = v.fecha,
            clienteId = requireNotNull(v.clienteId),
            detalles = listOf(
                LineaVentaBody(
                    loteProduccionId = requireNotNull(v.loteProduccionId),
                    cantidadKg = v.cantidadKg,
                    precioUnitarioKg = requireNotNull(v.precioKg),
                ),
            ),
        )

        /** Cultivo ficticio de las ventas cuyas líneas no traen cultivo: no pertenece a ningún cultivo real. */
        const val SIN_CULTIVO = 0L

        /**
         * Una fila por cultivo de la venta. Las líneas sin cultivo (o una venta sin líneas) van en una fila de
         * [SIN_CULTIVO]: no salen en ningún cultivo, pero cuentan en Inicio.
         */
        fun rowsOf(dto: VentaDto): List<VentaEntity> {
            val porCultivo = dto.detalles.groupBy { it.cultivoId ?: SIN_CULTIVO }.ifEmpty { mapOf(SIN_CULTIVO to emptyList()) }
            return porCultivo.map { (cultivoId, lines) ->
                VentaEntity(
                    id = dto.id,
                    cultivoId = cultivoId,
                    clienteId = dto.clienteId,
                    cliente = dto.cliente.orEmpty(),
                    fecha = dto.fecha.orEmpty(),
                    producto = lines.mapNotNull { it.producto }.distinct().joinToString(", "),
                    cantidadKg = lines.sumOf { it.cantidadKg.asDouble() ?: 0.0 },
                    total = if (lines.isEmpty()) dto.total.asDouble() ?: 0.0 else lines.sumOf { it.precioTotal.asDouble() ?: 0.0 },
                    estado = dto.estado.orEmpty(),
                    loteProduccionId = null,
                    precioKg = null,
                    syncState = SyncState.SYNCED.name,
                    syncError = null,
                    ownerId = null,
                )
            }
        }
    }
}
