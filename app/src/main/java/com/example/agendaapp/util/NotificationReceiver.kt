package com.example.agendaapp.util

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.agendaapp.R

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(NotificationHelper.NOTIF_ID_KEY, 0)
        val mensaje = intent.getStringExtra(NotificationHelper.NOTIF_MENSAJE_KEY) ?: "Recordatorio de Agenda"

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val builder = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_add) // Usar un icono real
            .setContentTitle("Recordatorio de Agenda")
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        manager.notify(id, builder.build())
    }
}