package com.jpz.macaisse.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

import com.jpz.macaisse.app.data.local.entities.CommandeItem
import com.jpz.macaisse.app.data.local.relation.ProductStatistics
import kotlinx.coroutines.flow.Flow


@Dao
interface CommandeItemDao {

    @Insert
    suspend fun insert(commandeItem: CommandeItem): Long

    @Update
    suspend fun update(commandeItem: CommandeItem)

    @Delete
    suspend fun delete(commandeItem: CommandeItem)

    /**
     * Incrémente la quantité
     */
    @Query("UPDATE commande_items SET quantite = quantite + :increment WHERE id = :itemId")
    suspend fun incrementQuantite(itemId: Long, increment: Int = 1)

    @Query("UPDATE commande_items SET quantite = quantite - :increment WHERE id = :itemId")
    suspend fun decrementQuantite(itemId: Long, increment: Int = 1)


    @Query("SELECT EXISTS(SELECT 1 FROM commande_items WHERE commandeId = :commandeId AND produitId = :produitId)")
    suspend fun existsInCommande(commandeId: Long, produitId: Long): Boolean

    @Query("""
        SELECT SUM(ci.quantite * p.prix)
        FROM commande_items ci
        INNER JOIN produits p ON ci.produitId = p.id
        WHERE ci.commandeId = :commandeId
    """)
    suspend fun calculateCommandeTotal(commandeId: Long): Double?


    @Query("""
        SELECT 
            p.id,
            a.designation,
            SUM(ci.quantite) as total_quantite,
            COUNT(DISTINCT ci.commandeId) as commande_count
        FROM commande_items ci
        INNER JOIN produits p ON ci.produitId = p.id
        INNER JOIN articles a ON p.articleId = a.id
        GROUP BY p.id
        ORDER BY total_quantite DESC
        LIMIT :limit
    """)
    fun getMostOrderedProducts(limit: Int): Flow<List<ProductStatistics>>

}