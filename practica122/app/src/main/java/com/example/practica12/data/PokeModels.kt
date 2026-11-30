package com.example.practica12.data

data class NamedResource(val name: String, val url: String) {
    // extraer ID de la url
    val id: String get() = url.trimEnd('/').substringAfterLast('/')
}

// pantalla 1: lista de categorias
data class TypeListResponse(val results: List<NamedResource>)

// pantalla 2: lista de pokemones
data class TypeDetailResponse(val pokemon: List<PokemonSlot>)
data class PokemonSlot(val pokemon: NamedResource)

// pantalla 3: detalle de pokemon
data class PokemonDetailResponse(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val stats: List<StatSlot>,
    val types: List<TypeSlot>
)
data class StatSlot(val base_stat: Int, val stat: NamedResource)
data class TypeSlot(val type: NamedResource)