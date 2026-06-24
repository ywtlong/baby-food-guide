package com.babyfood.data.repository

import com.babyfood.data.database.dao.IngredientDao
import com.babyfood.data.database.entity.IngredientEntity
import com.babyfood.data.model.Ingredient
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IngredientRepository @Inject constructor(
    private val ingredientDao: IngredientDao,
    private val gson: Gson
) {
    fun getAllIngredients(): Flow<List<Ingredient>> {
        return ingredientDao.getAllIngredients().map { entities ->
            entities.map { it.toModel() }
        }
    }

    suspend fun getIngredientById(id: String): Ingredient? {
        return ingredientDao.getIngredientById(id)?.toModel()
    }

    fun getIngredientsByCategory(category: String): Flow<List<Ingredient>> {
        return ingredientDao.getIngredientsByCategory(category).map { entities ->
            entities.map { it.toModel() }
        }
    }

    fun getIngredientsByMonth(month: Int): Flow<List<Ingredient>> {
        return ingredientDao.getIngredientsByMonth(month).map { entities ->
            entities.map { it.toModel() }
        }
    }

    fun searchIngredients(query: String): Flow<List<Ingredient>> {
        return ingredientDao.searchIngredients(query).map { entities ->
            entities.map { it.toModel() }
        }
    }

    private fun IngredientEntity.toModel(): Ingredient {
        val textureAdaptType = object : TypeToken<List<String>>() {}.type
        return Ingredient(
            id = id,
            nameZh = nameZh,
            nameEn = nameEn,
            category = category,
            subcategory = subcategory,
            minMonth = minMonth,
            maxMonth = maxMonth,
            introMonthSuggest = introMonthSuggest,
            textureStage = textureStage,
            textureAdapt = gson.fromJson(textureAdapt, textureAdaptType),
            allergenRisk = allergenRisk,
            allergenType = allergenType,
            ironMgPer100g = ironMgPer100g,
            zincMgPer100g = zincMgPer100g,
            calciumMgPer100g = calciumMgPer100g,
            proteinGPer100g = proteinGPer100g,
            nutritionHighlight = nutritionHighlight,
            introTips = introTips,
            prepCaution = prepCaution,
            chokeRisk = chokeRisk,
            sourceRating = sourceRating,
            verifyStatus = verifyStatus
        )
    }
}
