package com.example.connex_jetpack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class FiltrosTrabajadorUiState(
    val sector: String = "",
    val contrato: String = "",
    val modalidad: String = "",
    val provincia: String = "",
    val distanciaKm: Float = 10f,
    val salarioMin: Float = 1000f,
    val isLoading: Boolean = true,
    val guardadoOk: Boolean = false,
    val error: String? = null
)

class FiltrosTrabajadorViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(FiltrosTrabajadorUiState())
    val uiState: StateFlow<FiltrosTrabajadorUiState> = _uiState.asStateFlow()

    fun cargarFiltros(uid: String) {
        viewModelScope.launch {
            try {
                val doc = db.collection("trabajadores").document(uid).get().await()
                val filtros = doc.get("filtros") as? Map<*, *>
                _uiState.value = FiltrosTrabajadorUiState(
                    sector = filtros?.get("sector") as? String ?: "",
                    contrato = filtros?.get("contrato") as? String ?: "",
                    modalidad = filtros?.get("modalidad") as? String ?: "",
                    provincia = filtros?.get("provincia") as? String ?: "",
                    distanciaKm = (filtros?.get("distancia") as? Long)?.toFloat() ?: 10f,
                    salarioMin = (filtros?.get("salario") as? Long)?.toFloat() ?: 1000f,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun onSectorChange(value: String) { _uiState.value = _uiState.value.copy(sector = value) }
    fun onContratoChange(value: String) { _uiState.value = _uiState.value.copy(contrato = value) }
    fun onModalidadChange(value: String) { _uiState.value = _uiState.value.copy(modalidad = value) }
    fun onProvinciaChange(value: String) { _uiState.value = _uiState.value.copy(provincia = value) }
    fun onDistanciaChange(value: Float) { _uiState.value = _uiState.value.copy(distanciaKm = value) }
    fun onSalarioChange(value: Float) { _uiState.value = _uiState.value.copy(salarioMin = value) }

    fun guardarFiltros(uid: String) {
        val state = _uiState.value
        val filtros = mapOf(
            "sector" to state.sector,
            "contrato" to state.contrato,
            "modalidad" to state.modalidad,
            "provincia" to state.provincia,
            "distancia" to state.distanciaKm.toInt(),
            "salario" to state.salarioMin.toInt()
        )
        viewModelScope.launch {
            try {
                db.collection("trabajadores").document(uid).update("filtros", filtros).await()
                _uiState.value = _uiState.value.copy(guardadoOk = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
}
