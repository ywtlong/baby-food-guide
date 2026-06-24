package com.babyfood.ui.screens.query

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babyfood.data.model.Ingredient
import com.babyfood.data.repository.IngredientRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QueryViewModel @Inject constructor(
    private val ingredientRepository: IngredientRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QueryUiState())
    val uiState: StateFlow<QueryUiState> = _uiState.asStateFlow()

    private val _selectedIngredient = MutableStateFlow<Ingredient?>(null)
    val selectedIngredient: StateFlow<Ingredient?> = _selectedIngredient.asStateFlow()

    init {
        loadAllIngredients()
    }

    private fun loadAllIngredients() {
        viewModelScope.launch {
            ingredientRepository.getAllIngredients().collect { ingredients ->
                _uiState.value = _uiState.value.copy(
                    ingredients = ingredients,
                    filteredIngredients = filterIngredients(
                        ingredients,
                        _uiState.value.selectedCategory,
                        _uiState.value.searchQuery
                    ),
                    categories = ingredients.map { it.category }.distinct().sorted(),
                    isLoading = false
                )
            }
        }
    }

    fun selectIngredient(id: String) {
        viewModelScope.launch {
            val ingredient = ingredientRepository.getIngredientById(id)
            _selectedIngredient.value = ingredient
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        applyFilters()
    }

    fun updateCategory(category: String?) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        applyFilters()
    }

    private fun applyFilters() {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(
            filteredIngredients = filterIngredients(
                currentState.ingredients,
                currentState.selectedCategory,
                currentState.searchQuery
            )
        )
    }

    private fun filterIngredients(
        ingredients: List<Ingredient>,
        category: String?,
        query: String
    ): List<Ingredient> {
        return ingredients.filter { ingredient ->
            val matchesCategory = category == null || ingredient.category == category
            val matchesQuery = query.isBlank() || 
                ingredient.nameZh.contains(query, ignoreCase = true) ||
                ingredient.nameEn.contains(query, ignoreCase = true) ||
                matchesPinyinInitial(query, ingredient.nameEn)
            matchesCategory && matchesQuery
        }
    }

    private fun matchesPinyinInitial(query: String, nameEn: String): Boolean {
        if (query.isBlank()) return false
        val pinyinInitials = nameEn.split(" ")
            .mapNotNull { it.firstOrNull()?.lowercaseChar() }
            .joinToString("")
        return pinyinInitials.startsWith(query.lowercase())
    }

    fun clearSelection() {
        _selectedIngredient.value = null
    }
}

data class QueryUiState(
    val ingredients: List<Ingredient> = emptyList(),
    val filteredIngredients: List<Ingredient> = emptyList(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = true
)
