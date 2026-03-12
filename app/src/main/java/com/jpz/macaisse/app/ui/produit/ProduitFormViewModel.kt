package com.jpz.macaisse.app.ui.produit

import com.jpz.macaisse.app.domain.model.Result
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jpz.macaisse.app.data.local.entities.Article
import com.jpz.macaisse.app.data.local.entities.Produit
import com.jpz.macaisse.app.data.repository.ArticleRepository
import com.jpz.macaisse.app.data.repository.ProduitRepository
import com.jpz.macaisse.app.ui.common.utils.FormState
import com.jpz.macaisse.app.ui.common.utils.NavigationEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProduitFormViewModel(
    private val produitRepository: ProduitRepository,
    private val articleRepository: ArticleRepository,
    private val produitId: Long
) : ViewModel() {

    // ============================================
    // États du formulaire
    // ============================================

    val isEditMode: Boolean = produitId != 0L

    private val _formState = MutableStateFlow<FormState>(FormState.Idle)
    val formState: StateFlow<FormState> = _formState.asStateFlow()

    // Liste des articles pour le Spinner
    private val _articles = MutableStateFlow<List<Article>>(emptyList())
    val articles: StateFlow<List<Article>> = _articles.asStateFlow()

    // Article sélectionné
    private val _selectedArticleId = MutableStateFlow<Long?>(null)
    val selectedArticleId: StateFlow<Long?> = _selectedArticleId.asStateFlow()

    // Prix
    private val _prix = MutableStateFlow("")
    val prix: StateFlow<String> = _prix.asStateFlow()

    private val _capacity = MutableStateFlow("")
    val capacity: StateFlow<String> = _capacity.asStateFlow()


    // Erreurs de validation
    private val _articleError = MutableStateFlow<String?>(null)
    val articleError: StateFlow<String?> = _articleError.asStateFlow()

    private val _prixError = MutableStateFlow<String?>(null)
    val prixError: StateFlow<String?> = _prixError.asStateFlow()

    // Formulaire valide
    val isFormValid: StateFlow<Boolean> = combine(
        selectedArticleId,
        prix,
        articleError,
        prixError
    ) { articleId, prixStr, articleErr, prixErr ->
        articleId != null &&
                prixStr.isNotBlank() &&
                articleErr == null &&
                prixErr == null
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    // Événement de navigation
    private val _navigationEvent = MutableSharedFlow<NavigationEvent>()
    val navigationEvent: SharedFlow<NavigationEvent> = _navigationEvent.asSharedFlow()

    init {
        loadArticles()
        if (isEditMode) {
            loadProduit()
        } else {
            _formState.value = FormState.Ready
        }
    }

    // ============================================
    // Actions
    // ============================================

    /**
     * Charge la liste des articles
     */
    private fun loadArticles() {
        viewModelScope.launch {
            articleRepository.getAllArticles().collect { result ->
                when (result) {
                    is Result.Success -> {
                        _articles.value = result.data
                    }
                    is Result.Error -> {
                        // Gérer l'erreur si nécessaire
                    }
                    is Result.Loading -> { /* Ignoré */ }
                }
            }
        }
    }

    /**
     * Charge le produit à modifier
     */
    private fun loadProduit() {
        viewModelScope.launch {
            _formState.value = FormState.Loading

            when (val result = produitRepository.getProduitById(produitId)) {
                is Result.Success -> {
                    _selectedArticleId.value = result.data.articleId
                    _prix.value = result.data.prix.toString()
                    _capacity.value = result.data.capacity
                    _formState.value = FormState.Ready
                }
                is Result.Error -> {
                    _formState.value = FormState.Error(
                        result.exception.message ?: "Erreur de chargement"
                    )
                }
                is Result.Loading -> { /* Ignoré */ }
            }
        }
    }

    /**
     * Article sélectionné dans le Spinner
     */
    fun onArticleSelected(articleId: Long?) {
        _selectedArticleId.value = articleId
        validateArticle(articleId)
    }

    /**
     * Prix modifié
     */
    fun onPrixChanged(value: String) {
        // Permettre uniquement les nombres décimaux
        val filtered = value.filter { it.isDigit() || it == '.' }

        // Éviter plusieurs points
        val dotCount = filtered.count { it == '.' }
        if (dotCount <= 1) {
            _prix.value = filtered
            validatePrix(filtered)
        }
    }

    fun onCapacityChanged(value: String) {
        _capacity.value = value
    }


    /**
     * Valide l'article
     */
    private fun validateArticle(articleId: Long?) {
        _articleError.value = when {
            articleId == null -> "Veuillez sélectionner un article"
            else -> null
        }
    }

    /**
     * Valide le prix
     */
    private fun validatePrix(value: String) {
        _prixError.value = when {
            value.isBlank() -> "Le prix est obligatoire"
            value.toDoubleOrNull() == null -> "Prix invalide"
            value.toDouble() < 0 -> "Le prix ne peut pas être négatif"
            value.toDouble() > 1_000_000 -> "Le prix ne peut pas dépasser 1 000 000"
            value.toDouble() == 0.0 -> "Le prix doit être supérieur à 0"
            else -> null
        }
    }

    /**
     * Enregistre le produit
     */
    fun saveProduit() {
        // Validation finale
        validateArticle(_selectedArticleId.value)
        validatePrix(_prix.value)

        if (!isFormValid.value) {
            return
        }

        viewModelScope.launch {
            _formState.value = FormState.Saving

            val articleId = _selectedArticleId.value!!
            val prix = _prix.value.toDouble()
            val capability = _capacity.value

            val result = if (isEditMode) {
                produitRepository.updateProduit(
                    Produit(id = produitId, articleId = articleId,capacity = capability, prix = prix)
                )
            } else {
                produitRepository.insertProduit(
                    Produit(articleId = articleId,capacity = capability, prix = prix)
                )
            }

            when (result) {
                is Result.Success -> {
                    _formState.value = FormState.Saved(
                        if (isEditMode) "Produit modifié avec succès"
                        else "Produit créé avec succès"
                    )
                    _navigationEvent.emit(NavigationEvent.NavigateBack)
                }
                is Result.Error -> {
                    _formState.value = FormState.Error(
                        result.exception.message ?: "Erreur lors de l'enregistrement"
                    )
                }
                is Result.Loading -> { /* Ignoré */ }
            }
        }
    }

    /**
     * Réinitialise l'état d'erreur
     */
    fun resetErrorState() {
        if (_formState.value is FormState.Error) {
            _formState.value = FormState.Ready
        }
    }

    /**
     * Obtient le nom de l'article sélectionné
     */
    fun getSelectedArticleName(): String? {
        val id = _selectedArticleId.value ?: return null
        return _articles.value.find { it.id == id }?.designation
    }
}