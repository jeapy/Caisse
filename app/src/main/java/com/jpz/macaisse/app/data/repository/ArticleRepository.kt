package com.jpz.macaisse.app.data.repository


import com.jpz.macaisse.app.data.local.dao.ArticleDao
import com.jpz.macaisse.app.data.local.entities.Article
import com.jpz.macaisse.app.domain.exceptions.*
import com.jpz.macaisse.app.domain.model.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import android.database.sqlite.SQLiteConstraintException


class ArticleRepository(private val articleDao: ArticleDao) {


    fun getAllArticles(): Flow<Result<List<Article>>> = flow {
        emit(Result.Loading)
        try {
            articleDao.getAllArticles().collect { articles ->
                emit(Result.Success(articles))
            }
        } catch (e: Exception) {
            emit(Result.Error(DatabaseException("Erreur lors de la récupération des articles", e)))
        }
    }.flowOn(Dispatchers.IO)

    /**
     * Récupère un article par son ID
     */
    suspend fun getArticleById(id: Long): Result<Article> = withContext(Dispatchers.IO) {
        try {
            val article = articleDao.getArticleById(id)
            if (article != null) {
                Result.Success(article)
            } else {
                Result.Error(NotFoundException("Article avec ID $id non trouvé"))
            }
        } catch (e: Exception) {
            Result.Error(DatabaseException("Erreur lors de la récupération de l'article", e))
        }
    }

    /**
     * Insère un article avec validation
     */
    suspend fun insertArticle(article: Article): Result<Long> = withContext(Dispatchers.IO) {
        try {
            // Validation
            validateArticle(article)

            // Vérifier les doublons
            if (isDuplicate(article.designation)) {
                return@withContext Result.Error(
                    DuplicateException("Un article avec cette désignation existe déjà")
                )
            }

            // Insertion
            val id = articleDao.insert(article)
            Result.Success(id)

        } catch (e: ValidationException) {
            Result.Error(e)
        } catch (e: DuplicateException) {
            Result.Error(e)
        } catch (e: SQLiteConstraintException) {
            Result.Error(DatabaseException("Violation de contrainte d'intégrité", e))
        } catch (e: Exception) {
            Result.Error(DatabaseException("Erreur lors de l'insertion de l'article", e))
        }
    }

    /**
     * Met à jour un article
     */
    suspend fun updateArticle(article: Article): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // Validation
            validateArticle(article)

            // Vérifier que l'article existe
            val exists = articleDao.getArticleById(article.id) != null
            if (!exists) {
                return@withContext Result.Error(
                    NotFoundException("Article avec ID ${article.id} non trouvé")
                )
            }

            // Mise à jour
            articleDao.update(article)
            Result.Success(Unit)

        } catch (e: ValidationException) {
            Result.Error(e)
        } catch (e: NotFoundException) {
            Result.Error(e)
        } catch (e: Exception) {
            Result.Error(DatabaseException("Erreur lors de la mise à jour de l'article", e))
        }
    }

    /**
     * Supprime un article
     */
    suspend fun deleteArticle(article: Article): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // Vérifier si l'article est utilisé par des produits
            if (isArticleUsed(article.id)) {
                return@withContext Result.Error(
                    ForeignKeyException("Impossible de supprimer : l'article est utilisé par des produits")
                )
            }

            articleDao.delete(article)
            Result.Success(Unit)

        } catch (e: ForeignKeyException) {
            Result.Error(e)
        } catch (e: SQLiteConstraintException) {
            Result.Error(ForeignKeyException("Impossible de supprimer : l'article est lié à d'autres données"))
        } catch (e: Exception) {
            Result.Error(DatabaseException("Erreur lors de la suppression de l'article", e))
        }
    }

    /**
     * Recherche des articles par désignation
     */
    fun searchArticles(query: String): Flow<Result<List<Article>>> = flow {
        emit(Result.Loading)
        try {
            articleDao.searchArticles("%$query%").collect { articles ->
                emit(Result.Success(articles))
            }
        } catch (e: Exception) {
            emit(Result.Error(DatabaseException("Erreur lors de la recherche", e)))
        }
    }.flowOn(Dispatchers.IO)

    /**
     * Récupère le nombre total d'articles
     */
    suspend fun getCount(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val count = articleDao.getCount()
            Result.Success(count)
        } catch (e: Exception) {
            Result.Error(DatabaseException("Erreur lors du comptage des articles", e))
        }
    }

    // ============================================
    // Méthodes privées de validation
    // ============================================

    private fun validateArticle(article: Article) {
        when {
            article.designation.isBlank() ->
                throw ValidationException("La désignation ne peut pas être vide")
            article.designation.length < 3 ->
                throw ValidationException("La désignation doit contenir au moins 3 caractères")
            article.designation.length > 100 ->
                throw ValidationException("La désignation ne peut pas dépasser 100 caractères")
        }
    }

    private suspend fun isDuplicate(designation: String): Boolean {
        return articleDao.findByDesignation(designation) != null
    }

    private suspend fun isArticleUsed(articleId: Long): Boolean {
        return articleDao.getProduitsCount(articleId) > 0
    }

}