package com.babyfood.ui.screens.recipe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babyfood.data.model.Recipe
import com.babyfood.data.repository.RecipeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecipeViewModel @Inject constructor(
    private val recipeRepository: RecipeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecipeUiState())
    val uiState: StateFlow<RecipeUiState> = _uiState.asStateFlow()

    private val _selectedRecipe = MutableStateFlow<Recipe?>(null)
    val selectedRecipe: StateFlow<Recipe?> = _selectedRecipe.asStateFlow()

    init {
        loadAllRecipes()
    }

    private fun loadAllRecipes() {
        viewModelScope.launch {
            recipeRepository.getAllRecipes().collect { recipes ->
                _uiState.value = _uiState.value.copy(
                    recipes = recipes,
                    filteredRecipes = filterRecipes(
                        recipes,
                        _uiState.value.selectedMonth,
                        _uiState.value.selectedTexture,
                        _uiState.value.searchQuery
                    ),
                    isLoading = false
                )
            }
        }
    }

    fun loadRecipeById(id: String) {
        viewModelScope.launch {
            val recipe = recipeRepository.getRecipeById(id)
            _selectedRecipe.value = recipe
        }
    }

    fun updateMonthFilter(month: Int?) {
        _uiState.value = _uiState.value.copy(selectedMonth = month)
        applyFilters()
    }

    fun updateTextureFilter(texture: String?) {
        _uiState.value = _uiState.value.copy(selectedTexture = texture)
        applyFilters()
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        applyFilters()
    }

    private fun applyFilters() {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(
            filteredRecipes = filterRecipes(
                currentState.recipes,
                currentState.selectedMonth,
                currentState.selectedTexture,
                currentState.searchQuery
            )
        )
    }

    private fun filterRecipes(
        recipes: List<Recipe>,
        month: Int?,
        texture: String?,
        query: String
    ): List<Recipe> {
        return recipes.filter { recipe ->
            val matchesMonth = month == null || 
                (recipe.suitableMonthMin <= month && recipe.suitableMonthMax >= month)
            val matchesTexture = texture == null || recipe.textureLevel == texture
            val matchesQuery = query.isBlank() || recipe.name.contains(query, ignoreCase = true)
            matchesMonth && matchesTexture && matchesQuery
        }
    }
}

data class RecipeUiState(
    val recipes: List<Recipe> = emptyList(),
    val filteredRecipes: List<Recipe> = emptyList(),
    val selectedMonth: Int? = null,
    val selectedTexture: String? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = true
)
