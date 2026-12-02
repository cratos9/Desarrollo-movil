package com.example.redsocial.data.local

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

suspend fun copiarImagenAlAlmacenamiento(context: Context, uriOriginal: Uri): String = withContext(Dispatchers.IO) {

    val directorio = File(context.filesDir, "publicaciones")

    if (!directorio.exists()) { directorio.mkdirs() }

    val tipoMime = context.contentResolver.getType(uriOriginal)
    val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(tipoMime) ?: "jpg"
    val archivo = File(directorio, "imagen_${System.currentTimeMillis()}.$extension")
    val entrada = context.contentResolver.openInputStream(uriOriginal) ?: throw IllegalStateException("No se pudo abrir la imagen")

    entrada.use { input ->
        archivo.outputStream().use { output -> input.copyTo(output) }
    }
    archivo.toUri().toString()
}