package com.jpz.macaisse.app.ui.common.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup

import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jpz.macaisse.app.ui.commande.CommandeItemUI

import com.jpz.macaisse.databinding.ItemFactureItemBinding


class FactureItemsAdapter () : ListAdapter<CommandeItemUI, FactureItemsAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFactureItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemFactureItemBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private var currentItem: CommandeItemUI? = null


        @SuppressLint("SetTextI18n")
        fun bind(item: CommandeItemUI) {
            currentItem = item

            binding.apply {
                tvProduitName.text = item.produitName
                tvPrixUnitaire.text = "${item.prixUnitaire} F"
                tvQte.text = item.quantite.toString()


                tvSousTotal.text =  "${item.sousTotal} F"
            }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<CommandeItemUI>() {
        override fun areItemsTheSame(oldItem: CommandeItemUI, newItem: CommandeItemUI): Boolean {
            return oldItem.tempId == newItem.tempId
        }

        override fun areContentsTheSame(oldItem: CommandeItemUI, newItem: CommandeItemUI): Boolean {
            return oldItem == newItem
        }
    }

}