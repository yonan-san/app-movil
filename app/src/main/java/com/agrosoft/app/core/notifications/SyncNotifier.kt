package com.agrosoft.app.core.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.agrosoft.app.R

/** Avisa al técnico, aunque no tenga la app abierta, cuando el servidor rechaza algo que había hecho sin internet. */
interface SyncNotifier {
    fun rejected(subject: String, reason: String)
}

class AndroidSyncNotifier(context: Context) : SyncNotifier {

    private val context = context.applicationContext
    private var nextId = FIRST_ID

    @SuppressLint("MissingPermission")
    override fun rejected(subject: String, reason: String) {
        val manager = NotificationManagerCompat.from(context)
        // Sin el permiso de notificaciones (Android 13+) el aviso queda dentro de la app, en la lista.
        val allowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (!allowed || !manager.areNotificationsEnabled()) return
        ensureChannel()
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_bell)
            .setContentTitle(context.getString(R.string.sync_rejected_title, subject))
            .setContentText(reason)
            .setStyle(NotificationCompat.BigTextStyle().bigText(reason))
            .setAutoCancel(true)
            .setContentIntent(launchIntent())
            .build()
        manager.notify(nextId++, notification)
    }

    private fun launchIntent() = context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
        android.app.PendingIntent.getActivity(
            context, 0, it, android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, context.getString(R.string.sync_channel_name), NotificationManager.IMPORTANCE_DEFAULT)
        )
    }

    private companion object {
        const val CHANNEL_ID = "sync_rejections"
        const val FIRST_ID = 1000
    }
}
