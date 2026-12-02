package com.agrosoft.app.data.territorio

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

// Caché de Territorio para verlo sin internet. Se reemplaza completo en cada carga (el backend no tiene `since`).

@Entity(tableName = "territorio_unidades")
data class UnidadEntity(
    @PrimaryKey val id: Long,
    val nombre: String,
    val descripcion: String,
    val responsableId: Long?,
    val estado: String,
)

@Entity(tableName = "territorio_lotes")
data class LoteEntity(
    @PrimaryKey val id: Long,
    val unidadId: Long?,
    val nombre: String,
    val areaHa: Double,
    val estado: String,
)

@Entity(tableName = "territorio_sublotes")
data class SubloteEntity(
    @PrimaryKey val id: Long,
    val loteId: Long,
    val nombre: String,
    val areaHa: Double,
    val estado: String,
)

@Entity(tableName = "territorio_cultivos")
data class CultivoEntity(
    @PrimaryKey val id: Long,
    val nombre: String,
    val tipo: String,
    val descripcion: String,
    val loteId: Long,
    val subloteId: Long?,
    val encargadoId: Long?,
    val fechaSiembra: String?,
    val fechaFinalizacion: String?,
    val costoTotal: Double?,
    val estado: String,
)

@Entity(tableName = "territorio_responsables")
data class ResponsableEntity(
    @PrimaryKey val id: Long,
    val nombre: String,
)

/** Una sola fila (id 0) con la fecha de la última carga completa. */
@Entity(tableName = "territorio_meta")
data class TerritorioMetaEntity(
    @PrimaryKey val id: Int = 0,
    val updatedAt: Long,
)

@Dao
interface TerritorioDao {
    @Query("SELECT * FROM territorio_unidades ORDER BY nombre")
    fun observeUnidades(): Flow<List<UnidadEntity>>

    @Query("SELECT * FROM territorio_lotes ORDER BY nombre")
    fun observeLotes(): Flow<List<LoteEntity>>

    @Query("SELECT * FROM territorio_sublotes ORDER BY nombre")
    fun observeSublotes(): Flow<List<SubloteEntity>>

    @Query("SELECT * FROM territorio_cultivos ORDER BY nombre")
    fun observeCultivos(): Flow<List<CultivoEntity>>

    @Query("SELECT * FROM territorio_responsables")
    fun observeResponsables(): Flow<List<ResponsableEntity>>

    @Query("SELECT updatedAt FROM territorio_meta WHERE id = 0")
    fun observeUpdatedAt(): Flow<List<Long>>

    @Query("DELETE FROM territorio_unidades")
    suspend fun deleteUnidades()

    @Query("DELETE FROM territorio_lotes")
    suspend fun deleteLotes()

    @Query("DELETE FROM territorio_sublotes")
    suspend fun deleteSublotes()

    @Query("DELETE FROM territorio_cultivos")
    suspend fun deleteCultivos()

    @Query("DELETE FROM territorio_responsables")
    suspend fun deleteResponsables()

    @Query("DELETE FROM territorio_meta")
    suspend fun deleteMeta()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnidades(items: List<UnidadEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLotes(items: List<LoteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSublotes(items: List<SubloteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCultivos(items: List<CultivoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResponsables(items: List<ResponsableEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeta(meta: TerritorioMetaEntity)

    /** Reemplaza todo el caché en una sola transacción: nunca queda a medias. [responsables] nulo conserva los guardados. */
    @Transaction
    suspend fun replaceAll(
        unidades: List<UnidadEntity>,
        lotes: List<LoteEntity>,
        sublotes: List<SubloteEntity>,
        cultivos: List<CultivoEntity>,
        responsables: List<ResponsableEntity>?,
        updatedAt: Long,
    ) {
        deleteUnidades()
        deleteLotes()
        deleteSublotes()
        deleteCultivos()
        insertUnidades(unidades)
        insertLotes(lotes)
        insertSublotes(sublotes)
        insertCultivos(cultivos)
        if (responsables != null) {
            deleteResponsables()
            insertResponsables(responsables)
        }
        insertMeta(TerritorioMetaEntity(updatedAt = updatedAt))
    }

    @Transaction
    suspend fun clear() {
        deleteUnidades()
        deleteLotes()
        deleteSublotes()
        deleteCultivos()
        deleteResponsables()
        deleteMeta()
    }
}
