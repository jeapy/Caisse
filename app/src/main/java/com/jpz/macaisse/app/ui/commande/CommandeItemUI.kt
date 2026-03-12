package com.jpz.macaisse.app.ui.commande

data class CommandeItemUI(
    val tempId: String,
    val id: Long,
    val produitId: Long,
    val produitName: String,
    val prixUnitaire: Double,
    val quantite: Int,
    val sousTotal: Double
)
