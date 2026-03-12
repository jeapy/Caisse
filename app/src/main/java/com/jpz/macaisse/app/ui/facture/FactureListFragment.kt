package com.jpz.macaisse.app.ui.facture

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.jpz.macaisse.app.data.local.AppDatabase
import com.jpz.macaisse.app.data.local.entities.Commande
import com.jpz.macaisse.app.data.repository.CommandeRepository
import com.jpz.macaisse.app.domain.model.Result
import com.jpz.macaisse.app.ui.common.adapters.FactureAdapter
import com.jpz.macaisse.app.ui.common.factory.CommandeViewModelFactory
import com.jpz.macaisse.databinding.FragmentFactureListBinding
import kotlinx.coroutines.launch

class FactureListFragment  :  Fragment() {

    private var _binding: FragmentFactureListBinding? = null
    private val binding get() = _binding!!


    private val viewModel: FactureViewModel by viewModels {
        // Créer le repository
        val database = AppDatabase.getInstance(requireContext())
        val repository = CommandeRepository(
            database.commandeDao(),
            database.commandeItemDao()
        )

        CommandeViewModelFactory(repository)
    }

    private lateinit var adapter: FactureAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFactureListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeStates()
    }

    private fun setupRecyclerView() {
        adapter = FactureAdapter(
            onDetailsClick = { commande ->
                findNavController().navigate(
                    FactureListFragmentDirections.actionFactureListToFactureDetail(commande.id)
                )
            }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@FactureListFragment.adapter
        }
    }

    private fun observeStates() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Observer l'état des commande
                launch {
                    viewModel.commandesState.collect { result ->
                        handleCommandeState(result)
                    }
                }

            }
        }
    }

    private fun handleCommandeState(result: Result<List<Commande>>) {
        when (result) {
            is Result.Loading -> {
                binding.progressBar.isVisible = true
                binding.errorView.isVisible = false
                binding.emptyView.isVisible = false
            }

            is Result.Success -> {
                binding.progressBar.isVisible = false

                binding.errorView.isVisible = false

                if (result.data.isEmpty()) {
                    binding.emptyView.isVisible = true
                    binding.recyclerView.isVisible = false
                } else {
                    binding.emptyView.isVisible = false
                    binding.recyclerView.isVisible = true
                    adapter.submitList(result.data)
                }
            }

            is Result.Error -> {
                binding.progressBar.isVisible = false

                binding.emptyView.isVisible = false

                binding.errorView.isVisible = true
                binding.tvError.text = result.exception.message
                binding.btnRetry.setOnClickListener {
                    viewModel.loadCommandes()
                }
            }
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}