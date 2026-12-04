package com.agrosoft.app.core.sync

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OutboxDao {
    @Insert
    suspend fun insert(entry: OutboxEntity): Long

    /** Pendientes de enviar y con error: todo lo que el usuario aún no ve sincronizado. */
    @Query("SELECT COUNT(*) FROM outbox WHERE userId = :userId")
    fun observeCount(userId: Int): Flow<Int>

    @Query("SELECT * FROM outbox WHERE userId = :userId ORDER BY id")
    fun observeAll(userId: Int): Flow<List<OutboxEntity>>

    /** Siguiente operación por enviar, en el orden en que se hicieron. */
    @Query("SELECT * FROM outbox WHERE userId = :userId AND status = 'PENDING' AND id > :afterId ORDER BY id LIMIT 1")
    suspend fun nextPending(userId: Int, afterId: Long): OutboxEntity?

    @Query("DELETE FROM outbox WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("UPDATE outbox SET attempts = attempts + 1, lastError = :error WHERE id = :id")
    suspend fun recordAttempt(id: Long, error: String?)

    @Query("UPDATE outbox SET status = 'ERROR', attempts = attempts + 1, lastError = :error WHERE id = :id")
    suspend fun markError(id: Long, error: String)

    /** Devuelve a la cola las operaciones con error para que el usuario las reintente. */
    @Query("UPDATE outbox SET status = 'PENDING', lastError = NULL WHERE userId = :userId AND status = 'ERROR'")
    suspend fun retryErrors(userId: Int)

    @Query("SELECT COUNT(*) FROM outbox WHERE userId = :userId AND status = 'PENDING'")
    suspend fun pendingCount(userId: Int): Int

    /** Operación sin enviar (pendiente o con error) sobre el mismo registro, para fusionar una edición con ella. */
    @Query(
        "SELECT * FROM outbox WHERE userId = :userId AND module = :module AND operation = :operation " +
            "AND localId = :localId ORDER BY id LIMIT 1"
    )
    suspend fun findOpen(userId: Int, module: String, operation: String, localId: Long): OutboxEntity?

    /** Cambia el cuerpo y la deja lista para enviarse de nuevo. */
    @Query("UPDATE outbox SET payload = :payload, status = 'PENDING', lastError = NULL WHERE id = :id")
    suspend fun updatePayload(id: Long, payload: String)

    /** Quita todas las operaciones de un registro (por ejemplo, al descartar una actividad que nunca se creó). */
    @Query("DELETE FROM outbox WHERE userId = :userId AND module = :module AND localId = :localId")
    suspend fun deleteForLocal(userId: Int, module: String, localId: Long)

    /** Cuando el servidor da el id real, las operaciones que esperaban pasan a apuntar a él. */
    @Query("UPDATE outbox SET localId = :newId WHERE userId = :userId AND module = :module AND localId = :oldId")
    suspend fun remapLocalId(userId: Int, module: String, oldId: Long, newId: Long)

    /** Cambia un texto dentro del cuerpo de las operaciones sin enviar de un módulo (por ejemplo, el id de un cultivo). */
    @Query("UPDATE outbox SET payload = REPLACE(payload, :old, :new) WHERE userId = :userId AND module = :module")
    suspend fun rewritePayload(userId: Int, module: String, old: String, new: String)

    /**
     * Otras operaciones (distintas de [exceptId] y de tipo [ignoredOperation]) que siguen en la cola sobre
     * el mismo registro. Sirve para saber si un registro ya quedó totalmente enviado.
     */
    @Query(
        "SELECT COUNT(*) FROM outbox WHERE userId = :userId AND module = :module AND localId = :localId " +
            "AND id <> :exceptId AND operation <> :ignoredOperation"
    )
    suspend fun countOthers(userId: Int, module: String, localId: Long, exceptId: Long, ignoredOperation: String): Int
}
