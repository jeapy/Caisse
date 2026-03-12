package com.jpz.macaisse.app.ui.article


import com.jpz.macaisse.app.domain.model.Result
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jpz.macaisse.app.data.local.entities.Article
import com.jpz.macaisse.app.data.repository.ArticleRepository
import com.jpz.macaisse.app.ui.common.utils.FormState
import com.jpz.macaisse.app.ui.common.utils.NavigationEvent

import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ArticleFormViewModel(
    private val repository: ArticleRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val articleId: Long = savedStateHandle["articleId"] ?: 0L

    // Mode édition ou création
    val isEditMode: Boolean = articleId != 0L

    // État du formulaire
    private val _formState = MutableStateFlow<FormState>(FormState.Idle)
    val formState: StateFlow<FormState> = _formState.asStateFlow()

    // Champs du formulaire
    private val _designation = MutableStateFlow("")
    val designation: StateFlow<String> = _designation.asStateFlow()

    // Erreurs de validation
    private val _designationError = MutableStateFlow<String?>(null)
    val designationError: StateFlow<String?> = _designationError.asStateFlow()

    // Le formulaire est-il valide ?
    val isFormValid: StateFlow<Boolean> = combine(
        designation,
        designationError
    ) { des, error ->
        des.isNotBlank() && error == null
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    // Événement de navigation
    private val _navigationEvent = MutableSharedFlow<NavigationEvent>()
    val navigationEvent: SharedFlow<NavigationEvent> = _navigationEvent.asSharedFlow()


    init {
        if (isEditMode) {
            loadArticle()
        } else {
            _formState.value = FormState.Ready
        }
    }

    private fun loadArticle() {
        viewModelScope.launch {
            _formState.value = FormState.Loading

            when (val result = repository.getArticleById(articleId)) {
                is Result.Success -> {
                    _designation.value = result.data.designation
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

    fun onDesignationChanged(value: String) {
        _designation.value = value
        validateDesignation(value)
    }

    private fun validateDesignation(value: String) {
        _designationError.value = when {
            value.isBlank() -> "La désignation est obligatoire"
            value.length < 3 -> "La désignation doit contenir au moins 3 caractères"
            value.length > 100 -> "La désignation ne peut pas dépasser 100 caractères"
            else -> null
        }
    }


    fun saveArticle() {
        // Validation côté client
        validateDesignation(_designation.value)

        if (!isFormValid.value) {
            return
        }
        viewModelScope.launch {
            _formState.value = FormState.Saving

            val result = if (isEditMode) {
                repository.updateArticle(
                    Article(id = articleId, designation = _designation.value)
                )

            } else {
                repository.insertArticle(
                    Article(designation = _designation.value)
                )
            }

            when (result) {
                is Result.Success -> {
                    _formState.value = FormState.Saved(
                        if (isEditMode) "Article modifié avec succès"
                        else "Article créé avec succès"
                    )
                    _navigationEvent.emit(NavigationEvent.NavigateBack)
                }
                is Result.Error -> {
                    // Analyser le type d'erreur pour afficher le bon message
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
     * Efface le formulaire
     */
    fun clearForm() {
        _designation.value = ""
        _designationError.value = null
    }
}



