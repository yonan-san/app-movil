package com.agrosoft.app.core.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.agrosoft.app.AgrosoftApplication

/** Envía los pendientes del usuario con la sesión abierta. Sin sesión no hay nada que enviar. */
class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val container = (applicationContext as AgrosoftApplication).container
        return when (container.syncOutbox()) {
            SyncResult.RETRY -> Result.retry()
            SyncResult.DONE, SyncResult.UNAUTHORIZED -> Result.success()
        }
    }
}
