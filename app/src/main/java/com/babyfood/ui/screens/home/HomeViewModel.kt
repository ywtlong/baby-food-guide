package com.babyfood.ui.screens.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babyfood.data.database.PreloadedDataLoader
import com.babyfood.data.model.BabyProfile
import com.babyfood.data.model.KnowledgeCard
import com.babyfood.data.model.Recipe
import com.babyfood.data.repository.BabyProfileRepository
import com.babyfood.data.repository.KnowledgeCardRepository
import com.babyfood.data.repository.RecipeRepository
import com.babyfood.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val recipeRepository: RecipeRepository,
    private val knowledgeCardRepository: KnowledgeCardRepository,
    private val babyProfileRepository: BabyProfileRepository,
    private val preloadedDataLoader: PreloadedDataLoader
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    companion object {
        private const val TAG = "HomeViewModel"
        private const val RECOMMENDED_RECIPES_COUNT = 12
    }

    init {
        Log.d(TAG, "HomeViewModel initialized")
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Starting to load data...")
                _uiState.value = _uiState.value.copy(isLoading = true)
                
                // First load preloaded data, then wait for it to complete
                preloadedDataLoader.loadPreloadedDataIfNeeded()
                Log.d(TAG, "Preloaded data loaded")
                
                // Then load profile
                val profile = babyProfileRepository.getFirstProfile()
                val months = profile?.let {
                    DateUtils.calculateMonths(it.birthDate)
                } ?: 6
                
                _uiState.value = _uiState.value.copy(
                    babyMonths = months,
                    currentProfile = profile,
                    isLoading = false
                )
                
                Log.d(TAG, "Profile loaded, months: $months")
                
                // Then load recipe and knowledge cards
                loadRecommendedRecipes(months)
                loadKnowledgeCards()
            } catch (e: Exception) {
                Log.e(TAG, "Error loading data", e)
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    private suspend fun loadRecommendedRecipes(months: Int) {
        try {
            val allRecipes = recipeRepository.getRecipesByMonth(months).first()
            Log.d(TAG, "Found ${allRecipes.size} recipes for month $months")
            
            val shuffled = allRecipes.shuffled()
            val recommendedRecipes = shuffled.take(RECOMMENDED_RECIPES_COUNT)
            val todayRecipe = recommendedRecipes.firstOrNull()
            
            Log.d(TAG, "Selected ${recommendedRecipes.size} recommended recipes for month $months")
            if (todayRecipe != null) {
                Log.d(TAG, "Today's recipe: ${todayRecipe.name}")
            } else {
                Log.w(TAG, "No recipe found for month $months")
            }
            
            _uiState.value = _uiState.value.copy(
                todayRecipe = todayRecipe,
                recommendedRecipes = recommendedRecipes
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error loading recommended recipes", e)
        }
    }

    private suspend fun loadKnowledgeCards() {
        try {
            val cards = knowledgeCardRepository.getTopCards(5).first()
            Log.d(TAG, "Found ${cards.size} knowledge cards")
            _uiState.value = _uiState.value.copy(knowledgeCards = cards)
        } catch (e: Exception) {
            Log.e(TAG, "Error loading knowledge cards", e)
        }
    }

    fun updateBabyMonths(months: Int) {
        _uiState.value = _uiState.value.copy(babyMonths = months)
        viewModelScope.launch {
            loadRecommendedRecipes(months)
        }
    }

    fun refreshData() {
        loadData()
    }
}

data class HomeUiState(
    val babyMonths: Int = 6,
    val todayRecipe: Recipe? = null,
    val recommendedRecipes: List<Recipe> = emptyList(),
    val knowledgeCards: List<KnowledgeCard> = emptyList(),
    val currentProfile: BabyProfile? = null,
    val isLoading: Boolean = true
)
