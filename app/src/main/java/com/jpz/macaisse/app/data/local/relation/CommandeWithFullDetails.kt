package com.jpz.macaisse.app.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.jpz.macaisse.app.data.local.entities.Commande
import com.jpz.macaisse.app.data.local.entities.CommandeItem

data class CommandeWithFullDetails(
    @Embedded val commande: Commande,
    @Relation(
        entity = CommandeItem::class,
        parentColumn = "id",
        entityColumn = "commandeId"
    )
    val items: List<CommandeItemWithDetails>
)
