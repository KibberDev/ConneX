package com.example.connex_jetpack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.connex_jetpack.ui.components.BottomBar
import com.example.connex_jetpack.utils.isEmpresaGlobal
import com.example.connex_jetpack.viewmodel.MatchViewModel
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MatchesScreen(
    navController: NavController,
    viewModel: MatchViewModel = viewModel()
) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val isEmpresa = isEmpresaGlobal.value
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uid) {
        viewModel.cargarMatches(uid, isEmpresa)
    }

    Scaffold(
        bottomBar = { BottomBar(navController = navController, isEmpresa = isEmpresa) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE3F2FD))
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            Text(
                text = "Tus Matches",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B396A)
            )
            Spacer(modifier = Modifier.height(16.dp))

            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF1B396A))
                    }
                }
                uiState.error != null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Error al cargar matches. Inténtalo de nuevo.")
                    }
                }
                uiState.matches.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Aún no tienes matches", style = MaterialTheme.typography.titleMedium, color = Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Sigue swipeando para conectar", color = Color.Gray)
                        }
                    }
                }
                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(uiState.matches) { match ->
                            MatchCard(match = match, isEmpresa = isEmpresa)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchCard(match: Map<String, Any>, isEmpresa: Boolean) {
    val puesto = match["puesto"] as? String ?: ""
    val nombreTrabajador = match["nombreTrabajador"] as? String ?: ""
    val nombreEmpresa = match["nombreEmpresa"] as? String ?: ""
    val timestamp = match["timestamp"] as? Long ?: 0L
    val fecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono de match
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFFE3F2FD), shape = MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                Text("🤝", style = MaterialTheme.typography.titleLarge)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                if (isEmpresa) {
                    Text(
                        text = nombreTrabajador,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B396A)
                    )
                    Text(
                        text = "Para: $puesto",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                } else {
                    Text(
                        text = nombreEmpresa,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B396A)
                    )
                    Text(
                        text = puesto,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
                Text(text = fecha, style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
            }
        }
    }
}
