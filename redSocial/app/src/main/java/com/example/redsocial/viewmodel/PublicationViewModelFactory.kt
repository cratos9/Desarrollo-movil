package com.example.redsocial.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.redsocial.data.repository.PublicacionRepository

// clase para crear el ViewModel
class PublicacionViewModelFactory(private val repository: PublicacionRepository) : ViewModelProvider.Factory {

    // Crea el ViewModel
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(PublicacionViewModel::class.java)) {
            return PublicacionViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel desconocido")
    }
}