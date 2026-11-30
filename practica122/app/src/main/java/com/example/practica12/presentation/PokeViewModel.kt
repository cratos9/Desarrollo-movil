package com.example.practica12.presentation

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica12.data.NamedResource
import com.example.practica12.data.PokemonDetailResponse
import com.example.practica12.data.PokeRepository
import kotlinx.coroutines.launch
import kotlin.collections.emptyList

class PokeViewModel : ViewModel(){

    // repositorio de datos
    private val repository = PokeRepository()

    // lista de pokemones
    var tipos = mutableStateOf<List<NamedResource>>(emptyList())
    // lista de pokemones por tipo
    var pokemonsPorTipo = mutableStateOf<List<NamedResource>>(emptyList())
    // detalle de pokemon
    var pokemonDetalle = mutableStateOf<PokemonDetailResponse?>(null)

    // cargar lista de pokemones al iniciar la pantalla
    init { viewModelScope.launch { try { tipos.value = repository.getTypes() } catch (e: Exception) { } } }

    // cargar lista de pokemones por tipo
    fun cargarPokemonsPorTipo(id: String) { viewModelScope.launch { try { pokemonsPorTipo.value = repository.getPokemonsByType(id) } catch (e: Exception) { } } }

    // cargar detalle de pokemon
    fun cargarPokemonDetalle(id: String) {
        pokemonDetalle.value = null
        viewModelScope.launch { try { pokemonDetalle.value = repository.getPokemonDetail(id) } catch (e: Exception) { } }
    }
}