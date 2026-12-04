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
import com.agrosoft.app.data.fitosanitario.ContingenciaEntity
import com.agrosoft.app.data.fitosanitario.ContingenciasDao
import com.agrosoft.app.data.fitosanitario.ContingenciasMetaEntity
import com.agrosoft.app.data.permisos.PermisoEntity
import com.agrosoft.app.data.permisos.PermisosDao
import com.agrosoft.app.data.territorio.CultivoEntity
import com.agrosoft.app.data.ventas.ClienteEntity
import com.agrosoft.app.data.ventas.CosechaEntity
import com.agrosoft.app.data.ventas.VentaEntity
import com.agrosoft.app.data.notificaciones.NotificacionEntity
import com.agrosoft.app.data.notificaciones.NotificacionesDao
import com.agrosoft.app.data.notificaciones.NotificacionesMetaEntity
import com.agrosoft.app.data.ventas.VentasDao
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
        ContingenciaEntity::class,
        ContingenciasMetaEntity::class,
        VentaEntity::class,
        ClienteEntity::class,
        CosechaEntity::class,
        NotificacionEntity::class,
        NotificacionesMetaEntity::class,
    ],
    version = 9,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun permisosDao(): PermisosDao
    abstract fun outboxDao(): OutboxDao
    abstract fun territorioDao(): TerritorioDao
    abstract fun actividadesDao(): ActividadesDao
    abstract fun contingenciasDao(): ContingenciasDao
    abstract fun ventasDao(): VentasDao
    abstract fun notificacionesDao(): NotificacionesDao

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

        /** La lista de notificaciones guarda la hora de su última descarga (la muestra el Aprendiz). */
        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `notificaciones_meta` ADD COLUMN `updatedAt` INTEGER DEFAULT NULL")
            }
        }

        /** Agrega las notificaciones del usuario (con las leídas sin internet pendientes de avisar) y su conteo. */
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `notificaciones` (" +
                        "`id` INTEGER NOT NULL, `ownerId` INTEGER NOT NULL, `titulo` TEXT NOT NULL, `mensaje` TEXT NOT NULL, " +
                        "`leida` INTEGER NOT NULL, `tipo` TEXT, `fecha` TEXT, `pendingRead` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_notificaciones_ownerId` ON `notificaciones` (`ownerId`)")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `notificaciones_meta` (`ownerId` INTEGER NOT NULL, `noLeidas` INTEGER NOT NULL, PRIMARY KEY(`ownerId`))"
                )
            }
        }

        /** Agrega las ventas del cultivo (con sus pendientes de envío) y los catálogos de clientes y cosechas. */
        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `ventas` (" +
                        "`id` INTEGER NOT NULL, `cultivoId` INTEGER NOT NULL, `clienteId` INTEGER, `cliente` TEXT NOT NULL, " +
                        "`fecha` TEXT NOT NULL, `producto` TEXT NOT NULL, `cantidadKg` REAL NOT NULL, `total` REAL NOT NULL, " +
                        "`estado` TEXT NOT NULL, `loteProduccionId` INTEGER, `precioKg` REAL, `syncState` TEXT NOT NULL, " +
                        "`syncError` TEXT, `ownerId` INTEGER, PRIMARY KEY(`id`, `cultivoId`))"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ventas_cultivoId` ON `ventas` (`cultivoId`)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `ventas_clientes` (`id` INTEGER NOT NULL, `nombre` TEXT NOT NULL, PRIMARY KEY(`id`))")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `ventas_cosechas` (" +
                        "`id` INTEGER NOT NULL, `cultivoId` INTEGER NOT NULL, `calidad` TEXT NOT NULL, `fechaCosecha` TEXT, " +
                        "`stockKg` REAL NOT NULL, `precioSugeridoKg` REAL, PRIMARY KEY(`id`))"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ventas_cosechas_cultivoId` ON `ventas_cosechas` (`cultivoId`)")
            }
        }

        /** Los cultivos pueden registrarse sin internet: estado de envío, motivo de rechazo y dueño. */
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `territorio_cultivos` ADD COLUMN `syncState` TEXT NOT NULL DEFAULT 'SYNCED'")
                db.execSQL("ALTER TABLE `territorio_cultivos` ADD COLUMN `syncError` TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE `territorio_cultivos` ADD COLUMN `ownerId` INTEGER DEFAULT NULL")
            }
        }

        /** Agrega las contingencias fitosanitarias (con sus pendientes de envío). */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `contingencias` (" +
                        "`id` INTEGER NOT NULL, `cultivoId` INTEGER NOT NULL, `cultivo` TEXT NOT NULL, " +
                        "`unidad` TEXT NOT NULL, `lote` TEXT NOT NULL, `epa` TEXT NOT NULL, `tipo` TEXT NOT NULL, " +
                        "`fecha` TEXT NOT NULL, `gravedad` TEXT NOT NULL, `estado` TEXT NOT NULL, " +
                        "`descripcion` TEXT NOT NULL, `fotos` TEXT NOT NULL, `totalFotos` INTEGER NOT NULL, " +
                        "`syncState` TEXT NOT NULL, `syncError` TEXT, `ownerId` INTEGER, PRIMARY KEY(`id`))"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_contingencias_cultivoId` ON `contingencias` (`cultivoId`)")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `contingencias_meta` (" +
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
