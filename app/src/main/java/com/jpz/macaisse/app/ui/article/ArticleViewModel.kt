package com.jpz.macaisse.app.ui.article

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jpz.macaisse.app.data.local.entities.Article
import com.jpz.macaisse.app.data.repository.ArticleRepository
import com.jpz.macaisse.app.domain.model.Result
import com.jpz.macaisse.app.ui.common.utils.OperationState
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ArticleViewModel(
    private val repository: ArticleRepository
) : ViewModel() {

    // État des articles
    private val _articlesState = MutableStateFlow<Result<List<Article>>>(Result.Loading)
    val articlesState: StateFlow<Result<List<Article>>> = _articlesState.asStateFlow()

    // État de l'opération en cours (ajout, modification, suppression)
    private val _operationState = MutableStateFlow<OperationState>(OperationState.Idle)
    val operationState: StateFlow<OperationState> = _operationState.asStateFlow()

    init {
        loadArticles()
    }

    /**
     * Charge tous les articles
     */
    fun loadArticles() {
        viewModelScope.launch {
            repository.getAllArticles()
                .collect { result ->
                    _articlesState.value = result
                }
        }
    }

    /**
     * Supprime un article
     */
    fun deleteArticle(article: Article) {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading

            when (val result = repository.deleteArticle(article)) {
                is Result.Success -> {
                    _operationState.value = OperationState.Success("Article supprimé avec succès")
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
     * Recherche des articles
     */
    fun searchArticles(query: String) {
        viewModelScope.launch {
            if (query.isBlank()) {
                loadArticles()
            } else {
                repository.searchArticles(query)
                    .collect { result ->
                        _articlesState.value = result
                    }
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

