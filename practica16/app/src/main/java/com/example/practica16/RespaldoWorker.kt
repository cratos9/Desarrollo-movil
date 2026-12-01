package com.example.practica16

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

// clase para el worker
class RespaldoWorker (context: Context, workerParams: WorkerParameters) : CoroutineWorker(context, workerParams){

    // funcion que se ejecuta en segundo plano
    override suspend fun doWork() : Result {
        // obtiene los datos del inputData
        val nombreArchivo = inputData.getString("NOMBRE_ARCHIVO") ?: "respaldo_general.db"
        Log.d("WORK_MANAGER", "Iniciando el respaldo de $nombreArchivo")
        // simula el respaldo
        for (paso in 1..5){
            delay(1000L)
            val porcentaje = paso * 20
            setProgress(workDataOf("PROGRESO" to porcentaje))
            Log.d("WORK_MANAGER", "Progreso de $nombreArchivo: $porcentaje%")
        }

        mostrarNotificacionFinal(titulo = "Respaldo Finalizado", mensaje = "El archivo $nombreArchivo se guardo en segundo plano")

        val datosSalida = workDataOf("RESULTADO" to "Respaldo de $nombreArchivo finalizado al 100%")
        return Result.success(datosSalida)
    }

    // muestra la notificacion final
    private fun mostrarNotificacionFinal(titulo: String, mensaje: String){
        val idCanal = "canal_workmanager_16"

        // si la version de android es mayor o igual a Oreo crea el canal
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            val canal = NotificationChannel(idCanal, "Tareas en segundo plano", NotificationManager.IMPORTANCE_HIGH)
            val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(canal)
        }

        // si no tiene permiso, no muestra la notificacion
        val tienePermiso = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        // si no tiene permiso, no muestra la notificacion
        if (tienePermiso){
            // notificacion
            val notificacion = NotificationCompat.Builder(applicationContext, idCanal)
                .setSmallIcon(android.R.drawable.stat_sys_upload_done)
                .setContentTitle(titulo)
                .setContentText(mensaje)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setVibrate(LongArray(0))
                .build()
            // notificacion
            NotificationManagerCompat.from(applicationContext).notify(201, notificacion)
        }
    }
}