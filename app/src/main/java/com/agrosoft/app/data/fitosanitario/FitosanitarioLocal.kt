package com.agrosoft.app.data.fitosanitario

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/**
 * Contingencia guardada en el teléfono. Una registrada sin internet tiene un id negativo hasta que el
 * servidor le da el real. Las fotos son archivos del teléfono; aquí solo van sus nombres.
 */
@Entity(tableName = "contingencias", indices = [Index("cultivoId")])
data class ContingenciaEntity(
    @PrimaryKey val id: Long,
    val cultivoId: Long,
    val cultivo: String,
    val unidad: String,
    /** "Lote X · Sublote Y". */
    val lote: String,
    /** EPA relacionada: el texto que escribió el técnico. */
    val epa: String,
    val tipo: String,
    val fecha: String,
    val gravedad: String,
    val estado: String,
    val descripcion: String,
    /** JSON con la lista de nombres de archivo de las fotos. */
    val fotos: String,
    /** Cuántas fotos tiene en el servidor (la lista no las trae; el detalle sí). */
    val totalFotos: Int,
    val syncState: String,
    val syncError: String?,
    /** Usuario que la registró sin enviar: nadie ve los pendientes de otra cuenta. */
    val ownerId: Int?,
)

/** Una sola fila (id 0) con la fecha de la última descarga de contingencias. */
@Entity(tableName = "contingencias_meta")
data class ContingenciasMetaEntity(
    @PrimaryKey val id: Int = 0,
    val updatedAt: Long,
)

@Dao
interface ContingenciasDao {
    @Query(
        "SELECT * FROM contingencias WHERE cultivoId = :cultivoId AND (syncState = 'SYNCED' OR ownerId = :userId) " +
            "ORDER BY fecha DESC, id DESC"
    )
    fun observeByCultivo(cultivoId: Long, userId: Int): Flow<List<ContingenciaEntity>>

    /** Todas las contingencias del usuario (de todos los cultivos), para el resumen de Inicio. */
    @Query("SELECT * FROM contingencias WHERE syncState = 'SYNCED' OR ownerId = :userId")
    fun observeAll(userId: Int): Flow<List<ContingenciaEntity>>

    @Query("SELECT * FROM contingencias WHERE id = :id")
    fun observe(id: Long): Flow<ContingenciaEntity?>

    @Query("SELECT * FROM contingencias WHERE id = :id")
    suspend fun get(id: Long): ContingenciaEntity?

    @Query("SELECT * FROM contingencias WHERE syncState = 'SYNCED'")
    suspend fun synced(): List<ContingenciaEntity>

    @Query("SELECT updatedAt FROM contingencias_meta WHERE id = 0")
    fun observeUpdatedAt(): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ContingenciaEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnoring(items: List<ContingenciaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeta(meta: ContingenciasMetaEntity)

    @Query("DELETE FROM contingencias WHERE syncState = 'SYNCED'")
    suspend fun deleteSynced()

    @Query("DELETE FROM contingencias WHERE id = :id")
    suspend fun delete(id: Long)

    /** Un cultivo registrado sin internet recibió su id real: lo que se hizo sobre él pasa a apuntar a él. */
    @Query("UPDATE contingencias SET cultivoId = :newId WHERE cultivoId = :oldId")
    suspend fun remapCultivo(oldId: Long, newId: Long)

    @Query("DELETE FROM contingencias_meta")
    suspend fun deleteMeta()

    /** Reemplaza lo que el servidor ya confirmó; lo registrado en el teléfono y aún sin enviar se conserva. */
    @Transaction
    suspend fun replaceSynced(items: List<ContingenciaEntity>, updatedAt: Long) {
        deleteSynced()
        insertIgnoring(items)
        insertMeta(ContingenciasMetaEntity(updatedAt = updatedAt))
    }

    /** Cambia la contingencia local por la que confirmó el servidor (con su id real). */
    @Transaction
    suspend fun replaceLocal(localId: Long, confirmed: ContingenciaEntity) {
        delete(localId)
        upsert(confirmed)
    }

    /** Borra el caché que ya está en el servidor; lo pendiente de enviar se conserva. */
    @Transaction
    suspend fun clearSynced() {
        deleteSynced()
        deleteMeta()
    }
}
