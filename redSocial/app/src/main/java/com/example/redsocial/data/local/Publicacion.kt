package com.example.redsocial.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// tabla de publicaciones
@Entity(tableName = "publicaciones")
data class Publicacion(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val titulo: String,
    val descripcion: String,
    val fotoUri: String?,
    val fecha: Long = System.currentTimeMillis()
)