package com.example.connex_jetpack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.connex_jetpack.ui.components.BottomBar
import com.example.connex_jetpack.ui.components.SwipeOfertaCards
import com.example.connex_jetpack.viewmodel.OfertasViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun PantallaOfertasScreen(
    navController: NavController,
    viewModel: OfertasViewModel = viewModel()
) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uid) {
        uid?.let { viewModel.cargarOfertas(it) }
    }

    Scaffold(
        bottomBar = { BottomBar(navController = navController, isEmpresa = false) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF4E8ADB))
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(color = Color.White)
                }
                uiState.error != null -> {
                    Text(
                        text = "Error al cargar ofertas. Inténtalo de nuevo.",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                uiState.ofertas.isEmpty() -> {
                    Text(
                        text = "No se han encontrado ofertas que coincidan con tus filtros.",
                        color = Color.White,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                else -> {
                    SwipeOfertaCards(
                        listaOfertas = uiState.ofertas,
                        onLike = { oferta -> uid?.let { viewModel.guardarSwipe(it, oferta, "like") } },
                        onNope = { oferta -> uid?.let { viewModel.guardarSwipe(it, oferta, "nope") } },
                        onSuperLike = { oferta -> uid?.let { viewModel.guardarSwipe(it, oferta, "superlike") } },
                        onVerMas = { /* TODO: navegar a detalle de oferta */ }
                    )
                }
            }
        }
    }
}
