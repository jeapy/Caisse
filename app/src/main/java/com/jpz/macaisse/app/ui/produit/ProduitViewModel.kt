package com.jpz.macaisse.app.ui.produit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jpz.macaisse.app.data.local.entities.Article
import com.jpz.macaisse.app.data.local.entities.Produit
import com.jpz.macaisse.app.data.local.relation.ProduitWithArticle
import com.jpz.macaisse.app.data.repository.ArticleRepository
import com.jpz.macaisse.app.data.repository.ProduitRepository
import com.jpz.macaisse.app.domain.model.Result
import com.jpz.macaisse.app.ui.common.utils.OperationState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProduitViewModel ( private val repository: ProduitRepository
) : ViewModel() {


    // État des articles
    private val _produitsState = MutableStateFlow<Result<List<ProduitWithArticle>>>(Result.Loading)
    val articlesState: StateFlow<Result<List<ProduitWithArticle>>> = _produitsState.asStateFlow()

    // État de l'opération en cours (ajout, modification, suppression)
    private val _operationState = MutableStateFlow<OperationState>(OperationState.Idle)
    val operationState: StateFlow<OperationState> = _operationState.asStateFlow()

    init {
        loadProduits()
    }

    /**
     * Charge tous les articles
     */
    fun loadProduits() {
        viewModelScope.launch {
            repository.getAllProduitsWithArticle()
                .collect { result ->
                    _produitsState.value = result
                }
        }
    }

    /**
     * Supprime un article
     */
    fun deleteProduit(produit: Produit) {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading

            when (val result = repository.deleteProduit(produit)) {
                is Result.Success -> {
                    _operationState.value = OperationState.Success("Produit supprimé avec succès")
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

