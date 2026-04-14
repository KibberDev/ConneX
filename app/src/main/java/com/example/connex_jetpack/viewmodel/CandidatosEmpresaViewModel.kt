package com.example.connex_jetpack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class CandidatosUiState(
    val candidatos: List<Map<String, Any>> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class CandidatosEmpresaViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(CandidatosUiState())
    val uiState: StateFlow<CandidatosUiState> = _uiState.asStateFlow()

    fun cargarCandidatos(uidEmpresa: String, idOferta: String) {
        viewModelScope.launch {
            _uiState.value = CandidatosUiState(isLoading = true)
            try {
                val doc = db.collection("empresas").document(uidEmpresa)
                    .collection("ofertas").document(idOferta).get().await()

                val filtros = doc.data ?: run {
                    _uiState.value = CandidatosUiState(isLoading = false)
                    return@launch
                }

                val sector = filtros["sector"] as? String
                val modalidad = filtros["modalidad"] as? String
                val contrato = filtros["tipoContrato"] as? String
                val provincia = filtros["provincia"] as? String
                val salario = (filtros["salario"] as? String)?.toIntOrNull()

                val result = db.collection("trabajadores").get().await()
                val candidatos = mutableListOf<Map<String, Any>>()

                for (trabajador in result) {
                    val trab = trabajador.data.toMutableMap()
                    trab["_trabajadorId"] = trabajador.id
                    if (
                        (sector == null || trab["sector"] == sector) &&
                        (modalidad == null || trab["modalidad"] == modalidad) &&
                        (contrato == null || trab["contrato"] == contrato) &&
                        (provincia == null || trab["provincia"] == provincia) &&
                        (salario == null || (trab["salario"] as? Long ?: 0) <= salario)
                    ) {
                        candidatos.add(trab)
                    }
                }
                _uiState.value = CandidatosUiState(candidatos = candidatos, isLoading = false)
            } catch (e: Exception) {
                _uiState.value = CandidatosUiState(isLoading = false, error = e.message)
            }
        }
    }
}
