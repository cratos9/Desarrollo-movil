package com.example.redsocial.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// operaciones de base de datos
@Dao
interface PublicacionDao {

    // insertar o actualizar
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(publicacion: Publicacion)

    // obtener todas las publicaciones
    @Query("SELECT * FROM publicaciones ORDER BY fecha DESC")
    fun obtenerTodas(): Flow<List<Publicacion>>

    // obtener una publicacion por su id
    @Query("SELECT * FROM publicaciones WHERE id = :id")
    suspend fun obtenerPorId(id: Int): Publicacion?

    // eliminar una publicacion
    @Delete
    suspend fun eliminar(publicacion: Publicacion)
}