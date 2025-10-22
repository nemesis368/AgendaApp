package com.example.agendaapp.util

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import android.util.Log
import android.widget.Toast
import com.example.agendaapp.R
import com.example.agendaapp.model.Notificacion
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "agenda_app_channel"
        const val CHANNEL_NAME = "Recordatorios de Agenda"
        const val NOTIF_ID_KEY = "NOTIF_ID"
        const val NOTIF_MENSAJE_KEY = "NOTIF_MENSAJE"
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val defaultSoundUri: Uri = android.provider.Settings.System.DEFAULT_NOTIFICATION_URI

            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Canal para notificaciones de tareas y eventos."

                enableVibration(true)
                setVibrationPattern(longArrayOf(100, 200, 100, 300))

                val audioAttributes = AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .build()

                setSound(defaultSoundUri, audioAttributes)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun scheduleNotification(notificacion: Notificacion) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val notificationId = notificacion.id ?: System.currentTimeMillis().toInt()

        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(NOTIF_ID_KEY, notificationId)
            putExtra(NOTIF_MENSAJE_KEY, notificacion.mensaje)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dateTimeString = "${notificacion.fecha} ${notificacion.hora}"
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

        try {
            val date = sdf.parse(dateTimeString)
            if (date == null) return

            val calendar = Calendar.getInstance().apply {
                time = date
            }

            if (calendar.timeInMillis > System.currentTimeMillis()) {
                val timeInMillis = calendar.timeInMillis

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            timeInMillis,
                            pendingIntent
                        )
                    } else {
                        // Alarma inexacta como fallback
                        alarmManager.setWindow(
                            AlarmManager.RTC_WAKEUP,
                            timeInMillis,
                            60000,
                            pendingIntent
                        )
                        Toast.makeText(context, "Permiso de alarma exacto denegado. El recordatorio puede retrasarse.", Toast.LENGTH_LONG).show()
                    }
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        timeInMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        timeInMillis,
                        pendingIntent
                    )
                }
                Log.d("NotificationHelper", "Notificación programada para: $dateTimeString (ID: $notificationId)")
            } else {
                Log.d("NotificationHelper", "Tiempo pasado, no se programó la notificación.")
            }
        } catch (e: Exception) {
            Log.e("NotificationHelper", "Error al programar notificación: ${e.message}", e)
        }
    }
}