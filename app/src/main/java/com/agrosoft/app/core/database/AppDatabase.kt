package com.agrosoft.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.agrosoft.app.core.sync.OutboxDao
import com.agrosoft.app.core.sync.OutboxEntity
import com.agrosoft.app.data.actividades.ActividadEntity
import com.agrosoft.app.data.actividades.ActividadesDao
import com.agrosoft.app.data.actividades.ActividadesMetaEntity
import com.agrosoft.app.data.actividades.EvidenciaEntity
import com.agrosoft.app.data.permisos.PermisoEntity
import com.agrosoft.app.data.permisos.PermisosDao
import com.agrosoft.app.data.territorio.CultivoEntity
import com.agrosoft.app.data.territorio.LoteEntity
import com.agrosoft.app.data.territorio.ResponsableEntity
import com.agrosoft.app.data.territorio.SubloteEntity
import com.agrosoft.app.data.territorio.TerritorioDao
import com.agrosoft.app.data.territorio.TerritorioMetaEntity
import com.agrosoft.app.data.territorio.UnidadEntity

/** Base de datos única de la app: permisos, cola de pendientes y, más adelante, el caché de cada módulo. */
@Database(
    entities = [
        PermisoEntity::class,
        OutboxEntity::class,
        UnidadEntity::class,
        LoteEntity::class,
        SubloteEntity::class,
        CultivoEntity::class,
        ResponsableEntity::class,
        TerritorioMetaEntity::class,
        ActividadEntity::class,
        EvidenciaEntity::class,
        ActividadesMetaEntity::class,
    ],
    version = 4,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun permisosDao(): PermisosDao
    abstract fun outboxDao(): OutboxDao
    abstract fun territorioDao(): TerritorioDao
    abstract fun actividadesDao(): ActividadesDao

    companion object {
        /** Agrega la cola de pendientes sin tocar los permisos guardados. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `outbox` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`userId` INTEGER NOT NULL, " +
                        "`module` TEXT NOT NULL, " +
                        "`operation` TEXT NOT NULL, " +
                        "`localId` INTEGER, " +
                        "`payload` TEXT NOT NULL, " +
                        "`status` TEXT NOT NULL, " +
                        "`attempts` INTEGER NOT NULL, " +
                        "`lastError` TEXT, " +
                        "`createdAt` INTEGER NOT NULL)"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_outbox_userId_status` ON `outbox` (`userId`, `status`)")
            }
        }

        /** Agrega el caché de Territorio (solo lectura); permisos y pendientes no se tocan. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `territorio_unidades` (" +
                        "`id` INTEGER NOT NULL, `nombre` TEXT NOT NULL, `descripcion` TEXT NOT NULL, " +
                        "`responsableId` INTEGER, `estado` TEXT NOT NULL, PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `territorio_lotes` (" +
                        "`id` INTEGER NOT NULL, `unidadId` INTEGER, `nombre` TEXT NOT NULL, " +
                        "`areaHa` REAL NOT NULL, `estado` TEXT NOT NULL, PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `territorio_sublotes` (" +
                        "`id` INTEGER NOT NULL, `loteId` INTEGER NOT NULL, `nombre` TEXT NOT NULL, " +
                        "`areaHa` REAL NOT NULL, `estado` TEXT NOT NULL, PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `territorio_cultivos` (" +
                        "`id` INTEGER NOT NULL, `nombre` TEXT NOT NULL, `tipo` TEXT NOT NULL, " +
                        "`descripcion` TEXT NOT NULL, `loteId` INTEGER NOT NULL, `subloteId` INTEGER, " +
                        "`encargadoId` INTEGER, `fechaSiembra` TEXT, `fechaFinalizacion` TEXT, " +
                        "`costoTotal` REAL, `estado` TEXT NOT NULL, PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `territorio_responsables` (" +
                        "`id` INTEGER NOT NULL, `nombre` TEXT NOT NULL, PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `territorio_meta` (" +
                        "`id` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
            }
        }

        /** Agrega actividades y evidencias; permisos, pendientes y Territorio no se tocan. */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `actividades` (" +
                        "`id` INTEGER NOT NULL, `cultivoId` INTEGER NOT NULL, `nombre` TEXT NOT NULL, " +
                        "`tipo` TEXT NOT NULL, `subtipo` TEXT NOT NULL, `descripcion` TEXT NOT NULL, " +
                        "`estado` TEXT NOT NULL, `fecha` TEXT NOT NULL, `cantidadPlantas` INTEGER, " +
                        "`horas` REAL NOT NULL, `costoManoObra` REAL NOT NULL, `responsables` TEXT NOT NULL, " +
                        "`syncState` TEXT NOT NULL, `syncError` TEXT, `base` TEXT, `ownerId` INTEGER, " +
                        "PRIMARY KEY(`id`))"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_actividades_cultivoId` ON `actividades` (`cultivoId`)")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `actividad_evidencias` (" +
                        "`id` INTEGER NOT NULL, `actividadId` INTEGER NOT NULL, `descripcion` TEXT NOT NULL, " +
                        "`fotos` TEXT NOT NULL, `fecha` TEXT, `syncState` TEXT NOT NULL, `syncError` TEXT, " +
                        "`ownerId` INTEGER, PRIMARY KEY(`id`))"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_actividad_evidencias_actividadId` ON `actividad_evidencias` (`actividadId`)")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `actividades_meta` (" +
                        "`id` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
            }
        }
    }
}
