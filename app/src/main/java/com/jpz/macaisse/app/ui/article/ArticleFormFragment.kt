package com.jpz.macaisse.app.ui.article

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
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.jpz.macaisse.R
import com.jpz.macaisse.app.data.local.AppDatabase
import com.jpz.macaisse.app.data.repository.ArticleRepository
import com.jpz.macaisse.app.ui.common.factory.ArticleFormViewModelFactory
import com.jpz.macaisse.app.ui.common.utils.FormState
import com.jpz.macaisse.app.ui.common.utils.NavigationEvent
import com.jpz.macaisse.databinding.FragmentArticleFormBinding
import kotlinx.coroutines.launch


class ArticleFormFragment : Fragment() {

    private var _binding: FragmentArticleFormBinding? = null
    private val binding get() = _binding!!

    private val args: ArticleFormFragmentArgs by navArgs()

    private val viewModel: ArticleFormViewModel by viewModels {
        val database = AppDatabase.getInstance(requireContext())
        val repository = ArticleRepository(database.articleDao())
        ArticleFormViewModelFactory(repository, args.articleId)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArticleFormBinding.inflate(inflater, container, false)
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
                "Modifier l'article"
            } else {
                "Nouvel article"
            }

            setNavigationIcon(R.drawable.ic_close)
            setNavigationOnClickListener {
                handleBackPressed()
            }
        }
    }

    private fun setupViews() {
        // Listener sur le champ de texte
        binding.etDesignation.addTextChangedListener { text ->
            viewModel.onDesignationChanged(text?.toString() ?: "")
        }

        // Bouton Enregistrer
        binding.btnSave.setOnClickListener {
            viewModel.saveArticle()
        }

        // Bouton Annuler (si mode création)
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

                // Observer le champ désignation
                launch {
                    viewModel.designation.collect { value ->
                        // Mettre à jour uniquement si différent (éviter les boucles)
                        if (binding.etDesignation.text.toString() != value) {
                            binding.etDesignation.setText(value)
                            // Placer le curseur à la fin
                            binding.etDesignation.setSelection(value.length)
                        }
                    }
                }

                // Observer les erreurs de validation
                launch {
                    viewModel.designationError.collect { error ->
                        binding.tilDesignation.error = error
                    }
                }

                // Observer l'état du formulaire
                launch {
                    viewModel.formState.collect { state ->
                        handleFormState(state)
                    }
                }

                // Observer la validité du formulaire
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
                binding.etDesignation.isEnabled = false
            }

            is FormState.Saved -> {
                showLoading(false)
                Snackbar.make(binding.root, state.message, Snackbar.LENGTH_SHORT).show()
            }

            is FormState.Error -> {
                showLoading(false)
                binding.btnSave.isEnabled = true
                binding.etDesignation.isEnabled = true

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
        // Si le formulaire a été modifié, demander confirmation
        if (viewModel.designation.value.isNotBlank() && viewModel.formState.value !is FormState.Saved) {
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
