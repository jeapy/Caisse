package com.jpz.macaisse.app.ui.common.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jpz.macaisse.app.ui.commande.CommandeItemUI
import com.jpz.macaisse.databinding.ItemCommandeItemBinding
import java.text.NumberFormat
import java.util.Locale

class CommandeItemsAdapter (
    private val onQuantiteChanged: (CommandeItemUI, Int) -> Unit,
    private val onDeleteClick: (CommandeItemUI) -> Unit
    ) : ListAdapter<CommandeItemUI, CommandeItemsAdapter.ViewHolder>(DiffCallback()) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemCommandeItemBinding.inflate(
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
            private val binding: ItemCommandeItemBinding
        ) : RecyclerView.ViewHolder(binding.root) {

            private var currentItem: CommandeItemUI? = null

            init {
                // Listener quantité
                binding.etQuantite.addTextChangedListener { text ->
                    val quantite = text.toString().toIntOrNull() ?: 0
                    currentItem?.let { item ->
                        if (quantite > 0 && quantite != item.quantite) {
                            onQuantiteChanged(item, quantite)
                        }
                    }
                }

                // Bouton supprimer
                binding.btnDelete.setOnClickListener {
                    currentItem?.let { onDeleteClick(it) }
                }
            }

            @SuppressLint("SetTextI18n")
            fun bind(item: CommandeItemUI) {
                currentItem = item

                binding.apply {
                    tvProduitName.text = item.produitName
                  //  tvReference.text = item.reference
                    tvPrixUnitaire.text = "${item.prixUnitaire} F"

                    // Mettre à jour la quantité si différente
                    if (etQuantite.text.toString().toIntOrNull() != item.quantite) {
                        etQuantite.setText(item.quantite.toString())
                    }

                 //   tvSousTotal.text = item.sousTotal.toFormattedPrice()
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

    fun Double.toFormattedPrice(): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale.getDefault())
        return formatter.format(this)
    }
}