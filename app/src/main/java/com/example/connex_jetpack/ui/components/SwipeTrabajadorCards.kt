package com.example.connex_jetpack.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.connex_jetpack.R

@Composable
fun SwipeTrabajadorCards(
    listaCandidatos: List<Map<String, Any>>,
    onLike: (Map<String, Any>) -> Unit,
    onNope: (Map<String, Any>) -> Unit
) {
    var currentIndex by remember { mutableStateOf(0) }

    if (currentIndex >= listaCandidatos.size) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No hay más candidatos disponibles",
                color = Color.White,
                style = MaterialTheme.typography.bodyLarge
            )
        }
        return
    }

    val candidato = listaCandidatos[currentIndex]

    TrabajadorCard(
        fotoUrl = candidato["fotoPerfil"] as? String,
        profesion = candidato["profesion"] as? String
            ?: candidato["sector"] as? String
            ?: "Sin profesión especificada",
        distanciaKm = candidato["provincia"] as? String ?: "Ubicación desconocida",
        onVerMas = {},
        onLike = {
            onLike(candidato)
            currentIndex++
        },
        onNope = {
            onNope(candidato)
            currentIndex++
        }
    )
}
