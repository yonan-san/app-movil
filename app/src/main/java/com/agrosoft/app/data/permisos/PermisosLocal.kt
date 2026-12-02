package com.agrosoft.app.data.permisos

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/** Clave de permiso del usuario, por ejemplo `actividades.ver`. */
@Entity(tableName = "permisos")
data class PermisoEntity(@PrimaryKey val clave: String)

@Dao
interface PermisosDao {
    @Query("SELECT clave FROM permisos ORDER BY clave")
    suspend fun keys(): List<String>

    @Query("SELECT clave FROM permisos ORDER BY clave")
    fun observeKeys(): Flow<List<String>>

    @Query("DELETE FROM permisos")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PermisoEntity>)

    @Transaction
    suspend fun replaceAll(keys: List<String>) {
        deleteAll()
        insertAll(keys.map(::PermisoEntity))
    }
}
