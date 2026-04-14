package com.example.connex_jetpack.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.airbnb.lottie.compose.*
import com.example.connex_jetpack.R
import com.example.connex_jetpack.ui.components.BottomBar
import com.example.connex_jetpack.viewmodel.PerfilEmpresaViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

@Composable
fun ProfileEmpresa(
    navController: NavController,
    viewModel: PerfilEmpresaViewModel = viewModel()
) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(uid) {
        viewModel.cargarPerfil(uid)
    }

    Scaffold(
        bottomBar = { BottomBar(navController = navController, isEmpresa = true) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        if (uiState.isLoading) {
            val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.loading_animation))
            val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                LottieAnimation(composition, { progress }, modifier = Modifier.size(140.dp))
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE3F2FD))
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            item {
                Text("Perfil de Empresa", style = MaterialTheme.typography.headlineLarge, color = Color(0xFF1B396A))
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("👔 Nombre: ${uiState.nombreEmpresa}", style = MaterialTheme.typography.bodyLarge)
                        Text("🏢 Sector: ${uiState.sector}", style = MaterialTheme.typography.bodyLarge)
                        Text("📝 Descripción: ${uiState.descripcion}", style = MaterialTheme.typography.bodyLarge)
                        Text("📍 Provincia: ${uiState.provincia}", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            item {
                Divider()
                Text("Ofertas publicadas", style = MaterialTheme.typography.titleLarge, color = Color(0xFF1B396A))
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(uiState.ofertas.size) { index ->
                val oferta = uiState.ofertas[index]
                val puesto = oferta["puesto"] as? String ?: "Sin título"
                val modalidad = oferta["modalidad"] as? String ?: ""
                val salario = oferta["salario"] as? String ?: "No especificado"
                val docId = oferta["id"] as? String

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { docId?.let { navController.navigate("cards_filtro_empresa/$it") } },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("• $puesto", color = Color.Black)
                            Text("Modalidad: $modalidad", color = Color.Gray)
                            Text("Salario: $salario €/mes", color = Color.DarkGray)
                        }

                        IconButton(onClick = {
                            if (docId != null) {
                                val ofertaBackup = oferta
                                viewModel.eliminarOferta(uid, docId, index)
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = "Oferta eliminada",
                                        actionLabel = "Deshacer"
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        viewModel.restaurarOferta(uid, docId, ofertaBackup, index)
                                    }
                                }
                            }
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Red)
                        }
                    }
                }
            }

            item {
                Divider()
                Button(
                    onClick = { navController.navigate("crear_oferta") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B396A))
                ) {
                    Text("Crear nueva oferta", color = Color.White)
                }
            }
        }
    }
}
