package com.jpz.macaisse.app.ui.commande

import com.jpz.macaisse.app.domain.model.Result
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jpz.macaisse.app.data.local.entities.Commande
import com.jpz.macaisse.app.data.local.entities.CommandeItem
import com.jpz.macaisse.app.data.local.relation.ProduitWithArticle
import com.jpz.macaisse.app.data.repository.CommandeRepository
import com.jpz.macaisse.app.data.repository.ProduitRepository
import com.jpz.macaisse.app.ui.common.utils.FormState
import com.jpz.macaisse.app.ui.common.utils.NavigationEvent

import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class CommandeFormViewModel (
    private val commandeRepository: CommandeRepository,
    private val produitRepository: ProduitRepository,
    private val commandeId: Long
) : ViewModel() {

    // ============================================
    // États
    // ============================================

    val isEditMode: Boolean = commandeId != 0L

    private val _formState = MutableStateFlow<FormState>(FormState.Idle)
    val formState: StateFlow<FormState> = _formState.asStateFlow()

    // Désignation de la commande
    private val _designation = MutableStateFlow("")
    val designation: StateFlow<String> = _designation.asStateFlow()

    private val _reference = MutableStateFlow("")
    val reference: StateFlow<String> = _reference.asStateFlow()

    private val _designationError = MutableStateFlow<String?>(null)
    val designationError: StateFlow<String?> = _designationError.asStateFlow()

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

    // Formulaire valide
    val isFormValid: StateFlow<Boolean> = combine(
        designation,
        _items,
        designationError
    ) { des, itemsList, error ->
        des.isNotBlank() && itemsList.isNotEmpty() && error == null
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    private val _navigationEvent = MutableSharedFlow<NavigationEvent>()
    val navigationEvent: SharedFlow<NavigationEvent> = _navigationEvent.asSharedFlow()

    init {
        loadProduits()
        if (isEditMode) {
            loadCommande()
        } else {
            _formState.value = FormState.Ready
        }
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

    fun onDesignationChanged(value: String) {
        _designation.value = value
        validateDesignation(value)
    }

    private fun validateDesignation(value: String) {
        _designationError.value = when {
            value.isBlank() -> "La désignation est obligatoire"
            value.length < 3 -> "Minimum 3 caractères"
            value.length > 100 -> "Maximum 100 caractères"
            else -> null
        }
    }

    // ============================================
    // Actions - Items
    // ============================================

    fun addItem(produitId: Long, quantite: Int) {
        val produit = _produits.value.find { it.produit.id == produitId } ?: return

        val newItem = CommandeItemUI(
            tempId = UUID.randomUUID().toString(),
            id = 0L, // Pas encore enregistré
            produitId = produitId,
            produitName = produit.article.designation +" "+produit.produit.capacity,
            prixUnitaire = produit.produit.prix,
            quantite = quantite,
            sousTotal = produit.produit.prix * quantite
        )

        _items.value = _items.value + newItem
    }

    fun updateItemQuantite(tempId: String, quantite: Int) {
        _items.value = _items.value.map { item ->
            if (item.tempId == tempId) {
                item.copy(
                    quantite = quantite,
                    sousTotal = item.prixUnitaire * quantite
                )
            } else {
                item
            }
        }
    }

    fun deleteItem(tempId: String) {
        _items.value = _items.value.filter { it.tempId != tempId }
    }

    private fun generateReference(): String {
        val count = _items.value.size + 1
        return "REF-${System.currentTimeMillis()}-$count"
    }

    // ============================================
    // Sauvegarde
    // ============================================

    fun saveCommande() {
        validateDesignation(_designation.value)

        if (!isFormValid.value) {
            return
        }

        viewModelScope.launch {
            _formState.value = FormState.Saving

            try {
                if (isEditMode) {
                    updateCommande()
                } else {
                    createCommande()
                }
            } catch (e: Exception) {
                _formState.value = FormState.Error(e.message ?: "Erreur")
            }
        }
    }

    private suspend fun createCommande() {
        // 1. Créer la commande
        val commande = Commande(designation = _designation.value, reference = generateReference())
        val commandeResult = commandeRepository.insertCommande(commande)

        if (commandeResult is Result.Success) {
            val newCommandeId = commandeResult.data

            // 2. Créer les items
            val itemsToInsert = _items.value.map { item ->
                CommandeItem(
                    commandeId = newCommandeId,
                    produitId = item.produitId,
                    quantite = item.quantite
                )
            }

            // 3. Insérer les items
            var allSuccess = true
            itemsToInsert.forEach { item ->
                val result = commandeRepository.addItemToCommande(item)
                if (result is Result.Error) {
                    allSuccess = false
                }
            }

            if (allSuccess) {
                _formState.value = FormState.Saved("Commande créée avec succès")
                _navigationEvent.emit(NavigationEvent.NavigateBack)
            } else {
                _formState.value = FormState.Error("Erreur lors de l'ajout des items")
            }
        } else {
            _formState.value = FormState.Error("Erreur lors de la création")
        }
    }



    private suspend fun updateCommande() {
        // Mise à jour de la commande existante
        val result = commandeRepository.updateCommande(commandeId,_designation.value)

        when (result) {
            is Result.Success -> {
                // Note : La gestion complète des items en édition nécessiterait
                // de comparer les items existants avec les nouveaux
                // Pour simplifier, on pourrait supprimer tous les anciens items
                // et recréer les nouveaux


                when (val result = commandeRepository.getCommandeWithItems(commandeId)) {
                    is Result.Success -> {
                        val commandeWithItems = result.data
                         commandeWithItems.items.map { item ->
                           commandeRepository.deleteCommandeItem(item)
                        }
                    }
                    is Result.Error -> TODO()
                    Result.Loading -> TODO()
                }

                // 2. Créer les items
                val itemsToInsert = _items.value.map { item ->
                    CommandeItem(
                        commandeId = commandeId,
                        produitId = item.produitId,
                        quantite = item.quantite
                    )
                }

                // 3. Insérer les items
                var allSuccess = true
                itemsToInsert.forEach { item ->
                    val result = commandeRepository.addItemToCommande(item)
                    if (result is Result.Error) {
                        allSuccess = false
                    }
                }

                if (allSuccess) {
                    _formState.value = FormState.Saved("Commande modifiée avec succès")
                    _navigationEvent.emit(NavigationEvent.NavigateBack)
                } else {
                    _formState.value = FormState.Error("Erreur lors de l'ajout des items")
                }


            }
            is Result.Error -> {
                _formState.value = FormState.Error(
                    result.exception.message ?: "Erreur de mise à jour"
                )
            }
            is Result.Loading -> { }
        }
    }


    fun resetErrorState() {
        if (_formState.value is FormState.Error) {
            _formState.value = FormState.Ready
        }
    }
}

