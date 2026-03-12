package com.jpz.macaisse.app.ui.facture

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.jpz.macaisse.R
import com.jpz.macaisse.app.data.local.AppDatabase
import com.jpz.macaisse.app.data.repository.ArticleRepository
import com.jpz.macaisse.app.data.repository.CommandeRepository
import com.jpz.macaisse.app.data.repository.ProduitRepository
import com.jpz.macaisse.app.ui.commande.CommandeFormViewModel
import com.jpz.macaisse.app.ui.common.adapters.FactureAdapter
import com.jpz.macaisse.app.ui.common.adapters.FactureItemsAdapter
import com.jpz.macaisse.app.ui.common.factory.CommandeFormViewModelFactory
import com.jpz.macaisse.app.ui.common.utils.NavigationEvent
import com.jpz.macaisse.databinding.FragmentFactureDetailBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class FactureDetailFragment : Fragment() {

    private var _binding: FragmentFactureDetailBinding? = null
    private val binding get() = _binding!!

    private val args: FactureDetailFragmentArgs  by navArgs()

    private val viewModel: FactureDetailViewModel by viewModels {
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

    private lateinit var itemsAdapter: FactureItemsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFactureDetailBinding.inflate(inflater, container, false)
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
            title = "Détails Facture"

            setNavigationIcon(R.drawable.ic_close)
            setNavigationOnClickListener {
                findNavController().navigateUp()
            }
        }
    }

    private fun setupRecyclerView() {
        itemsAdapter = FactureItemsAdapter()

        binding.recyclerViewItems.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter =  this@FactureDetailFragment.itemsAdapter
        }
    }


    @SuppressLint("SetTextI18n")
    private fun setupViews() {
        // Désignation

        binding.tvDesignation.text = viewModel.designation.value
        binding.tvReference.text =viewModel.reference.value
        binding.tvDateHeure.text = ""

        binding.tvTotal.text = viewModel.total.value.toString()

        binding.btnOk.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    @SuppressLint("SetTextI18n")
    private fun observeStates() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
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


                launch {
                    viewModel.designation.collect { designation ->
                        binding.tvDesignation.text = designation
                    }
                }

                launch {
                    viewModel.reference.collect { ref ->
                        binding.tvReference.text = ref
                    }
                }

                launch {
                    viewModel.dateHeure.collect { dateheure ->
                        binding.tvDateHeure.text = dateheure.convertMillisToDateTime()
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
                        binding.tvTotal.text = "$total F"
                    }
                }
            }
        }
    }

    private fun Long.convertMillisToDateTime(): String {
        val formatter = SimpleDateFormat("dd MMM yyyy H:mm:ss", Locale.FRENCH)
        return formatter.format(this)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}