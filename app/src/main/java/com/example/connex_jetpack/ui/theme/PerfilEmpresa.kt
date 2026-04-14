package com.example.connex_jetpack.ui.theme

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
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

    LaunchedEffect(uid) { viewModel.cargarPerfil(uid) }

    LaunchedEffect(uiState.guardadoOk) {
        if (uiState.guardadoOk) snackbarHostState.showSnackbar("Perfil actualizado correctamente")
    }

    val fotoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { viewModel.subirFoto(uid, it) }
    }

    Scaffold(
        bottomBar = { BottomBar(navController = navController, isEmpresa = true) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        if (uiState.isLoading) {
            val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.loading_animation))
            val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // ── Logo de empresa ──────────────────────────────────────────
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Perfil de Empresa",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B396A)
                    )
                    IconButton(onClick = { viewModel.toggleEditMode() }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = if (uiState.editMode) "Cancelar edición" else "Editar perfil",
                            tint = if (uiState.editMode) MaterialTheme.colorScheme.error else Color(0xFF1B396A)
                        )
                    }
                }
            }

            // ── Foto de empresa ──────────────────────────────────────────
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(Color.LightGray),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!uiState.fotoPerfilUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = uiState.fotoPerfilUrl,
                                contentDescription = "Logo empresa",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        }
                        if (uiState.isUploading) {
                            CircularProgressIndicator(modifier = Modifier.size(36.dp), color = Color(0xFF1B396A))
                        } else {
                            IconButton(
                                onClick = { fotoLauncher.launch("image/*") },
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color.White, CircleShape)
                                    .border(1.dp, Color.Gray, CircleShape)
                                    .align(Alignment.BottomEnd)
                            ) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = "Cambiar foto", tint = Color(0xFF1B396A), modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                }
            }

            // ── Datos del perfil (vista / edición) ───────────────────────
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (uiState.editMode) {
                            OutlinedTextField(
                                value = uiState.nombreEmpresa,
                                onValueChange = { viewModel.onNombreChange(it) },
                                label = { Text("Nombre empresa") },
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
                                value = uiState.provincia,
                                onValueChange = { viewModel.onProvinciaChange(it) },
                                label = { Text("Provincia") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = uiState.descripcion,
                                onValueChange = { viewModel.onDescripcionChange(it) },
                                label = { Text("Descripción") },
                                modifier = Modifier.fillMaxWidth().height(120.dp),
                                maxLines = 5
                            )
                            Text(
                                "${uiState.descripcion.length}/300 caracteres",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { viewModel.toggleEditMode() },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Cancelar") }
                                Button(
                                    onClick = { viewModel.guardarPerfil(uid) },
                                    enabled = !uiState.isSaving,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B396A))
                                ) {
                                    if (uiState.isSaving) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    else Text("Guardar", color = Color.White)
                                }
                            }
                        } else {
                            ProfileField("👔 Empresa", uiState.nombreEmpresa)
                            ProfileField("🏢 Sector", uiState.sector)
                            ProfileField("📍 Provincia", uiState.provincia)
                            if (uiState.descripcion.isNotBlank()) ProfileField("📝 Descripción", uiState.descripcion)
                        }
                    }
                }
            }

            // ── Ofertas publicadas ───────────────────────────────────────
            item {
                Divider()
                Text(
                    "Ofertas publicadas (${uiState.ofertas.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF1B396A),
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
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
                    elevation = CardDefaults.cardElevation(2.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("• $puesto", color = Color.Black, fontWeight = FontWeight.Medium)
                            Text("Modalidad: $modalidad", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                            Text("Salario: $salario €/mes", color = Color.DarkGray, style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = {
                            if (docId != null) {
                                val backup = oferta
                                viewModel.eliminarOferta(uid, docId, index)
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar("Oferta eliminada", actionLabel = "Deshacer")
                                    if (result == SnackbarResult.ActionPerformed) {
                                        viewModel.restaurarOferta(uid, docId, backup, index)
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
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ProfileField(label: String, value: String) {
    if (value.isBlank()) return
    Column {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = Color(0xFF1B396A))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
    }
}
