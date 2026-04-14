package com.example.connex_jetpack.repository

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object MatchRepository {
    private val db = FirebaseFirestore.getInstance()

    /**
     * Comprueba si hay match bidireccional y lo crea si no existe.
     * Devuelve true si se crea un match nuevo.
     */
    suspend fun crearMatchSiProcede(
        trabajadorId: String,
        empresaId: String,
        ofertaId: String
    ): Boolean {
        val matchId = "${trabajadorId}_${empresaId}_${ofertaId}"

        // Evitar duplicados
        if (db.collection("matches").document(matchId).get().await().exists()) return false

        // Comprobar que el trabajador dio like/superlike a la oferta
        val workerSwipe = db.collection("trabajadores").document(trabajadorId)
            .collection("swipes").document("${empresaId}_$ofertaId").get().await()
        val trabajadorLike = workerSwipe.exists() &&
                workerSwipe.getString("tipo") in listOf("like", "superlike")

        // Comprobar que la empresa dio like al trabajador
        val companySwipe = db.collection("empresas").document(empresaId)
            .collection("candidatos_swipes").document(trabajadorId).get().await()
        val empresaLike = companySwipe.exists() && companySwipe.getString("tipo") == "like"

        if (!trabajadorLike || !empresaLike) return false

        // Obtener datos para desnormalizar en el match
        val trabajadorDoc = db.collection("trabajadores").document(trabajadorId).get().await()
        val empresaDoc = db.collection("empresas").document(empresaId).get().await()
        val ofertaDoc = db.collection("empresas").document(empresaId)
            .collection("ofertas").document(ofertaId).get().await()

        db.collection("matches").document(matchId).set(
            mapOf(
                "trabajadorId" to trabajadorId,
                "empresaId" to empresaId,
                "ofertaId" to ofertaId,
                "nombreTrabajador" to (trabajadorDoc.getString("nombre") ?: ""),
                "nombreEmpresa" to (empresaDoc.getString("nombre") ?: ""),
                "puesto" to (ofertaDoc.getString("puesto") ?: ""),
                "timestamp" to System.currentTimeMillis()
            )
        ).await()

        return true
    }
}
