package com.example.pratica15

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging

// funcion para mostrar una notificacion
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificacionScreen(){
    // obtener el contexto y el id del canal
    val context =  LocalContext.current
    val idCanal = "canal_practica_15"
    var fcmToken by remember { mutableStateOf("Obteniendo token...") }

    // crear el canal de notificacion y obtener el token
    LaunchedEffect(Unit) {
        crearCanalNotificacion(context, idCanal)
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                fcmToken = task.result
                Log.d("FCM_TOKEN", "Token obtenido: $fcmToken")
            }
        }
    }

    // verificar el estado del permiso
    var permisoConcedido by remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
        } else {
            mutableStateOf(true)
        }
    }

    // lanzar el launcher para solicitar el permiso
    val permisoLauncher = rememberLauncherForActivityResult(contract = ActivityResultContracts.RequestPermission(), onResult = { isGranted -> permisoConcedido = isGranted })

    // mostrar la pantalla
    Scaffold( topBar = { TopAppBar( title = { Text("Notificaciones push y push FCM") }, colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer) )} ) {
        paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Tu Token de Firebase:", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(fcmToken, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(32.dp))

            // boton para lanzar una notificacion
            Button(onClick = {
                if (permisoConcedido){
                    mostrarNotificacion(context, idCanal, "Fase A", "Notificicaion Local Exitosa")
                } else {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
                        permisoLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }) { Text("Lanzar notificacion local") }
        }
    }
}