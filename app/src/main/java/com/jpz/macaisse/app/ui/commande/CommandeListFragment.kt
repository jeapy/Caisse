package com.jpz.macaisse.app.ui.commande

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
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.jpz.macaisse.app.data.local.AppDatabase
import com.jpz.macaisse.app.data.local.entities.Commande
import com.jpz.macaisse.app.data.repository.CommandeRepository
import com.jpz.macaisse.app.domain.model.Result
import com.jpz.macaisse.app.ui.common.adapters.CommandeAdapter
import com.jpz.macaisse.app.ui.common.factory.CommandeViewModelFactory
import com.jpz.macaisse.app.ui.common.utils.OperationState
import com.jpz.macaisse.databinding.FragmentCommandeListBinding
import kotlinx.coroutines.launch

class CommandeListFragment :  Fragment() {

    private var _binding: FragmentCommandeListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CommandeViewModel by viewModels {
        // Créer le repository
        val database = AppDatabase.getInstance(requireContext())
        val repository = CommandeRepository(
            database.commandeDao(),
           database.commandeItemDao()
        )

        CommandeViewModelFactory(repository)
    }

    private lateinit var adapter: CommandeAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCommandeListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupClickListeners()
        observeStates()
    }

    private fun setupRecyclerView() {
        adapter = CommandeAdapter(
            onEditClick = { commande ->
                findNavController().navigate(
                            CommandeListFragmentDirections.actionCommandeListToCommandeForm(commande.id)
                )
            },
            onDeleteClick = { commande -> showDeleteDialog(commande) }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@CommandeListFragment.adapter
        }
    }

    private fun setupClickListeners() {
        binding.fabAdd.setOnClickListener {
            findNavController().navigate(
                CommandeListFragmentDirections.actionCommandeListToCommandeForm(0L)
            )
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

                // Observer l'état des opérations
                launch {
                    viewModel.operationState.collect { state ->
                        handleOperationState(state)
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

    private fun handleOperationState(state: OperationState) {
        when (state) {
            is OperationState.Loading -> {
                // Afficher un loader si nécessaire
            }

            is OperationState.Success -> {
                Snackbar.make(binding.root, state.message, Snackbar.LENGTH_SHORT).show()
                viewModel.resetOperationState()
            }

            is OperationState.Error -> {
                Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                    .setAction("Réessayer") {
                        // Action de retry si nécessaire
                    }
                    .show()
                viewModel.resetOperationState()
            }

            is OperationState.Idle -> {
                // Rien à faire
            }
        }
    }

    private fun showDeleteDialog(commande: Commande) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Supprimer la commande")
            .setMessage("Voulez-vous vraiment supprimer \"${commande.designation}\" ?")
            .setPositiveButton("Supprimer") { _, _ ->
                viewModel.deleteCommande(commande = commande)
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}