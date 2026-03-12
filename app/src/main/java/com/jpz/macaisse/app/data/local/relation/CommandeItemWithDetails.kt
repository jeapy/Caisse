package com.jpz.macaisse.app.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.jpz.macaisse.app.data.local.entities.CommandeItem
import com.jpz.macaisse.app.data.local.entities.Produit

data class CommandeItemWithDetails(
    @Embedded val commandeItem: CommandeItem,
    @Relation(
        entity = Produit::class,
        parentColumn = "produitId",
        entityColumn = "id"
    )
    val produit: ProduitWithArticle
)