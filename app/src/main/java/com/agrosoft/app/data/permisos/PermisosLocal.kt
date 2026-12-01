package com.agrosoft.app.data.permisos

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction

/** Clave de permiso del usuario, por ejemplo `actividades.ver`. */
@Entity(tableName = "permisos")
data class PermisoEntity(@PrimaryKey val clave: String)

@Dao
interface PermisosDao {
    @Query("SELECT clave FROM permisos ORDER BY clave")
    suspend fun keys(): List<String>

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

@Database(entities = [PermisoEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun permisosDao(): PermisosDao
}
