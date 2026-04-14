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

data class OfertasUiState(
    val ofertas: List<Map<String, Any>> = emptyList(),
    val isLoading: Boolean = true,
    val matchReciente: Boolean = false,
    val error: String? = null
)

class OfertasViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(OfertasUiState())
    val uiState: StateFlow<OfertasUiState> = _uiState.asStateFlow()

    fun cargarOfertas(uid: String) {
        viewModelScope.launch {
            _uiState.value = OfertasUiState(isLoading = true)
            try {
                val doc = db.collection("trabajadores").document(uid).get().await()
                val filtros = doc.get("filtros") as? Map<String, Any>

                // Cargar swipes ya realizados para excluirlos del deck
                val swipesYaHechos = db.collection("trabajadores").document(uid)
                    .collection("swipes").get().await()
                    .documents.map { it.id }.toSet()

                val empresas = db.collection("empresas").get().await()
                val resultado = mutableListOf<Map<String, Any>>()

                for (empresa in empresas) {
                    val ofertas = db.collection("empresas").document(empresa.id)
                        .collection("ofertas").get().await()
                    for (oferta in ofertas) {
                        val swipeId = "${empresa.id}_${oferta.id}"
                        if (swipeId in swipesYaHechos) continue  // ya swipeada, saltar

                        val datos = oferta.data.toMutableMap()
                        datos["_ofertaId"] = oferta.id
                        datos["_empresaId"] = empresa.id
                        datos["_empresaFoto"] = empresa.getString("fotoPerfil") ?: ""
                        datos["_empresaNombre"] = empresa.getString("nombre") ?: ""
                        if (coincideConFiltros(datos, filtros)) {
                            resultado.add(datos)
                        }
                    }
                }
                _uiState.value = OfertasUiState(ofertas = resultado, isLoading = false)
            } catch (e: Exception) {
                _uiState.value = OfertasUiState(isLoading = false, error = e.message)
            }
        }
    }

    fun guardarSwipe(uid: String, oferta: Map<String, Any>, tipo: String) {
        val ofertaId = oferta["_ofertaId"] as? String ?: return
        val empresaId = oferta["_empresaId"] as? String ?: return
        viewModelScope.launch {
            try {
                db.collection("trabajadores").document(uid)
                    .collection("swipes").document("${empresaId}_$ofertaId")
                    .set(mapOf(
                        "tipo" to tipo,
                        "empresaId" to empresaId,
                        "ofertaId" to ofertaId,
                        "timestamp" to System.currentTimeMillis()
                    )).await()

                if (tipo in listOf("like", "superlike")) {
                    val esMatch = MatchRepository.crearMatchSiProcede(uid, empresaId, ofertaId)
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

    private fun coincideConFiltros(datos: Map<String, Any>, filtros: Map<String, Any>?): Boolean {
        filtros ?: return true
        val sectorOk = filtros["sector"] == "" || filtros["sector"] == datos["sector"]
        val contratoOk = filtros["contrato"] == "" || filtros["contrato"] == datos["tipoContrato"]
        val modalidadOk = filtros["modalidad"] == "" || filtros["modalidad"] == datos["modalidad"]
        val provinciaOk = filtros["provincia"] == "" || filtros["provincia"] == datos["provincia"]
        val salarioFiltro = (filtros["salario"] as? Long)?.toInt() ?: 0
        val salarioOferta = when (val v = datos["salario"]) {
            is String -> v.toIntOrNull()
            is Long -> v.toInt()
            is Int -> v
            else -> null
        }
        val salarioOk = salarioOferta?.let { it >= salarioFiltro } ?: true
        return sectorOk && contratoOk && modalidadOk && provinciaOk && salarioOk
    }
}
