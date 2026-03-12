package com.jpz.macaisse.app.ui.article

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.jpz.macaisse.app.domain.model.Result
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.jpz.macaisse.app.data.local.entities.Article
import com.jpz.macaisse.app.ui.common.adapters.ArticleAdapter
import kotlinx.coroutines.launch
import androidx.core.view.isVisible
import com.jpz.macaisse.app.data.local.AppDatabase
import com.jpz.macaisse.app.data.repository.ArticleRepository
import com.jpz.macaisse.app.ui.common.factory.ArticleViewModelFactory
import com.jpz.macaisse.app.ui.common.utils.OperationState
import com.jpz.macaisse.databinding.FragmentArticleListBinding


class ArticleListFragment : Fragment() {

    private var _binding: FragmentArticleListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ArticleViewModel by viewModels {
        // Créer le repository
        val database = AppDatabase.getInstance(requireContext())
        val repository = ArticleRepository(database.articleDao())

        ArticleViewModelFactory(repository)
    }

    private lateinit var adapter: ArticleAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArticleListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupClickListeners()
        observeStates()
    }

    private fun setupRecyclerView() {
        adapter = ArticleAdapter(
            onEditClick = { article ->
                findNavController().navigate(
                    ArticleListFragmentDirections.actionArticleListToArticleForm(article.id)
                )
            },
            onDeleteClick = { article -> showDeleteDialog(article) }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@ArticleListFragment.adapter
        }
    }

    private fun setupClickListeners() {
        binding.fabAdd.setOnClickListener {
            findNavController().navigate(
                ArticleListFragmentDirections.actionArticleListToArticleForm(0L)
            )
        }

    }

    private fun observeStates() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Observer l'état des articles
                launch {
                    viewModel.articlesState.collect { result ->
                        handleArticlesState(result)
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

    private fun handleArticlesState(result: Result<List<Article>>) {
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
                    viewModel.loadArticles()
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

    private fun showDeleteDialog(article: Article) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Supprimer l'article")
            .setMessage("Voulez-vous vraiment supprimer \"${article.designation}\" ?")
            .setPositiveButton("Supprimer") { _, _ ->
                viewModel.deleteArticle(article)
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}