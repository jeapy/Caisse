package com.jpz.macaisse.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.jpz.macaisse.app.data.local.entities.Produit
import com.jpz.macaisse.app.data.local.relation.ProduitWithArticle
import kotlinx.coroutines.flow.Flow

@Dao
interface ProduitDao {

    @Query("SELECT COUNT(*) FROM produits")
    suspend fun getCount(): Int

    @Query("SELECT * FROM produits ORDER BY id DESC")
    fun getAllProduits(): Flow<List<Produit>>

    @Query("SELECT * FROM produits WHERE id = :id")
    suspend fun getProduitById(id: Long): Produit?


    @Transaction
    @Query("SELECT * FROM produits ORDER BY id DESC")
    fun getAllProduitsWithArticle(): Flow<List<ProduitWithArticle>>


    @Transaction
    @Query("SELECT * FROM produits WHERE id = :id")
    suspend fun getProduitWithArticle(id: Long): ProduitWithArticle?

    @Query("SELECT COUNT(*) FROM commande_items WHERE produitId = :produitId")
    suspend fun getCommandeItemsCount(produitId: Long): Int

    @Insert
    suspend fun insert(produit: Produit): Long

    @Update
    suspend fun update(produit: Produit)

    @Delete
    suspend fun delete(produit: Produit)
}