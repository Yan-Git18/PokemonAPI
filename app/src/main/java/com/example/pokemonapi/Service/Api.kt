package com.example.pokemonapi.Service

import com.example.pokemonapi.Clases.PokemonList
import retrofit2.http.GET

interface PokemonApiService {
    @GET("pokemon?limit=10")
    suspend fun getPokemones(): PokemonList
}