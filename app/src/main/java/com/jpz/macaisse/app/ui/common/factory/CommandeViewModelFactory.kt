package com.jpz.macaisse.app.ui.common.factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.jpz.macaisse.app.data.repository.CommandeRepository
import com.jpz.macaisse.app.ui.commande.CommandeViewModel
import com.jpz.macaisse.app.ui.facture.FactureViewModel


class CommandeViewModelFactory (
    private val repository: CommandeRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(CommandeViewModel::class.java)
            ) {
            return CommandeViewModel(repository) as T
        }

        if ( modelClass.isAssignableFrom(FactureViewModel::class.java)
        ) {
            return FactureViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}