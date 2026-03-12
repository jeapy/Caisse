package com.jpz.macaisse.app.ui.commande

import android.annotation.SuppressLint
import androidx.fragment.app.Fragment
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener

import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager

import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.jpz.macaisse.R
import com.jpz.macaisse.app.data.local.AppDatabase
import com.jpz.macaisse.app.data.repository.ArticleRepository
import com.jpz.macaisse.app.data.repository.CommandeRepository
import com.jpz.macaisse.app.data.repository.ProduitRepository
import com.jpz.macaisse.app.ui.common.adapters.CommandeItemsAdapter
import com.jpz.macaisse.app.ui.common.adapters.ProduitSpinnerItem
import com.jpz.macaisse.app.ui.common.factory.CommandeFormViewModelFactory
import com.jpz.macaisse.app.ui.common.utils.FormState
import com.jpz.macaisse.app.ui.common.utils.NavigationEvent
import com.jpz.macaisse.databinding.FragmentCommandeFormBinding
import kotlinx.coroutines.launch

class CommandeFormFragment : Fragment() {

    private var _binding: FragmentCommandeFormBinding? = null
    private val binding get() = _binding!!

    private val args: CommandeFormFragmentArgs by navArgs()

    private val viewModel: CommandeFormViewModel by viewModels {
        val database = AppDatabase.getInstance(requireContext())
        val commandeRepo = CommandeRepository(
            database.commandeDao(),
            database.commandeItemDao()
        )
        val produitRepo = ProduitRepository(
            database.produitDao(),
            ArticleRepository(database.articleDao())
        )
        CommandeFormViewModelFactory(commandeRepo, produitRepo, args.commandeId)
    }

    private lateinit var itemsAdapter: CommandeItemsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCommandeFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupRecyclerView()
        setupViews()
        observeStates()
    }

    private fun setupToolbar() {
        binding.toolbar.apply {
            title = if (viewModel.isEditMode) {
                "Modifier la commande"
            } else {
                "Nouvelle commande"
            }

            setNavigationIcon(R.drawable.ic_close)
            setNavigationOnClickListener {
                handleBackPressed()
            }
        }
    }

    private fun setupRecyclerView() {
        itemsAdapter = CommandeItemsAdapter(
            onQuantiteChanged = { item, quantite ->
                viewModel.updateItemQuantite(item.tempId, quantite)
            },
            onDeleteClick = { item ->
                showDeleteItemDialog(item)
            }
        )

        binding.recyclerViewItems.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = itemsAdapter
        }
    }

    private fun setupViews() {
        // Désignation
        binding.etDesignation.addTextChangedListener { text ->
            viewModel.onDesignationChanged(text?.toString() ?: "")
        }

        // Bouton Ajouter item
        binding.btnAddItem.setOnClickListener {
            showAddItemDialog()
        }

        // Bouton Enregistrer
        binding.btnSave.setOnClickListener {
            viewModel.saveCommande()
        }
    }

    @SuppressLint("SetTextI18n")
    private fun observeStates() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                // Désignation
                launch {
                    viewModel.designation.collect { value ->
                        if (binding.etDesignation.text.toString() != value) {
                            binding.etDesignation.setText(value)
                            binding.etDesignation.setSelection(value.length)
                        }
                    }
                }

                // Erreurs
                launch {
                    viewModel.designationError.collect { error ->
                        binding.tilDesignation.error = error
                    }
                }

                // Items
                launch {
                    viewModel.items.collect { items ->
                        itemsAdapter.submitList(items)
                        binding.emptyItemsView.isVisible = items.isEmpty()
                        binding.recyclerViewItems.isVisible = items.isNotEmpty()
                    }
                }

                // Total
                launch {
                    viewModel.total.collect { total ->
                      //  binding.tvTotal.text = total.toFormattedPrice()
                        binding.tvTotal.text = "$total F"
                    }
                }

                // État formulaire
                launch {
                    viewModel.formState.collect { state ->
                        handleFormState(state)
                    }
                }

                // Validité
                launch {
                    viewModel.isFormValid.collect { isValid ->
                        binding.btnSave.isEnabled = isValid
                    }
                }

                // Navigation
                launch {
                    viewModel.navigationEvent.collect { event ->
                        when (event) {
                            is NavigationEvent.NavigateBack -> {
                                findNavController().navigateUp()
                            }

                            is NavigationEvent.NavigateToEdit -> TODO()
                        }
                    }
                }
            }
        }
    }

    private fun showAddItemDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_item, null)
        val spinnerProduit = dialogView.findViewById<AutoCompleteTextView>(R.id.spinnerProduit)
        val etQuantite = dialogView.findViewById<TextInputEditText>(R.id.etQuantite)

        // Remplir le spinner de produits
        val produits = viewModel.produits.value
        val produitItems = produits.map {
            ProduitSpinnerItem(it.produit.id, "${it.article.designation} ${it.produit.capacity}  - ${it.produit.prix} F")
        }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, produitItems)
        spinnerProduit.setAdapter(adapter)

        var selectedProduitId: Long? = null
        spinnerProduit.setOnItemClickListener { _, _, position, _ ->
            selectedProduitId = produitItems[position].id
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Ajouter une ligne")
            .setView(dialogView)
            .setPositiveButton("Ajouter") { _, _ ->
                val produitId = selectedProduitId
                val quantite = etQuantite.text.toString().toIntOrNull() ?: 1

                if (produitId != null && quantite > 0) {
                    viewModel.addItem(produitId, quantite)
                } else {
                    Snackbar.make(binding.root, "Sélectionnez un produit et une quantité", Snackbar.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun showDeleteItemDialog(item: CommandeItemUI) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Supprimer l'item")
            .setMessage("Voulez-vous vraiment supprimer \"${item.produitName}\" ?")
            .setPositiveButton("Supprimer") { _, _ ->
                viewModel.deleteItem(item.tempId)
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun handleFormState(state: FormState) {
        when (state) {
            is FormState.Idle -> { }
            is FormState.Loading -> {
                showLoading(true)
            }
            is FormState.Ready -> {
                showLoading(false)
            }
            is FormState.Saving -> {
                showLoading(true)
                binding.btnSave.isEnabled = false
            }
            is FormState.Saved -> {
                showLoading(false)
                Snackbar.make(binding.root, state.message, Snackbar.LENGTH_SHORT).show()
            }
            is FormState.Error -> {
                showLoading(false)
                binding.btnSave.isEnabled = true
                Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                    .setAction("Réessayer") { viewModel.resetErrorState() }
                    .show()
            }
        }
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.isVisible = show
        binding.contentLayout.isVisible = !show
    }

    private fun handleBackPressed() {
        if (viewModel.items.value.isNotEmpty() && viewModel.formState.value !is FormState.Saved) {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Abandonner la commande ?")
                .setMessage("Les modifications seront perdues.")
                .setPositiveButton("Abandonner") { _, _ ->
                    findNavController().navigateUp()
                }
                .setNegativeButton("Continuer", null)
                .show()
        } else {
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}