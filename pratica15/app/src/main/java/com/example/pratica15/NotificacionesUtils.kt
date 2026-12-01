package com.example.pratica15

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

// funcion para crear un canal de notificacion y registrarlo en el sistema
fun crearCanalNotificacion(context: Context, idCanal: String) {
    // verificar si la version de android
    if (Build.VERSION.SDK_INT >= Build. VERSION_CODES.O) {
        val nombre = "Canal Practica 15"
        val descripcion = "Canal de notificaciones locales y remotas"
        val importancia = NotificationManager.IMPORTANCE_HIGH
        val canal = NotificationChannel(idCanal, nombre, importancia).apply { description = descripcion }
        val notificationManager: NotificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(canal)
    }
}

// funcion para mostrar una notificacion
@SuppressLint("MissingPermission")
fun mostrarNotificacion(context: Context, idCanal: String, titulo: String, mensaje: String) {
    // crear el intent para la actividad principal
    val intent = Intent(context, MainActivity :: class.java).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK }
    val pendingIntent: PendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE )
    // construir la notificacion
    val builder = NotificationCompat.Builder(context, idCanal)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle(titulo)
        .setContentText(mensaje)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
    // mostrar la notificacion
    NotificationManagerCompat.from(context).notify((0 .. 1000).random(), builder.build())
}