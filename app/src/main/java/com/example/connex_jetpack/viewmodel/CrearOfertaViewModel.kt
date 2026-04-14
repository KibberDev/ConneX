package com.example.connex_jetpack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class CrearOfertaUiState(
    val puesto: String = "",
    val sector: String = "",
    val modalidad: String = "",
    val provincia: String = "",
    val salario: Float = 1000f,
    val contrato: String = "",
    val experiencia: String = "",
    val descripcion: String = "",
    val vacantes: String = "",
    val isPublishing: Boolean = false,
    val publicadaOk: Boolean = false,
    val errores: Map<String, String> = emptyMap(),
    val errorGeneral: String? = null
)

class CrearOfertaViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(CrearOfertaUiState())
    val uiState: StateFlow<CrearOfertaUiState> = _uiState.asStateFlow()

    fun onPuestoChange(v: String) { _uiState.value = _uiState.value.copy(puesto = v, errores = _uiState.value.errores - "puesto") }
    fun onSectorChange(v: String) { _uiState.value = _uiState.value.copy(sector = v, errores = _uiState.value.errores - "sector") }
    fun onModalidadChange(v: String) { _uiState.value = _uiState.value.copy(modalidad = v, errores = _uiState.value.errores - "modalidad") }
    fun onProvinciaChange(v: String) { _uiState.value = _uiState.value.copy(provincia = v, errores = _uiState.value.errores - "provincia") }
    fun onSalarioChange(v: Float) { _uiState.value = _uiState.value.copy(salario = v) }
    fun onContratoChange(v: String) { _uiState.value = _uiState.value.copy(contrato = v, errores = _uiState.value.errores - "contrato") }
    fun onExperienciaChange(v: String) { _uiState.value = _uiState.value.copy(experiencia = v) }
    fun onDescripcionChange(v: String) { if (v.length <= 300) _uiState.value = _uiState.value.copy(descripcion = v) }
    fun onVacantesChange(v: String) { _uiState.value = _uiState.value.copy(vacantes = v, errores = _uiState.value.errores - "vacantes") }
    fun onErrorGeneralVisto() { _uiState.value = _uiState.value.copy(errorGeneral = null) }

    fun publicarOferta(uid: String) {
        val errores = validar()
        if (errores.isNotEmpty()) {
            _uiState.value = _uiState.value.copy(errores = errores)
            return
        }

        val state = _uiState.value
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isPublishing = true)
            try {
                db.collection("empresas").document(uid).collection("ofertas").add(
                    mapOf(
                        "puesto" to state.puesto.trim(),
                        "sector" to state.sector,
                        "modalidad" to state.modalidad,
                        "provincia" to state.provincia,
                        "salario" to state.salario.toInt().toString(),
                        "experiencia" to state.experiencia.trim(),
                        "descripcion" to state.descripcion.trim(),
                        "vacantes" to state.vacantes.trim(),
                        "tipoContrato" to state.contrato
                    )
                ).await()
                _uiState.value = _uiState.value.copy(isPublishing = false, publicadaOk = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isPublishing = false,
                    errorGeneral = "No se pudo publicar la oferta. Inténtalo de nuevo."
                )
            }
        }
    }

    private fun validar(): Map<String, String> {
        val state = _uiState.value
        val errores = mutableMapOf<String, String>()
        if (state.puesto.isBlank()) errores["puesto"] = "El puesto es obligatorio"
        if (state.sector.isBlank()) errores["sector"] = "Selecciona un sector"
        if (state.modalidad.isBlank()) errores["modalidad"] = "Selecciona una modalidad"
        if (state.provincia.isBlank()) errores["provincia"] = "Selecciona una provincia"
        if (state.contrato.isBlank()) errores["contrato"] = "Selecciona un tipo de contrato"
        val vacantesNum = state.vacantes.toIntOrNull()
        if (vacantesNum == null || vacantesNum <= 0) errores["vacantes"] = "Introduce un número de vacantes válido"
        return errores
    }
}
