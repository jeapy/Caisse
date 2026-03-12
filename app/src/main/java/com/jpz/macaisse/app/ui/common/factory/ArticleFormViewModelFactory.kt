package com.jpz.macaisse.app.ui.common.factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.jpz.macaisse.app.data.repository.ArticleRepository
import com.jpz.macaisse.app.ui.article.ArticleFormViewModel

class ArticleFormViewModelFactory(
    private val repository: ArticleRepository,
    private val articleId: Long
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>,
        extras: CreationExtras
    ): T {
        if (modelClass.isAssignableFrom(ArticleFormViewModel::class.java)) {
            // Créer le SavedStateHandle depuis les extras
            val savedStateHandle = extras.createSavedStateHandle()
            return ArticleFormViewModel(repository, savedStateHandle) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}