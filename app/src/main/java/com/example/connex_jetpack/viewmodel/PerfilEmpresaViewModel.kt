package com.example.connex_jetpack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class PerfilEmpresaUiState(
    val nombreEmpresa: String? = null,
    val sector: String? = null,
    val descripcion: String? = null,
    val provincia: String? = null,
    val ofertas: List<Map<String, Any>> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class PerfilEmpresaViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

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
                    nombreEmpresa = doc.getString("nombre"),
                    sector = doc.getString("sector"),
                    descripcion = doc.getString("descripcion"),
                    provincia = doc.getString("provincia"),
                    ofertas = ofertas,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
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
