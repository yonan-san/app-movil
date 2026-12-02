package com.agrosoft.app.core.sync

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Valores de [OutboxEntity.status]; se guardan como texto. */
enum class OutboxStatus {
    /** Espera su turno para enviarse. */
    PENDING,

    /** El servidor lo rechazó (4xx): se muestra al usuario y no se reintenta solo. */
    ERROR,
}

/**
 * Operación guardada en el teléfono que falta enviar al servidor.
 * Se guarda por usuario: nadie ve ni envía los pendientes de otra cuenta.
 */
@Entity(tableName = "outbox", indices = [Index(value = ["userId", "status"])])
data class OutboxEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Int,
    /** Módulo dueño del registro, por ejemplo `actividades`. Decide qué [SyncHandler] lo envía. */
    val module: String,
    /** Qué hacer con el registro, por ejemplo `CREATE`, `UPDATE`, `COMPLETE`. */
    val operation: String,
    /** Id temporal (negativo) del registro local hasta que el servidor le asigne el real. */
    val localId: Long? = null,
    /** Cuerpo de la petición en JSON. */
    val payload: String,
    val status: String = OutboxStatus.PENDING.name,
    val attempts: Int = 0,
    val lastError: String? = null,
    val createdAt: Long,
)
