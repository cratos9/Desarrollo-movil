package com.example.redsocial.data.local

import android.content.Context
import android.os.Environment
import java.io.File

// Crea un archivo temporal en el directorio de imagenes
fun crearArchivoTemporal(context: Context): File {

    val directorio = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: throw IllegalStateException("No se pudo acceder al directorio de imagenes")
    if (!directorio.exists()) { directorio.mkdirs() }
    return File.createTempFile("captura_", ".jpg", directorio)
}