package com.example.practica14

import com.example.practica14.data.AppDatabase
import com.example.practica14.data.MarcadorEntity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

// convierte un Drawable vectorial a Bitmap
private fun drawableToBitmap(context: Context, drawableId: Int): Bitmap {

    val drawable: Drawable = ContextCompat.getDrawable(context, drawableId) ?: throw IllegalArgumentException("no se encontro el grafico")

    val width = drawable.intrinsicWidth.coerceAtLeast(1)
    val height = drawable.intrinsicHeight.coerceAtLeast(1)

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)

    return bitmap
}

// pantalla principal del mapa
@Composable
fun MapaOSMScreen() {

    val context = LocalContext.current

    // obtener la base de datos y el DAO
    val database = remember { AppDatabase.getDatabase(context) }
    val marcadorDao = remember { database.marcadorDao() }

    // observar los marcadores guardados en room
    val marcadores by marcadorDao.obtenerMarcadores().collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()
    var permissionGranted by remember { mutableStateOf(false) }

    // coordenada seleccionada mediante long press
    var pendingPoint by remember { mutableStateOf<GeoPoint?>(null) }
    var titulo by remember { mutableStateOf("") }
    val currentLongPress = rememberUpdatedState<(GeoPoint) -> Unit>(
        newValue = { point ->
            pendingPoint = point
            titulo = ""
        }
    )

    // solicitar permiso de ubicacion
    val permissionLauncher = rememberLauncherForActivityResult(contract = ActivityResultContracts.RequestPermission()) { isGranted -> permissionGranted = isGranted }
    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        ) {
            permissionGranted = true
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    // crear y mostrar el mapa
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            MapView(ctx).apply {
                // configuracion del mapa
                setTileSource(TileSourceFactory.OpenTopo)
                setMultiTouchControls(true)
                controller.setZoom(17.0)
                controller.setCenter(GeoPoint(25.7905, -108.9875))
                // detectar pulsaciones prolongadas
                val eventsOverlay = MapEventsOverlay(object : MapEventsReceiver {
                        override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                            return false
                        }

                        override fun longPressHelper(p: GeoPoint?): Boolean {
                            if (p != null) {
                                currentLongPress.value(p)
                            }
                            return true
                        }
                    }
                )
                overlays.add(eventsOverlay)
            }
        },
        // actualizar los elementos del mapa
        update = { mapView ->
            // agregar ubicacion GPS personalizada
            if (permissionGranted && mapView.overlays.none { it is MyLocationNewOverlay }) {
                val locationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(context), mapView)

                // convertir el vectorial rojo a Bitmap
                val personBitmap = drawableToBitmap(context, R.drawable.ic_location_red)
                val directionBitmap = drawableToBitmap(context, R.drawable.ic_location_red)

                // personalizar los iconos GPS
                locationOverlay.setPersonIcon(personBitmap)
                locationOverlay.setDirectionArrow(personBitmap, directionBitmap)

                // activar GPS
                locationOverlay.enableMyLocation()
                locationOverlay.enableFollowLocation()

                // centrar el mapa al obtener la primera ubicacion
                locationOverlay.runOnFirstFix {
                    mapView.post {
                        val currentLocation = locationOverlay.myLocation
                        if (currentLocation != null) {
                            mapView.controller.setZoom(17.0)
                            mapView.controller.setCenter(currentLocation)
                        }
                    }
                }
                mapView.overlays.add(locationOverlay)
            }
            // eliminar los marcadores visuales anteriores
            mapView.overlays.removeAll { it is Marker }

            // dibujar los marcadores obtenidos desde Room
            marcadores.forEach { marcador -> val marker = Marker(mapView)
                marker.position = GeoPoint(marcador.latitud, marcador.longitud)
                marker.title = marcador.titulo
                marker.snippet = "Latitud: ${marcador.latitud}\n" + "Longitud: ${marcador.longitud}"
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                mapView.overlays.add(marker)
            }
            // redibujar el mapa
            mapView.invalidate()
        }
    )
    // ventana para asignar nombre al marcador
    if (pendingPoint != null) {
        AlertDialog(
            onDismissRequest = { pendingPoint = null },
            title = { Text("Nuevo marcador") },
            text = { OutlinedTextField(value = titulo, onValueChange = { titulo = it }, label = { Text("Nombre del lugar") }, placeholder = { Text("Ej. Universidad") }, singleLine = true) },
            confirmButton = {
                TextButton(
                    enabled = titulo.isNotBlank(), onClick = {
                        val point = pendingPoint ?: return@TextButton
                        // guardar el marcador en Room
                        coroutineScope.launch {
                            marcadorDao.insertarMarcador(MarcadorEntity(latitud = point.latitude, longitud = point.longitude, titulo = titulo.trim()))
                            pendingPoint = null
                        }
                    }
                ) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { pendingPoint = null }) { Text("Cancelar") } }
        )
    }
}