package com.example.connex_jetpack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.connex_jetpack.ui.components.SalarioSlider
import com.example.connex_jetpack.viewmodel.CrearOfertaViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun CrearOferta(
    navController: NavController,
    viewModel: CrearOfertaViewModel = viewModel()
) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Navegar tras publicar con éxito
    LaunchedEffect(uiState.publicadaOk) {
        if (uiState.publicadaOk) navController.navigate("oferta_publicada")
    }

    // Mostrar error general como Snackbar
    LaunchedEffect(uiState.errorGeneral) {
        uiState.errorGeneral?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onErrorGeneralVisto()
        }
    }

    Scaffold(
        bottomBar = { BottomBar(navController = navController, isEmpresa = true) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .background(Color(0xFFE3F2FD))
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Crear nueva oferta",
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFF1B396A)
            )

            // Puesto
            OutlinedTextField(
                value = uiState.puesto,
                onValueChange = { viewModel.onPuestoChange(it) },
                label = { Text("Puesto de trabajo *") },
                singleLine = true,
                isError = uiState.errores.containsKey("puesto"),
                supportingText = uiState.errores["puesto"]?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                colors = outlinedColors(),
                modifier = Modifier.fillMaxWidth()
            )

            // Sector
            DesplegableSector(
                selectedSector = uiState.sector,
                onSectorSelected = { viewModel.onSectorChange(it) }
            )
            uiState.errores["sector"]?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            // Modalidad
            ModalidadSelector(
                selectedModalidad = uiState.modalidad,
                onModalidadSelected = { viewModel.onModalidadChange(it) }
            )
            uiState.errores["modalidad"]?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            // Provincia
            DesplegableUbicacion(
                selectedProvincia = uiState.provincia,
                onSelectedProvincia = { viewModel.onProvinciaChange(it) }
            )
            uiState.errores["provincia"]?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            // Salario
            SalarioSlider(
                salario = uiState.salario,
                onSalarioChanged = { viewModel.onSalarioChange(it) }
            )

            // Contrato
            DesplegableContrato(
                selectedContrato = uiState.contrato,
                onSelectedContrato = { viewModel.onContratoChange(it) }
            )
            uiState.errores["contrato"]?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            // Experiencia (opcional)
            OutlinedTextField(
                value = uiState.experiencia,
                onValueChange = { viewModel.onExperienciaChange(it) },
                label = { Text("Experiencia requerida") },
                singleLine = true,
                colors = outlinedColors(),
                modifier = Modifier.fillMaxWidth()
            )

            // Descripción
            OutlinedTextField(
                value = uiState.descripcion,
                onValueChange = { viewModel.onDescripcionChange(it) },
                label = { Text("Descripción del puesto") },
                placeholder = { Text("Escribe una descripción") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                maxLines = 6,
                colors = outlinedColors()
            )
            Text(
                text = "${uiState.descripcion.length} / 300 caracteres",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )

            // Vacantes
            OutlinedTextField(
                value = uiState.vacantes,
                onValueChange = { viewModel.onVacantesChange(it) },
                label = { Text("Número de vacantes *") },
                singleLine = true,
                isError = uiState.errores.containsKey("vacantes"),
                supportingText = uiState.errores["vacantes"]?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                colors = outlinedColors(),
                modifier = Modifier.fillMaxWidth()
            )

            // Botón publicar
            Button(
                onClick = { uid?.let { viewModel.publicarOferta(it) } },
                enabled = !uiState.isPublishing,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B396A)),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (uiState.isPublishing) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Publicar oferta", color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
