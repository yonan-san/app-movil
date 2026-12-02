package com.agrosoft.app.data.permisos

import kotlinx.coroutines.flow.Flow

/** Permisos del usuario guardados en el dispositivo. */
interface PermisosStore {
    suspend fun replace(keys: List<String>)
    suspend fun keys(): List<String>

    /** Últimos permisos leídos, ya en memoria (vacío hasta la primera lectura): permite dibujar sin esperar a Room. */
    val current: List<String> get() = emptyList()

    /** Emite las claves cada vez que cambian (por ejemplo tras revalidar la sesión). */
    fun observe(): Flow<List<String>>
    suspend fun clear()
}

class RoomPermisosStore(private val dao: PermisosDao) : PermisosStore {
    @Volatile
    override var current: List<String> = emptyList()
        private set

    override suspend fun replace(keys: List<String>) {
        dao.replaceAll(keys)
        current = keys
    }

    override suspend fun keys(): List<String> = dao.keys().also { current = it }
    override fun observe(): Flow<List<String>> = dao.observeKeys()
    override suspend fun clear() {
        dao.deleteAll()
        current = emptyList()
    }
}
