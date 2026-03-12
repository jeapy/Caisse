package com.jpz.macaisse.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.jpz.macaisse.app.data.local.entities.Commande
import com.jpz.macaisse.app.data.local.relation.CommandeItemWithDetails
import com.jpz.macaisse.app.data.local.relation.CommandeWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface CommandeDao {

    @Query("SELECT * FROM commandes ORDER BY dateCreation DESC")
    fun getAllCommandes(): Flow<List<Commande>>

    @Query("SELECT * FROM commandes WHERE id = :id")
    suspend fun getCommandeById(id: Long): Commande?

    @Query("SELECT COUNT(*) FROM commandes")
    suspend fun getCount(): Int

    @Insert
    suspend fun insert(commande: Commande): Long

    @Update
    suspend fun update(commande: Commande)

    @Query("UPDATE commandes SET designation = :designation WHERE id = :commandeId")
    suspend fun updateDesignation(commandeId: Long,designation: String)

    @Delete
    suspend fun delete(commande: Commande)

    @Query("DELETE FROM commandes WHERE dateCreation < :timestamp")
    suspend fun deleteBeforeDate(timestamp: Long): Int

    @Transaction
    @Query("SELECT * FROM commandes WHERE id = :commandeId")
    suspend fun getCommandeWithItems(commandeId: Long): CommandeWithItems?

    @Transaction
    @Query("SELECT * FROM commande_items WHERE commandeId = :commandeId")
    suspend fun getCommandeWithFullDetails(commandeId: Long): CommandeItemWithDetails?

    @Query("""
        SELECT * FROM commandes 
        WHERE dateCreation BETWEEN :startDate AND :endDate 
        ORDER BY dateCreation DESC
    """)
    fun getCommandesBetweenDates(startDate: Long, endDate: Long): Flow<List<Commande>>

}