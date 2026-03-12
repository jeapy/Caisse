package com.jpz.macaisse.app.ui.common.factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.jpz.macaisse.app.data.repository.ArticleRepository
import com.jpz.macaisse.app.data.repository.ProduitRepository
import com.jpz.macaisse.app.ui.produit.ProduitFormViewModel

class ProduitFormViewModelFactory(
    private val produitRepository: ProduitRepository,
    private val articleRepository: ArticleRepository,
    private val produitId: Long
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProduitFormViewModel::class.java)) {
            return ProduitFormViewModel(
                produitRepository,
                articleRepository,
                produitId
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}