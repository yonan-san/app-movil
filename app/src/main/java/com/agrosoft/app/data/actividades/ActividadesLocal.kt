package com.agrosoft.app.data.actividades

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.serialization.Serializable
import kotlinx.coroutines.flow.Flow

/** Estado de envío de un registro hecho en el teléfono. Se guarda como texto. */
enum class SyncState {
    /** El servidor ya lo tiene. */
    SYNCED,

    /** Hecho en el teléfono; falta enviarlo. */
    PENDING,

    /** El servidor lo rechazó; se muestra el motivo para corregirlo. */
    REJECTED,
}

/**
 * Actividad guardada en el teléfono. Una actividad creada sin internet tiene un id negativo hasta
 * que el servidor le da el real. [base] es la última versión que el servidor confirmó (JSON): si el
 * servidor rechaza un cambio, la actividad vuelve a ella.
 */
@Serializable
@Entity(tableName = "actividades", indices = [Index("cultivoId")])
data class ActividadEntity(
    @PrimaryKey val id: Long,
    val cultivoId: Long,
    val nombre: String,
    val tipo: String,
    val subtipo: String,
    val descripcion: String,
    val estado: String,
    val fecha: String,
    val cantidadPlantas: Int?,
    val horas: Double,
    val costoManoObra: Double,
    /** JSON con la lista de [ResponsableActividad]. */
    val responsables: String,
    val syncState: String,
    val syncError: String?,
    val base: String?,
    /** Usuario que hizo el cambio pendiente: nadie ve los pendientes de otra cuenta. */
    val ownerId: Int?,
)

/** Evidencia (descripción y fotos). Las fotos son archivos del teléfono; aquí solo van sus nombres. */
@Entity(tableName = "actividad_evidencias", indices = [Index("actividadId")])
data class EvidenciaEntity(
    @PrimaryKey val id: Long,
    val actividadId: Long,
    val descripcion: String,
    /** JSON con la lista de nombres de archivo. */
    val fotos: String,
    val fecha: String?,
    val syncState: String,
    val syncError: String?,
    val ownerId: Int?,
)

/** Una sola fila (id 0) con la fecha de la última descarga de actividades. */
@Entity(tableName = "actividades_meta")
data class ActividadesMetaEntity(
    @PrimaryKey val id: Int = 0,
    val updatedAt: Long,
)

@Dao
interface ActividadesDao {
    @Query(
        "SELECT * FROM actividades WHERE cultivoId = :cultivoId AND (syncState = 'SYNCED' OR ownerId = :userId) " +
            "ORDER BY fecha DESC, id DESC"
    )
    fun observeByCultivo(cultivoId: Long, userId: Int): Flow<List<ActividadEntity>>

    /** Todas las actividades del usuario (de todos los cultivos), para el resumen de Inicio. */
    @Query("SELECT * FROM actividades WHERE syncState = 'SYNCED' OR ownerId = :userId")
    fun observeAll(userId: Int): Flow<List<ActividadEntity>>

    @Query("SELECT * FROM actividades WHERE id = :id")
    fun observe(id: Long): Flow<ActividadEntity?>

    @Query("SELECT * FROM actividades WHERE id = :id")
    suspend fun get(id: Long): ActividadEntity?

    @Query("SELECT id FROM actividades WHERE syncState = 'SYNCED'")
    suspend fun syncedIds(): List<Long>

    @Query("SELECT COUNT(*) FROM actividades WHERE syncState = 'REJECTED' AND ownerId = :userId")
    fun observeRejectedCount(userId: Int): Flow<Int>

    @Query("SELECT updatedAt FROM actividades_meta WHERE id = 0")
    fun observeUpdatedAt(): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ActividadEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnoring(items: List<ActividadEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeta(meta: ActividadesMetaEntity)

    @Query("DELETE FROM actividades WHERE syncState = 'SYNCED'")
    suspend fun deleteSynced()

    @Query("DELETE FROM actividades WHERE id = :id")
    suspend fun delete(id: Long)

    /** Un cultivo registrado sin internet recibió su id real: lo que se hizo sobre él pasa a apuntar a él. */
    @Query("UPDATE actividades SET cultivoId = :newId WHERE cultivoId = :oldId")
    suspend fun remapCultivo(oldId: Long, newId: Long)

    @Query("DELETE FROM actividades_meta")
    suspend fun deleteMeta()

    /**
     * Reemplaza lo que el servidor ya confirmó con la lista nueva. Lo que el usuario cambió y aún no
     * se envió (o fue rechazado) se conserva tal cual: el servidor no lo pisa.
     */
    @Transaction
    suspend fun replaceSynced(items: List<ActividadEntity>, updatedAt: Long) {
        deleteSynced()
        insertIgnoring(items)
        insertMeta(ActividadesMetaEntity(updatedAt = updatedAt))
    }

    /** Cambia el id local por el real que asignó el servidor. */
    @Query("UPDATE actividades SET id = :newId WHERE id = :oldId")
    suspend fun changeId(oldId: Long, newId: Long)

    @Query("UPDATE actividad_evidencias SET actividadId = :newId WHERE actividadId = :oldId")
    suspend fun changeEvidenceOwner(oldId: Long, newId: Long)

    @Transaction
    suspend fun remapId(oldId: Long, newId: Long) {
        changeId(oldId, newId)
        changeEvidenceOwner(oldId, newId)
    }

    // --- Evidencias ---

    @Query("SELECT * FROM actividad_evidencias WHERE actividadId = :actividadId AND (syncState = 'SYNCED' OR ownerId = :userId) ORDER BY id DESC")
    fun observeEvidences(actividadId: Long, userId: Int): Flow<List<EvidenciaEntity>>

    @Query("SELECT * FROM actividad_evidencias WHERE id = :id")
    suspend fun getEvidence(id: Long): EvidenciaEntity?

    @Query("SELECT * FROM actividad_evidencias WHERE actividadId = :actividadId")
    suspend fun evidencesOf(actividadId: Long): List<EvidenciaEntity>

    @Query("SELECT * FROM actividad_evidencias WHERE syncState = 'SYNCED'")
    suspend fun syncedEvidences(): List<EvidenciaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEvidence(item: EvidenciaEntity)

    @Query("DELETE FROM actividad_evidencias WHERE id = :id")
    suspend fun deleteEvidence(id: Long)

    @Query("DELETE FROM actividad_evidencias WHERE actividadId = :actividadId")
    suspend fun deleteEvidencesOf(actividadId: Long)

    @Query("DELETE FROM actividad_evidencias WHERE syncState = 'SYNCED'")
    suspend fun deleteSyncedEvidences()

    /** Borra el caché que ya está en el servidor; lo pendiente de enviar se conserva. */
    @Transaction
    suspend fun clearSynced() {
        deleteSynced()
        deleteSyncedEvidences()
        deleteMeta()
    }
}
