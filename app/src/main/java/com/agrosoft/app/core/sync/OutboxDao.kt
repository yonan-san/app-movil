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
}
