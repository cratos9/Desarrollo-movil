package com.example.pratica15

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

// clase para recibir notificaciones push
class MyFirebaseMessagingService : FirebaseMessagingService() {

    // funcion para recibir el token de notificacion
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM_TOKEN", "nuevo token generado: $token")
    }

    // funcion para recibir las notificaciones push
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        // procesar notificacion
        remoteMessage.notification?.let {
            Log.d("FCM_MENSAJE", "Cuerpo de la notificacion: ${it.body}")
            mostrarNotificacion(this, "canal_practica_15", it.title ?: "Alerta", it.body ?: "")
        }

        // procesar datos ocultos
        if (remoteMessage.data.isNotEmpty()){
            val tituloEspecial = remoteMessage.data["titulo_oculto"] ?: "Mensaje oculto"
            val mensajeEspecial = remoteMessage.data["mensaje_oculto"] ?: "Tienes datos nuevos"
            mostrarNotificacion(this, "canal_practica_15", tituloEspecial, mensajeEspecial)
        }
    }
}