package com.jpz.macaisse.app.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.jpz.macaisse.app.data.local.entities.Commande
import com.jpz.macaisse.app.data.local.entities.CommandeItem

data class CommandeWithItems(
    @Embedded val commande: Commande,
    @Relation(
        parentColumn = "id",
        entityColumn = "commandeId"
    )
    val items: List<CommandeItem>
)
