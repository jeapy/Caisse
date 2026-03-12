package com.jpz.macaisse.app.ui.produit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.jpz.macaisse.R
import com.jpz.macaisse.app.data.local.AppDatabase
import com.jpz.macaisse.app.data.local.entities.Article
import com.jpz.macaisse.app.data.repository.ArticleRepository
import com.jpz.macaisse.app.data.repository.ProduitRepository
import com.jpz.macaisse.app.ui.common.factory.ProduitFormViewModelFactory
import com.jpz.macaisse.app.ui.common.utils.FormState
import com.jpz.macaisse.app.ui.common.utils.NavigationEvent
import com.jpz.macaisse.databinding.FragmentProduitFormBinding
import kotlinx.coroutines.launch

class ProduitFormFragment : Fragment() {

    private var _binding: FragmentProduitFormBinding? = null
    private val binding get() = _binding!!

    private val args: ProduitFormFragmentArgs by navArgs()

    private val viewModel: ProduitFormViewModel by viewModels {
        val database = AppDatabase.getInstance(requireContext())
        val articleRepo = ArticleRepository(database.articleDao())
        val produitRepo = ProduitRepository(database.produitDao(), articleRepo)
        ProduitFormViewModelFactory(produitRepo, articleRepo, args.produitId)
    }

    private lateinit var articleAdapter: ArrayAdapter<ArticleSpinnerItem>

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProduitFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupViews()
        observeStates()
        observeEvents()
    }

    private fun setupToolbar() {
        binding.toolbar.apply {
            title = if (viewModel.isEditMode) {
                "Modifier le produit"
            } else {
                "Nouveau produit"
            }

            setNavigationIcon(R.drawable.ic_close)
            setNavigationOnClickListener {
                handleBackPressed()
            }
        }
    }

    private fun setupViews() {
        // Configuration du Spinner d'articles
        articleAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            mutableListOf<ArticleSpinnerItem>()
        )

        binding.spinnerArticle.setAdapter(articleAdapter)

        // Listener sur sélection d'article
        binding.spinnerArticle.setOnItemClickListener { _, _, position, _ ->
            val item = articleAdapter.getItem(position)
            viewModel.onArticleSelected(item?.id)
        }

        // Listener sur le prix
        binding.etPrix.addTextChangedListener { text ->
            viewModel.onPrixChanged(text?.toString() ?: "")
        }

        binding.etCapacity.addTextChangedListener { text ->
            viewModel.onCapacityChanged(text?.toString() ?: "")
        }

        // Bouton Enregistrer
        binding.btnSave.setOnClickListener {
            viewModel.saveProduit()
        }

        // Bouton Annuler
        if (!viewModel.isEditMode) {
            binding.btnCancel.isVisible = true
            binding.btnCancel.setOnClickListener {
                handleBackPressed()
            }
        }
    }

    private fun observeStates() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                // Observer la liste des articles
                launch {
                    viewModel.articles.collect { articles ->
                        updateArticleSpinner(articles)
                    }
                }

                // Observer l'article sélectionné
                launch {
                    viewModel.selectedArticleId.collect { articleId ->
                        if (articleId != null) {
                            selectArticleInSpinner(articleId)
                        }
                    }
                }

                // Observer le prix
                launch {
                    viewModel.prix.collect { prix ->
                        if (binding.etPrix.text.toString() != prix) {
                            binding.etPrix.setText(prix)
                            binding.etPrix.setSelection(prix.length)
                        }
                    }
                }

                launch {
                    viewModel.capacity.collect { capacity ->
                        if (binding.etCapacity.text.toString() != capacity) {
                            binding.etCapacity.setText(capacity)
                          //  binding.etPrix.setSelection(prix.length)
                        }
                    }
                }

                // Observer les erreurs
                launch {
                    viewModel.articleError.collect { error ->
                        binding.tilArticle.error = error
                    }
                }

                launch {
                    viewModel.prixError.collect { error ->
                        binding.tilPrix.error = error
                    }
                }

                // Observer l'état du formulaire
                launch {
                    viewModel.formState.collect { state ->
                        handleFormState(state)
                    }
                }

                // Observer la validité
                launch {
                    viewModel.isFormValid.collect { isValid ->
                        binding.btnSave.isEnabled = isValid
                    }
                }
            }
        }
    }

    private fun observeEvents() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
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

    private fun updateArticleSpinner(articles: List<Article>) {
        articleAdapter.clear()

        if (articles.isEmpty()) {
            // Aucun article disponible
            binding.tvNoArticles.isVisible = true
            binding.tilArticle.isVisible = false
            binding.btnSave.isEnabled = false
        } else {
            binding.tvNoArticles.isVisible = false
            binding.tilArticle.isVisible = true

            val items = articles.map { ArticleSpinnerItem(it.id, it.designation) }
            articleAdapter.addAll(items)
        }
    }

    private fun selectArticleInSpinner(articleId: Long) {
        val position = (0 until articleAdapter.count).find {
            articleAdapter.getItem(it)?.id == articleId
        }

        if (position != null) {
            val item = articleAdapter.getItem(position)
            binding.spinnerArticle.setText(item?.designation, false)
        }
    }

    private fun handleFormState(state: FormState) {
        when (state) {
            is FormState.Idle -> {
                // État initial
            }

            is FormState.Loading -> {
                showLoading(true)
                binding.btnSave.isEnabled = false
            }

            is FormState.Ready -> {
                showLoading(false)
            }

            is FormState.Saving -> {
                showLoading(true)
                binding.btnSave.isEnabled = false
                binding.spinnerArticle.isEnabled = false
                binding.etPrix.isEnabled = false
            }

            is FormState.Saved -> {
                showLoading(false)
                Snackbar.make(binding.root, state.message, Snackbar.LENGTH_SHORT).show()
            }

            is FormState.Error -> {
                showLoading(false)
                binding.btnSave.isEnabled = true
                binding.spinnerArticle.isEnabled = true
                binding.etPrix.isEnabled = true

                Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                    .setAction("Réessayer") {
                        viewModel.resetErrorState()
                    }
                    .show()
            }
        }
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.isVisible = show
        binding.contentLayout.isVisible = !show
    }

    private fun handleBackPressed() {
        if (viewModel.prix.value.isNotBlank() &&
            viewModel.formState.value !is FormState.Saved) {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Abandonner les modifications ?")
                .setMessage("Les modifications non enregistrées seront perdues.")
                .setPositiveButton("OUI") { _, _ ->
                    findNavController().navigateUp()
                }
                .setNegativeButton("NON", null)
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