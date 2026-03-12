package com.jpz.macaisse.app.ui.commande

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jpz.macaisse.app.data.local.entities.Commande
import com.jpz.macaisse.app.data.local.entities.Produit
import com.jpz.macaisse.app.data.local.relation.CommandeWithItems
import com.jpz.macaisse.app.data.local.relation.ProduitWithArticle
import com.jpz.macaisse.app.data.repository.CommandeRepository
import com.jpz.macaisse.app.domain.model.Result
import com.jpz.macaisse.app.ui.common.utils.OperationState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class CommandeViewModel ( private val repository: CommandeRepository
) : ViewModel() {

    // État des articles
    private val _commandesState = MutableStateFlow<Result<List<Commande>>>(Result.Loading)
    val commandesState: StateFlow<Result<List<Commande>>> = _commandesState.asStateFlow()

    // État de l'opération en cours (ajout, modification, suppression)
    private val _operationState = MutableStateFlow<OperationState>(OperationState.Idle)
    val operationState: StateFlow<OperationState> = _operationState.asStateFlow()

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

    /**
     * Supprime un article
     */
    fun deleteCommande(commande: Commande) {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading

            when (val result = repository.deleteCommande(commande)) {
                is Result.Success -> {
                    _operationState.value = OperationState.Success("Commande supprimé avec succès")
                }
                is Result.Error -> {
                    _operationState.value = OperationState.Error(
                        result.exception.message ?: "Erreur lors de la suppression"
                    )
                }
                is Result.Loading -> { /* Ignoré */ }
            }
        }
    }


    /**
     * Réinitialise l'état de l'opération
     */
    fun resetOperationState() {
        _operationState.value = OperationState.Idle
    }
}