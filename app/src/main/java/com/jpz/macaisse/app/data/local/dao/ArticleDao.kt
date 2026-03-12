package com.jpz.macaisse.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.jpz.macaisse.app.data.local.entities.Article
import com.jpz.macaisse.app.data.local.entities.Commande
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {

    @Query("SELECT * FROM articles ORDER BY designation DESC")
    fun getAllArticles(): Flow<List<Article>>

    @Query("SELECT * FROM articles WHERE id = :id")
    suspend fun getArticleById(id: Long): Article?

    @Query("SELECT * FROM articles WHERE designation = :designation")
    suspend fun findByDesignation(designation: String): Article?

    @Query("SELECT * FROM articles WHERE designation LIKE :query COLLATE NOCASE ORDER BY designation ASC")
     fun searchArticles(query: String): Flow<List<Article>>

    @Query("SELECT COUNT(*) FROM articles")
    suspend fun getCount(): Int

    @Query("SELECT COUNT(*) FROM produits WHERE articleId = :articleId")
    suspend fun getProduitsCount(articleId: Long): Int

    @Insert
    suspend fun insert(article: Article): Long

    @Update
    suspend fun update(article: Article)

    @Delete
    suspend fun delete(article: Article)
}