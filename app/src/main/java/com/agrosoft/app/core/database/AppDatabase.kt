package com.agrosoft.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.agrosoft.app.core.sync.OutboxDao
import com.agrosoft.app.core.sync.OutboxEntity
import com.agrosoft.app.data.permisos.PermisoEntity
import com.agrosoft.app.data.permisos.PermisosDao

/** Base de datos única de la app: permisos, cola de pendientes y, más adelante, el caché de cada módulo. */
@Database(entities = [PermisoEntity::class, OutboxEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun permisosDao(): PermisosDao
    abstract fun outboxDao(): OutboxDao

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
    }
}
