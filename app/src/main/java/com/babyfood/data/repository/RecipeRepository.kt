package com.babyfood.data.repository

import com.babyfood.data.database.dao.RecipeDao
import com.babyfood.data.database.entity.RecipeEntity
import com.babyfood.data.model.Recipe
import com.babyfood.data.model.RecipeIngredient
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecipeRepository @Inject constructor(
    private val recipeDao: RecipeDao,
    private val gson: Gson
) {
    fun getAllRecipes(): Flow<List<Recipe>> {
        return recipeDao.getAllRecipes().map { entities ->
            entities.map { it.toModel() }
        }
    }

    suspend fun getRecipeById(id: String): Recipe? {
        return recipeDao.getRecipeById(id)?.toModel()
    }

    fun getRecipesByMonth(month: Int): Flow<List<Recipe>> {
        return recipeDao.getRecipesByMonth(month).map { entities ->
            entities.map { it.toModel() }
        }
    }

    fun getRecipesByTexture(texture: String): Flow<List<Recipe>> {
        return recipeDao.getRecipesByTexture(texture).map { entities ->
            entities.map { it.toModel() }
        }
    }

    fun searchRecipes(query: String): Flow<List<Recipe>> {
        return recipeDao.searchRecipes(query).map { entities ->
            entities.map { it.toModel() }
        }
    }

    private fun RecipeEntity.toModel(): Recipe {
        val stringListType = object : TypeToken<List<String>>() {}.type
        val ingredientListType = object : TypeToken<List<RecipeIngredient>>() {}.type
        return Recipe(
            id = id,
            name = name,
            suitableMonthMin = suitableMonthMin,
            suitableMonthMax = suitableMonthMax,
            textureLevel = textureLevel,
            mealType = mealType,
            sceneTags = gson.fromJson(sceneTags, stringListType),
            ingredientsList = gson.fromJson(ingredientsList, ingredientListType),
            steps = gson.fromJson(steps, stringListType),
            prepTime = prepTime,
            cookTime = cookTime,
            nutritionEstimate = nutritionEstimate,
            allergenAlert = allergenAlert,
            sourceRating = sourceRating
        )
    }
}
