package com.example.connex_jetpack.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

data class PerfilTrabajadorUiState(
    val nombre: String = "",
    val apellidos: String = "",
    val sector: String = "",
    val profesion: String = "",
    val provincia: String = "",
    val bio: String = "",
    val fotoPerfilUrl: String? = null,
    val isLoading: Boolean = true,
    val isUploading: Boolean = false,
    val guardadoOk: Boolean = false,
    val error: String? = null
)

class PerfilTrabajadorViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val _uiState = MutableStateFlow(PerfilTrabajadorUiState())
    val uiState: StateFlow<PerfilTrabajadorUiState> = _uiState.asStateFlow()

    fun cargarPerfil(uid: String) {
        viewModelScope.launch {
            try {
                val doc = db.collection("trabajadores").document(uid).get().await()
                if (doc.exists()) {
                    _uiState.value = PerfilTrabajadorUiState(
                        nombre = doc.getString("nombre") ?: "",
                        apellidos = doc.getString("apellidos") ?: "",
                        sector = doc.getString("sector") ?: "",
                        profesion = doc.getString("profesion") ?: "",
                        provincia = doc.getString("provincia") ?: "",
                        bio = doc.getString("bio") ?: "",
                        fotoPerfilUrl = doc.getString("fotoPerfil"),
                        isLoading = false
                    )
                } else {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun onNombreChange(value: String) { _uiState.value = _uiState.value.copy(nombre = value) }
    fun onApellidosChange(value: String) { _uiState.value = _uiState.value.copy(apellidos = value) }
    fun onSectorChange(value: String) { _uiState.value = _uiState.value.copy(sector = value) }
    fun onProfesionChange(value: String) { _uiState.value = _uiState.value.copy(profesion = value) }
    fun onProvinciaChange(value: String) { _uiState.value = _uiState.value.copy(provincia = value) }
    fun onBioChange(value: String) { if (value.length <= 250) _uiState.value = _uiState.value.copy(bio = value) }

    fun subirFoto(uid: String, uri: Uri) {
        _uiState.value = _uiState.value.copy(isUploading = true)
        val ref = storage.reference.child("fotos_perfil/${UUID.randomUUID()}")
        ref.putFile(uri)
            .addOnSuccessListener {
                ref.downloadUrl.addOnSuccessListener { downloadUri ->
                    val url = downloadUri.toString()
                    _uiState.value = _uiState.value.copy(fotoPerfilUrl = url, isUploading = false)
                    db.collection("trabajadores").document(uid).update("fotoPerfil", url)
                }
            }
            .addOnFailureListener {
                _uiState.value = _uiState.value.copy(isUploading = false, error = it.message)
            }
    }

    fun guardarPerfil(uid: String) {
        val state = _uiState.value
        viewModelScope.launch {
            try {
                db.collection("trabajadores").document(uid).update(
                    mapOf(
                        "nombre" to state.nombre,
                        "apellidos" to state.apellidos,
                        "sector" to state.sector,
                        "profesion" to state.profesion,
                        "provincia" to state.provincia,
                        "bio" to state.bio
                    )
                ).await()
                _uiState.value = _uiState.value.copy(guardadoOk = true, error = null)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
}
