package com.example.connex_jetpack.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.connex_jetpack.ui.components.BottomBar
import com.example.connex_jetpack.viewmodel.CandidatosEmpresaViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun CardsFiltradasEmpresa(
    navController: NavController,
    idOferta: String,
    viewModel: CandidatosEmpresaViewModel = viewModel()
) {
    val uidEmpresa = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(idOferta) {
        viewModel.cargarCandidatos(uidEmpresa, idOferta)
    }

    Scaffold(
        bottomBar = { BottomBar(navController = navController, isEmpresa = true) }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            uiState.error != null -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Error al cargar candidatos. Inténtalo de nuevo.")
                }
            }
            uiState.candidatos.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay candidatos que cumplan con los filtros seleccionados.")
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp)
                ) {
                    uiState.candidatos.forEach { cand ->
                        val nombre = cand["nombre"] as? String ?: "Sin nombre"
                        val sector = cand["sector"] as? String ?: "Sector desconocido"
                        val provincia = cand["provincia"] as? String ?: "Ubicación desconocida"

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text("👤 $nombre", style = MaterialTheme.typography.titleMedium)
                                Text("📍 $provincia")
                                Text("🔧 Sector: $sector")
                            }
                        }
                    }
                }
            }
        }
    }
}
