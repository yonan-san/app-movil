package com.agrosoft.app.data.permisos

/** Permisos del usuario guardados en el dispositivo. */
interface PermisosStore {
    suspend fun replace(keys: List<String>)
    suspend fun keys(): List<String>
    suspend fun clear()
}

class RoomPermisosStore(private val dao: PermisosDao) : PermisosStore {
    override suspend fun replace(keys: List<String>) = dao.replaceAll(keys)
    override suspend fun keys(): List<String> = dao.keys()
    override suspend fun clear() = dao.deleteAll()
}
