package com.jpz.macaisse.app.ui.produit

data class ArticleSpinnerItem(
    val id: Long,
    val designation: String
) {
    override fun toString(): String = designation
}
