package com.agrosoft.app.data.ventas

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/**
 * Venta de un cultivo guardada en el teléfono: una fila por venta y cultivo (una venta puede incluir
 * cosechas de varios). Una registrada sin internet tiene un id negativo hasta que el servidor le da el real.
 */
@Entity(tableName = "ventas", primaryKeys = ["id", "cultivoId"], indices = [Index("cultivoId")])
data class VentaEntity(
    val id: Long,
    val cultivoId: Long,
    val clienteId: Long?,
    val cliente: String,
    /** Fecha y hora ISO. */
    val fecha: String,
    val producto: String,
    val cantidadKg: Double,
    val total: Double,
    /** Valor del backend; una venta pendiente de enviar nace `pendiente_pago`. */
    val estado: String,
    /** Cosecha y precio con los que se envía una venta registrada sin internet. */
    val loteProduccionId: Long?,
    val precioKg: Double?,
    val syncState: String,
    val syncError: String?,
    /** Usuario que la registró sin enviar: nadie ve los pendientes de otra cuenta. */
    val ownerId: Int?,
)

/** Cliente para el selector "Cliente". Se reemplaza completo en cada descarga. */
@Entity(tableName = "ventas_clientes")
data class ClienteEntity(
    @androidx.room.PrimaryKey val id: Long,
    val nombre: String,
)

/** Cosecha (lote de producción) para el selector "Producto". Se reemplaza completa en cada descarga. */
@Entity(tableName = "ventas_cosechas", indices = [Index("cultivoId")])
data class CosechaEntity(
    @androidx.room.PrimaryKey val id: Long,
    val cultivoId: Long,
    val calidad: String,
    val fechaCosecha: String?,
    val stockKg: Double,
    val precioSugeridoKg: Double?,
)

@Dao
interface VentasDao {
    @Query(
        "SELECT * FROM ventas WHERE cultivoId = :cultivoId AND (syncState = 'SYNCED' OR ownerId = :userId) " +
            "ORDER BY fecha DESC, id DESC"
    )
    fun observeByCultivo(cultivoId: Long, userId: Int): Flow<List<VentaEntity>>

    /** Todas las ventas del usuario (de todos los cultivos), para el resumen de Inicio. */
    @Query("SELECT * FROM ventas WHERE syncState = 'SYNCED' OR ownerId = :userId")
    fun observeAll(userId: Int): Flow<List<VentaEntity>>

    @Query("SELECT * FROM ventas WHERE id = :id")
    suspend fun get(id: Long): List<VentaEntity>

    @Query("SELECT * FROM ventas WHERE syncState = 'SYNCED'")
    suspend fun synced(): List<VentaEntity>

    @Query("SELECT * FROM ventas_clientes ORDER BY nombre")
    fun observeClientes(): Flow<List<ClienteEntity>>

    @Query("SELECT * FROM ventas_cosechas WHERE cultivoId = :cultivoId AND stockKg > 0 ORDER BY fechaCosecha DESC, id DESC")
    fun observeCosechas(cultivoId: Long): Flow<List<CosechaEntity>>

    @Query("SELECT COUNT(*) FROM ventas_clientes")
    suspend fun clienteCount(): Int

    @Query("SELECT COUNT(*) FROM ventas_cosechas")
    suspend fun cosechaCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(items: List<VentaEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnoring(items: List<VentaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClientes(items: List<ClienteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCosechas(items: List<CosechaEntity>)

    @Query("DELETE FROM ventas WHERE syncState = 'SYNCED'")
    suspend fun deleteSynced()

    @Query("DELETE FROM ventas WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM ventas_clientes")
    suspend fun deleteClientes()

    @Query("DELETE FROM ventas_cosechas")
    suspend fun deleteCosechas()

    /** Reemplaza lo que el servidor ya confirmó; lo registrado en el teléfono y aún sin enviar se conserva. */
    @Transaction
    suspend fun replaceSynced(items: List<VentaEntity>) {
        deleteSynced()
        insertIgnoring(items)
    }

    @Transaction
    suspend fun replaceClientes(items: List<ClienteEntity>) {
        deleteClientes()
        insertClientes(items)
    }

    @Transaction
    suspend fun replaceCosechas(items: List<CosechaEntity>) {
        deleteCosechas()
        insertCosechas(items)
    }

    /** Cambia la venta local por la que confirmó el servidor (con su id real). */
    @Transaction
    suspend fun replaceLocal(localId: Long, confirmed: List<VentaEntity>) {
        delete(localId)
        upsert(confirmed)
    }

    /** Borra el caché que ya está en el servidor; lo pendiente de enviar se conserva. */
    @Transaction
    suspend fun clearSynced() {
        deleteSynced()
        deleteClientes()
        deleteCosechas()
    }
}
