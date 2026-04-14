package com.example.connex_jetpack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.connex_jetpack.ui.components.BottomBar
import com.example.connex_jetpack.ui.components.DesplegableContrato
import com.example.connex_jetpack.ui.components.DesplegableSector
import com.example.connex_jetpack.ui.components.DesplegableUbicacion
import com.example.connex_jetpack.ui.components.ModalidadSelector
import com.example.connex_jetpack.viewmodel.FiltrosTrabajadorViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun FiltrosTrabajadorScreen(
    navController: NavController,
    viewModel: FiltrosTrabajadorViewModel = viewModel()
) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uid) {
        viewModel.cargarFiltros(uid)
    }

    LaunchedEffect(uiState.guardadoOk) {
        if (uiState.guardadoOk) navController.popBackStack()
    }

    Scaffold(
        bottomBar = { BottomBar(navController = navController, isEmpresa = false) }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF1B396A))
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE3F2FD))
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("Filtra tus preferencias", style = MaterialTheme.typography.titleLarge, color = Color(0xFF1B396A))

            DesplegableSector(
                selectedSector = uiState.sector,
                onSectorSelected = { viewModel.onSectorChange(it) }
            )

            DesplegableContrato(
                selectedContrato = uiState.contrato,
                onSelectedContrato = { viewModel.onContratoChange(it) }
            )

            ModalidadSelector(
                selectedModalidad = uiState.modalidad,
                onModalidadSelected = { viewModel.onModalidadChange(it) }
            )

            DesplegableUbicacion(
                selectedProvincia = uiState.provincia,
                onSelectedProvincia = { viewModel.onProvinciaChange(it) }
            )

            Column {
                Text("Distancia máxima (km): ${uiState.distanciaKm.toInt()}")
                Slider(
                    value = uiState.distanciaKm,
                    onValueChange = { viewModel.onDistanciaChange(it) },
                    valueRange = 1f..100f,
                    steps = 100,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF1B396A),
                        activeTrackColor = Color(0xFF1B396A)
                    )
                )
            }

            Column {
                Text("Salario mínimo: ${uiState.salarioMin.toInt()} €/mes")
                Slider(
                    value = uiState.salarioMin,
                    onValueChange = { viewModel.onSalarioChange(it) },
                    valueRange = 1000f..5000f,
                    steps = 500,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF1B396A),
                        activeTrackColor = Color(0xFF1B396A)
                    )
                )
            }

            if (uiState.error != null) {
                Text(
                    text = "Error al guardar. Inténtalo de nuevo.",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = { viewModel.guardarFiltros(uid) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B396A)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar filtros", color = Color.White)
            }
        }
    }
}
