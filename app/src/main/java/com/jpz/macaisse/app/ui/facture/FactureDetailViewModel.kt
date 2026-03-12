package com.jpz.macaisse.app.ui.facture

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jpz.macaisse.app.data.local.entities.Commande
import com.jpz.macaisse.app.data.local.entities.CommandeItem
import com.jpz.macaisse.app.data.local.relation.ProduitWithArticle
import com.jpz.macaisse.app.data.repository.CommandeRepository
import com.jpz.macaisse.app.data.repository.ProduitRepository
import com.jpz.macaisse.app.domain.model.Result
import com.jpz.macaisse.app.ui.commande.CommandeItemUI
import com.jpz.macaisse.app.ui.common.utils.FormState
import com.jpz.macaisse.app.ui.common.utils.NavigationEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class FactureDetailViewModel (
    private val commandeRepository: CommandeRepository,
    private val produitRepository: ProduitRepository,
    private val commandeId: Long
) : ViewModel() {

    // ============================================
    // États
    // ============================================


    private val _formState = MutableStateFlow<FormState>(FormState.Idle)
    val formState: StateFlow<FormState> = _formState.asStateFlow()

    // Désignation de la commande
    private val _designation = MutableStateFlow("")
    val designation: StateFlow<String> = _designation.asStateFlow()

    private val _reference = MutableStateFlow("")
    val reference: StateFlow<String> = _reference.asStateFlow()

    private val _dateHeure = MutableStateFlow(0L)
    val dateHeure: StateFlow<Long> = _dateHeure.asStateFlow()


    // Liste des produits disponibles
    private val _produits = MutableStateFlow<List<ProduitWithArticle>>(emptyList())
    val produits: StateFlow<List<ProduitWithArticle>> = _produits.asStateFlow()

    // Items de la commande (en cours d'édition)
    private val _items = MutableStateFlow<List<CommandeItemUI>>(emptyList())
    val items: StateFlow<List<CommandeItemUI>> = _items.asStateFlow()

    // Total calculé
    val total: StateFlow<Double> = _items.map { items ->
        items.sumOf { it.sousTotal }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0.0
    )


    private val _navigationEvent = MutableSharedFlow<NavigationEvent>()
    val navigationEvent: SharedFlow<NavigationEvent> = _navigationEvent.asSharedFlow()

    init {
        loadProduits()
        loadCommande()
    }

    // ============================================
    // Actions - Commande
    // ============================================

    private fun loadProduits() {
        viewModelScope.launch {
            produitRepository.getAllProduitsWithArticle().collect { result ->
                when (result) {
                    is Result.Success -> _produits.value = result.data
                    is Result.Error -> { /* Gérer erreur */ }
                    is Result.Loading -> { }
                }
            }
        }
    }

    private fun loadCommande() {
        viewModelScope.launch {
            _formState.value = FormState.Loading

            when (val result = commandeRepository.getCommandeWithItems(commandeId)) {
                is Result.Success -> {
                    val commandeWithItems = result.data
                    _designation.value = commandeWithItems.commande.designation
                    _reference.value = commandeWithItems.commande.reference
                    _dateHeure.value = commandeWithItems.commande.dateCreation

                    // Convertir les items en CommandeItemUI
                    _items.value = commandeWithItems.items.map { item ->
                        val produit = _produits.value.find { it.produit.id == item.produitId }

                        val productName = (produit?.article?.designation ?: "Inconnu") +" "+ (produit?.produit?.capacity
                            ?: "")

                        CommandeItemUI(
                            tempId = UUID.randomUUID().toString(),
                            id = item.id,
                            produitId = item.produitId,
                            produitName = productName,
                            prixUnitaire = produit?.produit?.prix ?: 0.0,
                            quantite = item.quantite,
                            sousTotal = (produit?.produit?.prix ?: 0.0) * item.quantite
                        )
                    }

                    _formState.value = FormState.Ready
                }
                is Result.Error -> {
                    _formState.value = FormState.Error(
                        result.exception.message ?: "Erreur de chargement"
                    )
                }
                is Result.Loading -> { }
            }
        }
    }


}