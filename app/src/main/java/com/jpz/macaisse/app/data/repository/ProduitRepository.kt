package com.jpz.macaisse.app.data.repository

import com.jpz.macaisse.app.data.local.dao.ProduitDao
import com.jpz.macaisse.app.data.local.entities.Article
import com.jpz.macaisse.app.data.local.entities.Produit
import com.jpz.macaisse.app.domain.exceptions.DatabaseException
import com.jpz.macaisse.app.domain.exceptions.ForeignKeyException
import com.jpz.macaisse.app.domain.exceptions.NotFoundException
import com.jpz.macaisse.app.domain.exceptions.ValidationException
import com.jpz.macaisse.app.data.local.relation.ProduitWithArticle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import com.jpz.macaisse.app.domain.model.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class ProduitRepository(
    private val produitDao: ProduitDao,
    private val articleRepository: ArticleRepository
) {


    suspend fun getProduitById(id: Long): Result<Produit> = withContext(Dispatchers.IO) {
        try {
            val produit = produitDao.getProduitById(id)
            if (produit != null) {
                Result.Success(produit)
            } else {
                Result.Error(NotFoundException("PRoduit avec ID $id non trouvé"))
            }
        } catch (e: Exception) {
            Result.Error(DatabaseException("Erreur lors de la récupération du produit", e))
        }
    }
    /**
     * Récupère tous les produits avec leurs articles
     */
    fun getAllProduitsWithArticle(): Flow<Result<List<ProduitWithArticle>>> = flow {
        emit(Result.Loading)
        try {
            produitDao.getAllProduitsWithArticle().collect { produits ->
                emit(Result.Success(produits))
            }
        } catch (e: Exception) {
            emit(Result.Error(DatabaseException("Erreur lors de la récupération des produits", e)))
        }
    }.flowOn(Dispatchers.IO)

    /**
     * Insère un produit avec validation
     */
    suspend fun insertProduit(produit: Produit): Result<Long> = withContext(Dispatchers.IO) {
        try {
            // Validation
            validateProduit(produit)

            // Vérifier que l'article existe
            val articleResult = articleRepository.getArticleById(produit.articleId)
            if (articleResult is Result.Error) {
                return@withContext Result.Error(
                    ValidationException("L'article sélectionné n'existe pas")
                )
            }

            // Insertion
            val id = produitDao.insert(produit)
            Result.Success(id)

        } catch (e: ValidationException) {
            Result.Error(e)
        } catch (e: Exception) {
            Result.Error(DatabaseException("Erreur lors de l'insertion du produit", e))
        }
    }

    /**
     * Met à jour un produit
     */
    suspend fun updateProduit(produit: Produit): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            validateProduit(produit)

            val exists = produitDao.getProduitById(produit.id) != null
            if (!exists) {
                return@withContext Result.Error(
                    NotFoundException("Produit avec ID ${produit.id} non trouvé")
                )
            }

            produitDao.update(produit)
            Result.Success(Unit)

        } catch (e: ValidationException) {
            Result.Error(e)
        } catch (e: Exception) {
            Result.Error(DatabaseException("Erreur lors de la mise à jour du produit", e))
        }
    }

    /**
     * Supprime un produit
     */
    suspend fun deleteProduit(produit: Produit): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // Vérifier si le produit est utilisé dans des commandes
            if (isProduitUsed(produit.id)) {
                return@withContext Result.Error(
                    ForeignKeyException("Impossible de supprimer : le produit est utilisé dans des commandes")
                )
            }

            produitDao.delete(produit)
            Result.Success(Unit)

        } catch (e: ForeignKeyException) {
            Result.Error(e)
        } catch (e: Exception) {
            Result.Error(DatabaseException("Erreur lors de la suppression du produit", e))
        }
    }


    // ============================================
    // Validation
    // ============================================

    private fun validateProduit(produit: Produit) {
        when {
            produit.articleId <= 0 ->
                throw ValidationException("Un article doit être sélectionné")
            produit.prix < 0 ->
                throw ValidationException("Le prix ne peut pas être négatif")
            produit.prix > 1_000_000 ->
                throw ValidationException("Le prix ne peut pas dépasser 1 000 000")
        }
    }

    private suspend fun isProduitUsed(produitId: Long): Boolean {
        return produitDao.getCommandeItemsCount(produitId) > 0
    }
}
