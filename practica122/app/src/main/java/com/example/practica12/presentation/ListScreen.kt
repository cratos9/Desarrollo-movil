package com.example.practica12.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// composable para el item de la lista
@Composable
fun TiposScreen(viewModel: PokeViewModel, onTypeClick: (String) -> Unit) {

    // cargar lista de tipos al iniciar la pantalla
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(viewModel.tipos.value) { tipo ->
            ListItemPoke(texto = tipo.name.uppercase(), onClick = { onTypeClick(tipo.id)  })
        }
    }
}

// composable para el item de la lista
@Composable
fun PokemonsByTypeScreen(viewModel: PokeViewModel, typeId: String, onPokeClick: (String) -> Unit) {

    // cargar lista de pokemones por tipo al iniciar la pantalla
    LaunchedEffect(typeId) { viewModel.cargarPokemonsPorTipo(typeId) }

    // mostrar lista de pokemones por tipo
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(viewModel.pokemonsPorTipo.value) { poke ->
            ListItemPoke(
                texto = "#${poke.id} - ${poke.name.uppercase()}",
                onClick = { onPokeClick(poke.id) })
        }
    }
}

// composable para el item de la lista
@Composable
fun ListItemPoke(texto: String, onClick: () -> Unit) {

    // item de la lista
    Card(modifier = Modifier.fillMaxWidth().padding(8.dp).clickable { onClick() }) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            // simular pokebola
            Box( modifier = Modifier.size(24.dp).background(Color.Red, CircleShape).border(2.dp, Color.Black, CircleShape) ) {
                Box( modifier = Modifier.size(10.dp).background( Color.White, CircleShape).align(Alignment.Center))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = texto, style = MaterialTheme.typography.titleMedium)
        }
    }
}