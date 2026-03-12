package com.jpz.macaisse.app.ui.common.adapters

data class ProduitSpinnerItem(
    val id: Long,
    val display: String
) {
    override fun toString() = display
}
