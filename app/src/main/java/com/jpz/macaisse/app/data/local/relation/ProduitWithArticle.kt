package com.jpz.macaisse.app.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.jpz.macaisse.app.data.local.entities.Article
import com.jpz.macaisse.app.data.local.entities.Produit

data class ProduitWithArticle(
    @Embedded val produit: Produit,
    @Relation(parentColumn = "articleId", entityColumn = "id")
    val article: Article
)