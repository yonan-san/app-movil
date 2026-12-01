package com.agrosoft.app.core.session

/**
 * Almacén de la sesión. Solo guarda el token y los datos del usuario: los datos pendientes
 * de sincronizar viven en otro lugar y nunca se borran desde aquí.
 */
interface SessionStore {
    suspend fun read(): StoredSession?
    suspend fun save(session: StoredSession)
    suspend fun clear()
}
