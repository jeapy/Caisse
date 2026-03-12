package com.jpz.macaisse.app.data.repository

import com.jpz.macaisse.app.data.local.dao.CommandeDao
import com.jpz.macaisse.app.data.local.dao.CommandeItemDao
import com.jpz.macaisse.app.data.local.entities.Commande
import com.jpz.macaisse.app.data.local.entities.CommandeItem
import com.jpz.macaisse.app.data.local.entities.Produit
import com.jpz.macaisse.app.domain.exceptions.DatabaseException
import com.jpz.macaisse.app.domain.exceptions.NotFoundException
import com.jpz.macaisse.app.domain.exceptions.ValidationException
import com.jpz.macaisse.app.data.local.relation.CommandeItemWithDetails
import com.jpz.macaisse.app.data.local.relation.CommandeWithItems
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import com.jpz.macaisse.app.domain.model.Result
import kotlinx.coroutines.flow.flowOn

class CommandeRepository(
    private val commandeDao: CommandeDao,
    private val commandeItemDao: CommandeItemDao
) {

    /**
     * Récupère toutes les commandes
     */
    fun getAllCommandes(): Flow<Result<List<Commande>>> = flow {
        emit(Result.Loading)
        try {
            commandeDao.getAllCommandes().collect { commandes ->
                emit(Result.Success(commandes))
            }
        } catch (e: Exception) {
            emit(Result.Error(DatabaseException("Erreur lors de la récupération des commandes", e)))
        }
    }.flowOn(Dispatchers.IO)

    /**
     * Récupère une commande avec ses items
     */

    /**
     * Récupère une commande avec ses items
     */
    suspend fun getCommandeWithItems(commandeId: Long): Result<CommandeWithItems> =
        withContext(Dispatchers.IO) {
            try {
                val commande = commandeDao.getCommandeWithItems(commandeId)
                if (commande != null) {
                    Result.Success(commande)
                } else {
                    Result.Error(NotFoundException("Commande avec ID $commandeId non trouvée"))
                }
            } catch (e: Exception) {
                Result.Error(DatabaseException("Erreur lors de la récupération de la commande", e))
            }
        }
  /*
    suspend fun getCommandeWithItems(commandeId: Long): Result<CommandeItemWithDetails> =
        withContext(Dispatchers.IO) {
            try {
                val commande = commandeDao.getCommandeWithFullDetails(commandeId)
                if (commande != null) {
                    Result.Success(commande)
                } else {
                    Result.Error(NotFoundException("Commande avec ID $commandeId non trouvée"))
                }
            } catch (e: Exception) {
                Result.Error(DatabaseException("Erreur lors de la récupération de la commande", e))
            }
        }
*/
    /**
     * Insère une commande
     */
    suspend fun insertCommande(commande: Commande): Result<Long> = withContext(Dispatchers.IO) {
        try {
            validateCommande(commande)

            val id = commandeDao.insert(commande)
            Result.Success(id)

        } catch (e: ValidationException) {
            Result.Error(e)
        } catch (e: Exception) {
            Result.Error(DatabaseException("Erreur lors de l'insertion de la commande", e))
        }
    }


    suspend fun updateCommande(commandeId: Long,designation: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            validateDesignation(designation)

            val exists = commandeDao.getCommandeById(commandeId) != null
            if (!exists) {
                return@withContext Result.Error(
                    NotFoundException("Commande avec ID $commandeId non trouvé")
                )
            }

            commandeDao.updateDesignation(commandeId,designation)
            Result.Success(Unit)

        } catch (e: ValidationException) {
            Result.Error(e)
        } catch (e: Exception) {
            Result.Error(DatabaseException("Erreur lors de la mise à jour du produit", e))
        }
    }


    /**
     * Supprime une commande (cascade sur les items)
     */
    suspend fun deleteCommande(commande: Commande): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            commandeDao.delete(commande)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(DatabaseException("Erreur lors de la suppression de la commande", e))
        }
    }

    /**
     * Ajoute un item à une commande
     */
    suspend fun addItemToCommande(item: CommandeItem): Result<Long> = withContext(Dispatchers.IO) {
        try {
            validateCommandeItem(item)

            // Vérifier que la commande existe
            val commandeExists = commandeDao.getCommandeById(item.commandeId) != null
            if (!commandeExists) {
                return@withContext Result.Error(
                    NotFoundException("Commande non trouvée")
                )
            }

            val id = commandeItemDao.insert(item)
            Result.Success(id)

        } catch (e: ValidationException) {
            Result.Error(e)
        } catch (e: Exception) {
            Result.Error(DatabaseException("Erreur lors de l'ajout de l'item", e))
        }
    }

    /**
     * Supprime un item de commande
     */
    suspend fun deleteCommandeItem(item: CommandeItem): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            commandeItemDao.delete(item)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(DatabaseException("Erreur lors de la suppression de l'item", e))
        }
    }

    // ============================================
    // Validation
    // ============================================

    private fun validateCommande(commande: Commande) {
        when {
            commande.designation.isBlank() ->
                throw ValidationException("La désignation ne peut pas être vide")
            commande.designation.length < 3 ->
                throw ValidationException("La désignation doit contenir au moins 3 caractères")
        }
    }

    private fun validateDesignation(designation: String) {
        when {
            designation.isBlank() ->
                throw ValidationException("La désignation ne peut pas être vide")
            designation.length < 3 ->
                throw ValidationException("La désignation doit contenir au moins 3 caractères")
        }
    }

    private fun validateCommandeItem(item: CommandeItem) {
        when {
            item.quantite <= 0 ->
                throw ValidationException("La quantité doit être supérieure à 0")
            item.quantite > 10000 ->
                throw ValidationException("La quantité ne peut pas dépasser 10 000")
        }
    }
}