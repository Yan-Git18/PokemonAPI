package com.example.pokemonapi.Composable


import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pokemonapi.Clases.Pokemon
import com.example.pokemonapi.Clases.PokemonList
import com.example.pokemonapi.Service.PokemonApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Composable
fun ListPokemon() {

    val retrofit = Retrofit.Builder()
        .baseUrl("https://pokeapi.co/api/v2/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val apiService = retrofit.create(PokemonApiService::class.java)

    var isLoading by remember { mutableStateOf(true) }
    var hasNetworkError by remember { mutableStateOf(false) }
    var pokemones by remember { mutableStateOf(listOf<Pokemon>()) }

    // Cargamos los datos al iniciar
    LaunchedEffect(Unit) {
        try {
            isLoading = true
            hasNetworkError = false
            val response: PokemonList = apiService.getPokemones()
            pokemones = response.results
        } catch (e: Exception) {
            hasNetworkError = true
            Log.e("MAIN_APP", e.toString())
        } finally {
            isLoading = false
        }
    }

    if (hasNetworkError) {
        Text(text = "No se ha podido conectar con la PokeAPI")
    } else {
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column {
                Button(
                    onClick = {
                        pokemones = pokemones + Pokemon(
                            name = "PokemonBoton",
                            url = "https://pokeapi.co/api/v2/pokemon/20/"
                        )
                    },
                    modifier = Modifier.padding(8.dp)
                ) {
                    Text(text = "Agregar Pokémon")
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    items(pokemones) { pokemon ->
                        PokemonItem(pokemon)
                    }
                }
            }
        }
    }
}

@Composable
fun PokemonItem(pokemon: Pokemon) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = pokemon.name.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.titleMedium
            )
            Text(text = pokemon.url, style = MaterialTheme.typography.bodyMedium)
        }
    }
}