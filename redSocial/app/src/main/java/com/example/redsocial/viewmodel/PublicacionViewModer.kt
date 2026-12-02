package com.example.redsocial.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.redsocial.data.local.Publicacion
import com.example.redsocial.data.repository.PublicacionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PublicacionViewModel(private val repository: PublicacionRepository) : ViewModel() {

    // Lista observable de publicaciones
    val publicaciones: StateFlow<List<Publicacion>> = repository.obtenerTodas().stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = emptyList())

    // Agrega una nueva publicacion
    fun agregarPublicacion(titulo: String, descripcion: String, fotoUri: String?
    ) {
        viewModelScope.launch {
            val nuevaPublicacion = Publicacion(titulo = titulo, descripcion = descripcion, fotoUri = fotoUri)
            repository.insertar(nuevaPublicacion)
        }
    }

    // Elimina una publicacion
    fun eliminarPublicacion(publicacion: Publicacion) {
        viewModelScope.launch { repository.eliminar(publicacion) }
    }
}