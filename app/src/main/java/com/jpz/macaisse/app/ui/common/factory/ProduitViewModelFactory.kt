package com.jpz.macaisse.app.ui.common.factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.jpz.macaisse.app.data.repository.ProduitRepository

import com.jpz.macaisse.app.ui.produit.ProduitViewModel

class ProduitViewModelFactory(
    private val repository: ProduitRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(ProduitViewModel::class.java)) {
            return ProduitViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
