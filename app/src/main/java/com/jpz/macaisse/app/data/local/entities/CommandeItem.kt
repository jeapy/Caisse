package com.jpz.macaisse.app.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "commande_items",
    foreignKeys = [
        ForeignKey(
            entity = Commande::class,
            parentColumns = ["id"],
            childColumns = ["commandeId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Produit::class,
            parentColumns = ["id"],
            childColumns = ["produitId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("commandeId"), Index("produitId")]
)
data class CommandeItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val commandeId: Long,
    val produitId: Long,
    val quantite: Int
)