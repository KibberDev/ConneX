package com.example.connex_jetpack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.connex_jetpack.repository.MatchRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class MatchesUiState(
    val matches: List<Map<String, Any>> = emptyList(),
    val isLoading: Boolean = true,
    val matchReciente: Boolean = false,
    val error: String? = null
)

class MatchViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(MatchesUiState())
    val uiState: StateFlow<MatchesUiState> = _uiState.asStateFlow()

    fun cargarMatches(uid: String, isEmpresa: Boolean) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val campo = if (isEmpresa) "empresaId" else "trabajadorId"
                val result = db.collection("matches")
                    .whereEqualTo(campo, uid)
                    .get().await()
                _uiState.value = _uiState.value.copy(
                    matches = result.documents.mapNotNull { it.data },
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun guardarSwipeEmpresa(
        uidEmpresa: String,
        trabajadorId: String,
        ofertaId: String,
        tipo: String
    ) {
        viewModelScope.launch {
            try {
                db.collection("empresas").document(uidEmpresa)
                    .collection("candidatos_swipes").document(trabajadorId)
                    .set(mapOf(
                        "tipo" to tipo,
                        "trabajadorId" to trabajadorId,
                        "ofertaId" to ofertaId,
                        "timestamp" to System.currentTimeMillis()
                    )).await()

                if (tipo == "like") {
                    val esMatch = MatchRepository.crearMatchSiProcede(trabajadorId, uidEmpresa, ofertaId)
                    if (esMatch) _uiState.value = _uiState.value.copy(matchReciente = true)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun onMatchVisto() {
        _uiState.value = _uiState.value.copy(matchReciente = false)
    }
}
