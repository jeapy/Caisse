package com.jpz.macaisse.app.ui

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.jpz.macaisse.R
import com.jpz.macaisse.app.data.local.AppDatabase
import com.jpz.macaisse.databinding.FragmentHomeBinding
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupClickListeners()
        loadStatistics()
    }

    private fun setupClickListeners() {
        binding.cardArticles.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_articleList)
        }

        binding.cardProduits.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_produitList)
        }

        binding.cardCommandes.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_commandeList)
        }

        binding.cardFactures.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_factureList)
        }
    }

    @SuppressLint("SetTextI18n")
    private fun loadStatistics() {
        // Charger les statistiques depuis la base de données
        lifecycleScope.launch {
            val db = AppDatabase.getInstance(requireContext())

            val articleCount = db.articleDao().getCount()
            val produitCount = db.produitDao().getCount()
            val commandeCount = db.commandeDao().getCount()

            binding.tvArticleCount.text = articleCount.toString()
            binding.tvProduitCount.text = produitCount.toString()
            binding.tvCommandeCount.text = commandeCount.toString()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}