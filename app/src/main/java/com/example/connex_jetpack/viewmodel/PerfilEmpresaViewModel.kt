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

data class PerfilEmpresaUiState(
    val nombreEmpresa: String = "",
    val sector: String = "",
    val descripcion: String = "",
    val provincia: String = "",
    val fotoPerfilUrl: String? = null,
    val ofertas: List<Map<String, Any>> = emptyList(),
    val isLoading: Boolean = true,
    val editMode: Boolean = false,
    val isSaving: Boolean = false,
    val guardadoOk: Boolean = false,
    val isUploading: Boolean = false,
    val error: String? = null
)

class PerfilEmpresaViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val _uiState = MutableStateFlow(PerfilEmpresaUiState())
    val uiState: StateFlow<PerfilEmpresaUiState> = _uiState.asStateFlow()

    fun cargarPerfil(uid: String) {
        viewModelScope.launch {
            try {
                val doc = db.collection("empresas").document(uid).get().await()
                val ofertas = db.collection("empresas").document(uid)
                    .collection("ofertas").get().await()
                    .map { it.data.toMutableMap().also { m -> m["id"] = it.id } }

                _uiState.value = PerfilEmpresaUiState(
                    nombreEmpresa = doc.getString("nombre") ?: "",
                    sector = doc.getString("sector") ?: "",
                    descripcion = doc.getString("descripcion") ?: "",
                    provincia = doc.getString("provincia") ?: "",
                    fotoPerfilUrl = doc.getString("fotoPerfil"),
                    ofertas = ofertas,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun toggleEditMode() {
        _uiState.value = _uiState.value.copy(editMode = !_uiState.value.editMode, guardadoOk = false)
    }

    fun onNombreChange(v: String) { _uiState.value = _uiState.value.copy(nombreEmpresa = v) }
    fun onSectorChange(v: String) { _uiState.value = _uiState.value.copy(sector = v) }
    fun onDescripcionChange(v: String) { if (v.length <= 300) _uiState.value = _uiState.value.copy(descripcion = v) }
    fun onProvinciaChange(v: String) { _uiState.value = _uiState.value.copy(provincia = v) }

    fun guardarPerfil(uid: String) {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true)
            try {
                db.collection("empresas").document(uid).update(
                    mapOf(
                        "nombre" to state.nombreEmpresa.trim(),
                        "sector" to state.sector.trim(),
                        "descripcion" to state.descripcion.trim(),
                        "provincia" to state.provincia.trim()
                    )
                ).await()
                _uiState.value = _uiState.value.copy(isSaving = false, guardadoOk = true, editMode = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isSaving = false, error = e.message)
            }
        }
    }

    fun subirFoto(uid: String, uri: Uri) {
        _uiState.value = _uiState.value.copy(isUploading = true)
        val ref = storage.reference.child("fotos_empresa/${UUID.randomUUID()}")
        ref.putFile(uri)
            .addOnSuccessListener {
                ref.downloadUrl.addOnSuccessListener { downloadUri ->
                    val url = downloadUri.toString()
                    _uiState.value = _uiState.value.copy(fotoPerfilUrl = url, isUploading = false)
                    db.collection("empresas").document(uid).update("fotoPerfil", url)
                }
            }
            .addOnFailureListener {
                _uiState.value = _uiState.value.copy(isUploading = false, error = it.message)
            }
    }

    fun eliminarOferta(uid: String, docId: String, index: Int) {
        viewModelScope.launch {
            try {
                db.collection("empresas").document(uid)
                    .collection("ofertas").document(docId).delete().await()
                val nuevasOfertas = _uiState.value.ofertas.toMutableList().also { it.removeAt(index) }
                _uiState.value = _uiState.value.copy(ofertas = nuevasOfertas)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun restaurarOferta(uid: String, docId: String, oferta: Map<String, Any>, index: Int) {
        viewModelScope.launch {
            try {
                db.collection("empresas").document(uid)
                    .collection("ofertas").document(docId).set(oferta).await()
                val nuevasOfertas = _uiState.value.ofertas.toMutableList().also { it.add(index, oferta) }
                _uiState.value = _uiState.value.copy(ofertas = nuevasOfertas)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
}
