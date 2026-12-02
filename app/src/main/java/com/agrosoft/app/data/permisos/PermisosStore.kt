package com.agrosoft.app.data.permisos

import kotlinx.coroutines.flow.Flow

/** Permisos del usuario guardados en el dispositivo. */
interface PermisosStore {
    suspend fun replace(keys: List<String>)
    suspend fun keys(): List<String>

    /** Emite las claves cada vez que cambian (por ejemplo tras revalidar la sesión). */
    fun observe(): Flow<List<String>>
    suspend fun clear()
}

class RoomPermisosStore(private val dao: PermisosDao) : PermisosStore {
    override suspend fun replace(keys: List<String>) = dao.replaceAll(keys)
    override suspend fun keys(): List<String> = dao.keys()
    override fun observe(): Flow<List<String>> = dao.observeKeys()
    override suspend fun clear() = dao.deleteAll()
}
