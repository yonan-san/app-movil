package com.agrosoft.app.data.notificaciones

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
 * Notificación guardada en el teléfono. [pendingRead] marca las que el técnico leyó sin internet y aún no se
 * avisaron al servidor: se conservan leídas aunque el servidor todavía las tenga sin leer.
 */
@Entity(tableName = "notificaciones", indices = [Index("ownerId")])
data class NotificacionEntity(
    @PrimaryKey val id: Long,
    /** Usuario al que pertenece: nadie ve las notificaciones de otra cuenta. */
    val ownerId: Int,
    val titulo: String,
    val mensaje: String,
    val leida: Boolean,
    val tipo: String?,
    /** Fecha y hora ISO. */
    val fecha: String?,
    val pendingRead: Boolean = false,
)

/** Lo último que dijo `GET /notificaciones/conteo` para un usuario. */
@Entity(tableName = "notificaciones_meta")
data class NotificacionesMetaEntity(
    @PrimaryKey val ownerId: Int,
    val noLeidas: Int,
    /** Hora (ms) de la última descarga de la lista; nulo en lo guardado antes de existir este dato. */
    val updatedAt: Long? = null,
)

@Dao
interface NotificacionesDao {
    @Query("SELECT * FROM notificaciones WHERE ownerId = :userId ORDER BY fecha DESC, id DESC")
    fun observe(userId: Int): Flow<List<NotificacionEntity>>

    @Query("SELECT COUNT(*) FROM notificaciones WHERE ownerId = :userId AND leida = 0")
    fun observeUnread(userId: Int): Flow<Int>

    @Query("SELECT COUNT(*) FROM notificaciones WHERE ownerId = :userId AND pendingRead = 1")
    fun observePendingRead(userId: Int): Flow<Int>

    @Query("SELECT noLeidas FROM notificaciones_meta WHERE ownerId = :userId")
    fun observeServerUnread(userId: Int): Flow<List<Int>>

    @Query("SELECT updatedAt FROM notificaciones_meta WHERE ownerId = :userId")
    fun observeUpdatedAt(userId: Int): Flow<List<Long?>>

    @Query("UPDATE notificaciones_meta SET noLeidas = :count WHERE ownerId = :userId")
    suspend fun setUnread(userId: Int, count: Int)

    @Query("SELECT * FROM notificaciones WHERE id = :id")
    suspend fun get(id: Long): NotificacionEntity?

    @Query("SELECT COUNT(*) FROM notificaciones WHERE ownerId = :userId")
    suspend fun count(userId: Int): Int

    @Query("SELECT id FROM notificaciones WHERE ownerId = :userId AND pendingRead = 1")
    suspend fun pendingReadIds(userId: Int): List<Long>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnoring(items: List<NotificacionEntity>)

    @Query("DELETE FROM notificaciones WHERE ownerId = :userId AND pendingRead = 0")
    suspend fun deleteSynced(userId: Int)

    @Query("DELETE FROM notificaciones WHERE pendingRead = 0")
    suspend fun deleteAllSynced()

    @Query("DELETE FROM notificaciones WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("UPDATE notificaciones SET leida = 1, pendingRead = 1 WHERE id = :id")
    suspend fun markRead(id: Long)

    @Query("UPDATE notificaciones SET pendingRead = 0 WHERE id = :id")
    suspend fun confirmRead(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putMeta(meta: NotificacionesMetaEntity)

    @Query("SELECT noLeidas FROM notificaciones_meta WHERE ownerId = :userId")
    suspend fun serverUnread(userId: Int): Int?

    @Query("DELETE FROM notificaciones_meta")
    suspend fun deleteMeta()

    /**
     * Reemplaza lo que el servidor ya confirmó. Lo leído sin internet se conserva leído, aunque el servidor
     * todavía lo tenga sin leer.
     */
    @Transaction
    suspend fun replaceSynced(userId: Int, items: List<NotificacionEntity>, unread: Int?, updatedAt: Long = System.currentTimeMillis()) {
        val pending = pendingReadIds(userId).toSet()
        deleteSynced(userId)
        insertIgnoring(items.map { if (it.id in pending) it.copy(leida = true, pendingRead = true) else it })
        // Siempre se guarda la hora de la descarga; si el conteo falló se conserva el último o se cuentan las guardadas.
        putMeta(NotificacionesMetaEntity(userId, unread ?: serverUnread(userId) ?: items.count { !it.leida }, updatedAt))
    }

    /** Un envío confirmado: la notificación deja de estar pendiente y el conteo del servidor baja una. */
    @Transaction
    suspend fun confirmReadAndCount(id: Long, userId: Int) {
        confirmRead(id)
        serverUnread(userId)?.let { setUnread(userId, (it - 1).coerceAtLeast(0)) }
    }

    /** Al cerrar sesión: lo ya sincronizado se borra, lo leído sin enviar se conserva. */
    @Transaction
    suspend fun clearSynced() {
        deleteAllSynced()
        deleteMeta()
    }
}
