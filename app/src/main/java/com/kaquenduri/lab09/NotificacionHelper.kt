package com.kaquenduri.lab09

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.RingtoneManager
import android.os.Build
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.kaquenduri.lab09.MainActivity
import com.kaquenduri.lab09.R

fun crearCanalNotificacion(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val nombre = "Canal Noti"
        val descripcion = "Notificacion de recordatorios"
        val importancia = NotificationManager.IMPORTANCE_HIGH
        val canal = NotificationChannel("recordatorio_id", nombre, importancia).apply {
            this.description = descripcion
            setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), null)
        }
        val manager: NotificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(canal)
    }
}

fun mostrarNotificacion(context: Context, mensaje: String) {

    if (ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        ActivityCompat.requestPermissions(
            context as MainActivity,
            arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            1
        )
    }else{
        val builder = NotificationCompat.Builder(context, "recordatorio_id")
            .setSmallIcon(R.drawable.campana)
            .setContentTitle("Recordatorio")
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        Log.d("MainActivity", "Notificacion: $mensaje")

        with(NotificationManagerCompat.from(context)) {
            notify(1, builder.build())
        }
    }
}