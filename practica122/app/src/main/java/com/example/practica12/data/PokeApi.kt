package com.example.practica12.data

import retrofit2.http.GET
import retrofit2.http.Path

interface PokeApi {

    // lista de pokemones
    @GET("type")
    suspend fun getTypes(): TypeListResponse

    // lista de pokemones por tipo
    @GET("type/{id}")
    suspend fun getPokemonsByType(@Path("id") id: String): TypeDetailResponse

    // detalle de pokemon
    @GET("pokemon/{id}")
    suspend fun getPokemonDetail(@Path("id") id: String): PokemonDetailResponse
}