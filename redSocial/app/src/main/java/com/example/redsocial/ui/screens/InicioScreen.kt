package com.example.redsocial.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.redsocial.data.local.Publicacion
import com.example.redsocial.viewmodel.PublicacionViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import android.net.Uri
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.example.redsocial.data.local.copiarImagenAlAlmacenamiento
import androidx.core.content.FileProvider
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import com.example.redsocial.data.local.crearArchivoTemporal
import java.io.File

// pantalla de inicio
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioScreen(viewModel: PublicacionViewModel) {
    val publicaciones by viewModel.publicaciones.collectAsState()
    var mostrarFormulario by remember { mutableStateOf(false) }

    // Scaffold con TopAppBar
    Scaffold(topBar = { TopAppBar(title = { Text("Red Social Local") }) }) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            // Mostrar el formulario de creacion de publicaciones
            if (mostrarFormulario) {
                CrearPublicacionForm(
                    onGuardar = { titulo, descripcion, fotoUri ->
                        viewModel.agregarPublicacion(titulo = titulo, descripcion = descripcion, fotoUri = fotoUri)
                        mostrarFormulario = false
                    },
                    onCancelar = { mostrarFormulario = false }
                )
            } else {
                // Mostrar la lista de publicaciones
                Button(onClick = { mostrarFormulario = true }, modifier = Modifier.fillMaxWidth()) { Text("Crear publicacion") }
                Spacer(modifier = Modifier.height(16.dp))
                if (publicaciones.isEmpty()) {
                    Text("Todavia no hay publicaciones.")
                } else {
                    // Lista de publicaciones
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(items = publicaciones, key = { publicacion -> publicacion.id }) { publicacion ->
                            PublicacionCard(publicacion = publicacion, onEliminar = { viewModel.eliminarPublicacion(publicacion) })
                        }
                    }
                }
            }
        }
    }
}

// formulario de creacion de publicaciones
@Composable
private fun CrearPublicacionForm(onGuardar: (String, String, String?) -> Unit, onCancelar: () -> Unit) {

    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var fotoUri by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    // Selector de galeria
    val selectorGaleria = rememberLauncherForActivityResult(contract = ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                try {
                    fotoUri = copiarImagenAlAlmacenamiento(context = context, uriOriginal = uri)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
    var uriCaptura by remember { mutableStateOf<Uri?>(null) }
    var archivoTemporal by remember { mutableStateOf<File?>(null) }
    var errorCamara by remember { mutableStateOf<String?>(null) }
    // Selector de camara
    val selectorCamara = rememberLauncherForActivityResult(contract = TakePicture()) { exito ->
        val uri = uriCaptura
        val archivo = archivoTemporal
        if (exito && uri != null) {
            coroutineScope.launch {
                try {
                    fotoUri = copiarImagenAlAlmacenamiento(context = context, uriOriginal = uri)
                    errorCamara = null
                } catch (e: Exception) {
                    errorCamara = "No se pudo guardar la fotografia"
                    e.printStackTrace()
                } finally {
                    archivo?.delete()
                    archivoTemporal = null
                    uriCaptura = null
                }
            }
        } else {
            archivo?.delete()
            archivoTemporal = null
            uriCaptura = null
        }
    }

    // Formulario
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Botones del formulario
        Text("Nueva publicacion")
        OutlinedTextField(value = titulo, onValueChange = { titulo = it }, label = { Text("Titulo") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = descripcion, onValueChange = { descripcion = it }, label = { Text("Descripcion") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        Button(onClick = { selectorGaleria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.fillMaxWidth()) { Text("Seleccionar fotografia") }
        Button(onClick = {
                try {
                    val archivo = crearArchivoTemporal(context)
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
                    archivoTemporal = archivo
                    uriCaptura = uri
                    selectorCamara.launch(uri)
                } catch (e: Exception) {
                    errorCamara = "No se pudo abrir la camara"
                    e.printStackTrace()
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Tomar fotografia") }
        if (errorCamara != null) {
            Text(errorCamara!!)
        }
        if (fotoUri != null) {
            AsyncImage(model = fotoUri, contentDescription = "Fotografia seleccionada", modifier = Modifier.fillMaxWidth().height(200.dp), contentScale = ContentScale.Crop)
        } else {
            Text("No has seleccionado ninguna fotografia")
        }
        // Botones de guardar y cancelar
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { if (titulo.isNotBlank() && descripcion.isNotBlank()) { onGuardar(titulo.trim(), descripcion.trim(), fotoUri) } }, modifier = Modifier.weight(1f), enabled = titulo.isNotBlank() && descripcion.isNotBlank()) { Text("Guardar") }
            Button(onClick = onCancelar, modifier = Modifier.weight(1f)) { Text("Cancelar") }
        }
    }
}


// tarjeta de publicacion
@Composable
private fun PublicacionCard(publicacion: Publicacion, onEliminar: () -> Unit) {
    val formatoFecha = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val fechaFormateada = formatoFecha.format(Date(publicacion.fecha))
   // Tarjeta de publicacion
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(publicacion.titulo)
            Text(publicacion.descripcion)
            Text("Fecha: $fechaFormateada")
            if (publicacion.fotoUri != null) {
                AsyncImage(
                    model = publicacion.fotoUri,
                    contentDescription = "Fotografia de la publicacion",
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentScale = ContentScale.Crop
                )
            }
            Button(onClick = onEliminar) { Text("Eliminar publicacion") }
        }
    }
}