package com.example.redsocial.data.repository

import com.example.redsocial.data.local.Publicacion
import com.example.redsocial.data.local.PublicacionDao
import kotlinx.coroutines.flow.Flow

class PublicacionRepository(private val publicacionDao: PublicacionDao) {

    // Obtiene todas las publicaciones
    fun obtenerTodas(): Flow<List<Publicacion>> {
        return publicacionDao.obtenerTodas()
    }

    // Obtiene una publicacion por su ID
    suspend fun obtenerPorId(id: Int): Publicacion? {
        return publicacionDao.obtenerPorId(id)
    }

    // Guarda una nueva publicacion
    suspend fun insertar(publicacion: Publicacion) {
        publicacionDao.insertar(publicacion)
    }

    // Elimina una publicacion
    suspend fun eliminar(publicacion: Publicacion) {
        publicacionDao.eliminar(publicacion)
    }
}