package com.jpz.macaisse.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "commandes")
data class Commande(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val designation: String,
    val reference: String,
    val dateCreation: Long = System.currentTimeMillis()
)
