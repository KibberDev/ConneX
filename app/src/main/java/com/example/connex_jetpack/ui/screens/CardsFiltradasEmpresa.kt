package com.example.connex_jetpack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.connex_jetpack.ui.components.SwipeTrabajadorCards
import com.example.connex_jetpack.viewmodel.CandidatosEmpresaViewModel
import com.example.connex_jetpack.viewmodel.MatchViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun CardsFiltradasEmpresa(
    navController: NavController,
    idOferta: String,
    candidatosViewModel: CandidatosEmpresaViewModel = viewModel(),
    matchViewModel: MatchViewModel = viewModel()
) {
    val uidEmpresa = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val uiState by candidatosViewModel.uiState.collectAsState()
    val matchState by matchViewModel.uiState.collectAsState()

    LaunchedEffect(idOferta) {
        candidatosViewModel.cargarCandidatos(uidEmpresa, idOferta)
    }

    // Diálogo de match
    if (matchState.matchReciente) {
        AlertDialog(
            onDismissRequest = { matchViewModel.onMatchVisto() },
            title = {
                Text("¡Es un Match!", fontWeight = FontWeight.Bold, color = Color(0xFF1B396A))
            },
            text = {
                Text("Has conectado con un candidato. Revisa tus matches para ponerte en contacto.")
            },
            confirmButton = {
                TextButton(onClick = {
                    matchViewModel.onMatchVisto()
                    navController.navigate("matches")
                }) {
                    Text("Ver matches", color = Color(0xFF1B396A))
                }
            },
            dismissButton = {
                TextButton(onClick = { matchViewModel.onMatchVisto() }) {
                    Text("Seguir buscando")
                }
            }
        )
    }

    Scaffold(
        bottomBar = { BottomBar(navController = navController, isEmpresa = true) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF4E8ADB))
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }
                uiState.error != null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Error al cargar candidatos. Inténtalo de nuevo.", color = Color.White)
                    }
                }
                uiState.candidatos.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay candidatos que cumplan los filtros.", color = Color.White)
                    }
                }
                else -> {
                    SwipeTrabajadorCards(
                        listaCandidatos = uiState.candidatos,
                        onLike = { candidato ->
                            val trabajadorId = candidato["_trabajadorId"] as? String ?: return@SwipeTrabajadorCards
                            matchViewModel.guardarSwipeEmpresa(uidEmpresa, trabajadorId, idOferta, "like")
                        },
                        onNope = { candidato ->
                            val trabajadorId = candidato["_trabajadorId"] as? String ?: return@SwipeTrabajadorCards
                            matchViewModel.guardarSwipeEmpresa(uidEmpresa, trabajadorId, idOferta, "nope")
                        }
                    )
                }
            }
        }
    }
}
