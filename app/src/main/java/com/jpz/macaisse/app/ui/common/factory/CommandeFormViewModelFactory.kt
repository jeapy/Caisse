package com.jpz.macaisse.app.ui.common.factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.jpz.macaisse.app.data.repository.CommandeRepository
import com.jpz.macaisse.app.data.repository.ProduitRepository
import com.jpz.macaisse.app.ui.commande.CommandeFormViewModel
import com.jpz.macaisse.app.ui.facture.FactureDetailViewModel
import com.jpz.macaisse.app.ui.facture.FactureViewModel

class CommandeFormViewModelFactory (
    private val commandeRepository: CommandeRepository,
    private val produitRepository: ProduitRepository,
    private val commandeId: Long
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CommandeFormViewModel::class.java)) {
            return CommandeFormViewModel(
                commandeRepository,
                produitRepository,
                commandeId
            ) as T
        }
        if ( modelClass.isAssignableFrom(FactureDetailViewModel::class.java)
        ) {
            return FactureDetailViewModel(
                commandeRepository,
                produitRepository,
                commandeId
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}