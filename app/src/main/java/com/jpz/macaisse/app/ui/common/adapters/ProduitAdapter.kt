package com.jpz.macaisse.app.ui.common.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jpz.macaisse.app.data.local.entities.Produit
import com.jpz.macaisse.app.data.local.relation.ProduitWithArticle
import com.jpz.macaisse.databinding.ItemProduitBinding

class ProduitAdapter(private val onEditClick: (Produit) -> Unit,
                     private val onDeleteClick: (ProduitWithArticle) -> Unit
) : ListAdapter<ProduitWithArticle, ProduitAdapter.ProduitViewHolder>(ProduitDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProduitViewHolder {
        val binding = ItemProduitBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProduitViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProduitViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProduitViewHolder(
        private val binding: ItemProduitBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun bind(produit: ProduitWithArticle) {
            binding.apply {
                tvArticle.text = produit.article.designation +" "+produit.produit.capacity
                tvPrix.text = produit.produit.prix.toString() +" F"

                btnEdit.setOnClickListener { onEditClick(produit.produit) }
                btnDelete.setOnClickListener { onDeleteClick( produit) }

                root.setOnClickListener { onEditClick( produit.produit) }
            }
        }
    }

    private class ProduitDiffCallback : DiffUtil.ItemCallback<ProduitWithArticle>() {
        override fun areItemsTheSame(oldItem: ProduitWithArticle, newItem: ProduitWithArticle): Boolean {
            return oldItem.produit.id == newItem.produit.id
        }

        override fun areContentsTheSame(oldItem: ProduitWithArticle, newItem: ProduitWithArticle): Boolean {
            return oldItem == newItem
        }
    }
}