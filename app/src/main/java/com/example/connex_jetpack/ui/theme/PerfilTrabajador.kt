package com.example.connex_jetpack.ui.theme

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.connex_jetpack.ui.components.BottomBar
import com.example.connex_jetpack.viewmodel.PerfilTrabajadorViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ProfileTrabajador(
    navController: NavController,
    viewModel: PerfilTrabajadorViewModel = viewModel()
) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uid) {
        viewModel.cargarPerfil(uid)
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { viewModel.subirFoto(uid, it) }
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
                .verticalScroll(rememberScrollState())
                .background(Color(0xFFE3F2FD))
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.fotoPerfilUrl != null) {
                    AsyncImage(
                        model = uiState.fotoPerfilUrl,
                        contentDescription = "Foto de perfil",
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                }
                if (uiState.isUploading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(40.dp),
                        color = Color(0xFF1B396A)
                    )
                } else {
                    IconButton(
                        onClick = { launcher.launch("image/*") },
                        modifier = Modifier
                            .size(50.dp)
                            .background(Color.White, shape = CircleShape)
                            .border(1.dp, Color.Gray, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = "Cambiar foto",
                            tint = Color(0xFF1B396A),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = uiState.nombre,
                onValueChange = { viewModel.onNombreChange(it) },
                label = { Text("Nombre") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.apellidos,
                onValueChange = { viewModel.onApellidosChange(it) },
                label = { Text("Apellidos") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.sector,
                onValueChange = { viewModel.onSectorChange(it) },
                label = { Text("Sector") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.profesion,
                onValueChange = { viewModel.onProfesionChange(it) },
                label = { Text("Profesión") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.provincia,
                onValueChange = { viewModel.onProvinciaChange(it) },
                label = { Text("Provincia") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.bio,
                onValueChange = { viewModel.onBioChange(it) },
                label = { Text("Biografía") },
                placeholder = { Text("Háblanos un poco de ti...") },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                maxLines = 5
            )

            if (uiState.error != null) {
                Text(
                    text = "Error al guardar. Inténtalo de nuevo.",
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (uiState.guardadoOk) {
                Text("Cambios guardados correctamente", color = Color(0xFF2E7D32))
            }

            Button(
                onClick = { viewModel.guardarPerfil(uid) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B396A))
            ) {
                Text("Guardar cambios", color = Color.White)
            }
        }
    }
}
