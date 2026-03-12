package com.jpz.macaisse.app.ui.common.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jpz.macaisse.app.data.local.entities.Commande
import com.jpz.macaisse.databinding.ItemCommandeBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class CommandeAdapter(private val onEditClick: (Commande) -> Unit,
                      private val onDeleteClick: (Commande) -> Unit
) : ListAdapter<Commande, CommandeAdapter.CommandeViewHolder>(CommandeDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommandeViewHolder {
        val binding = ItemCommandeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CommandeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CommandeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CommandeViewHolder(
        private val binding: ItemCommandeBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun bind(commande: Commande) {
            binding.apply {
                tvDesignation.text = commande.designation
                tvReference.text = commande.reference
                tvDateHeure.text = commande.dateCreation.convertMillisToDateTime()

                btnEdit.setOnClickListener { onEditClick(commande) }
                btnDelete.setOnClickListener { onDeleteClick(commande) }

                root.setOnClickListener { onEditClick( commande) }
            }
        }
    }

    private class CommandeDiffCallback : DiffUtil.ItemCallback<Commande>() {
        override fun areItemsTheSame(oldItem: Commande, newItem: Commande): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Commande, newItem: Commande): Boolean {
            return oldItem == newItem
        }
    }

    fun Long.convertMillisToDateTime(): String {
        val formatter = SimpleDateFormat("dd MMM yyyy H:mm:ss", Locale.FRENCH)
        return formatter.format(this)
    }

}