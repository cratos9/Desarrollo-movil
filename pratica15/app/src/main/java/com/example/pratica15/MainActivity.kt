
package com.example.pratica15

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Obtener el token de Firebase
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->

                if (!task.isSuccessful) {
                    Log.e(
                        "FCM_TOKEN",
                        "Error al obtener el token",
                        task.exception
                    )
                    return@addOnCompleteListener
                }

                val token = task.result

                Log.d("FCM_TOKEN", "Token generado: $token")
            }

        // Interfaz de usuario
        setContent {
            NotificacionScreen()
        }
    }
}
