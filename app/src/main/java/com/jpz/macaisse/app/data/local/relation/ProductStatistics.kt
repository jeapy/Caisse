package com.jpz.macaisse.app.data.local.relation

import androidx.room.ColumnInfo

data class ProductStatistics( val id: Long,
                              val designation: String,
                              @ColumnInfo(name = "total_quantite") val totalQuantite: Int,
                              @ColumnInfo(name = "commande_count") val commandeCount: Int
)
