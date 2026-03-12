package com.jpz.macaisse.app.ui.facture

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jpz.macaisse.app.data.local.entities.Commande
import com.jpz.macaisse.app.data.repository.CommandeRepository
import com.jpz.macaisse.app.domain.model.Result
import com.jpz.macaisse.app.ui.common.utils.OperationState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FactureViewModel ( private val repository: CommandeRepository
) : ViewModel() {

    // État des articles
    private val _commandesState = MutableStateFlow<Result<List<Commande>>>(Result.Loading)
    val commandesState: StateFlow<Result<List<Commande>>> = _commandesState.asStateFlow()


    init {
        loadCommandes()
    }

    /**
     * Charge tous les articles
     */
    fun loadCommandes() {
        viewModelScope.launch {
            repository.getAllCommandes()
                .collect { result ->
                    _commandesState.value = result
                }
        }
    }

}