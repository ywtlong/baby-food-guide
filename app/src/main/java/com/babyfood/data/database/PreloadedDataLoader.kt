package com.babyfood.data.database

import android.content.Context
import android.util.Log
import com.babyfood.data.database.dao.AllergenDao
import com.babyfood.data.database.dao.IngredientDao
import com.babyfood.data.database.dao.KnowledgeCardDao
import com.babyfood.data.database.dao.RecipeDao
import com.babyfood.data.database.entity.AllergenEntity
import com.babyfood.data.database.entity.IngredientEntity
import com.babyfood.data.database.entity.KnowledgeCardEntity
import com.babyfood.data.database.entity.RecipeEntity
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreloadedDataLoader @Inject constructor(
    @ApplicationContext private val context: Context,
    private val ingredientDao: IngredientDao,
    private val recipeDao: RecipeDao,
    private val knowledgeCardDao: KnowledgeCardDao,
    private val allergenDao: AllergenDao,
    private val gson: Gson
) {
    companion object {
        private const val TAG = "PreloadedDataLoader"
        private var hasLoaded = false
    }

    suspend fun loadPreloadedDataIfNeeded() = withContext(Dispatchers.IO) {
        if (hasLoaded) {
            return@withContext
        }
        
        try {
            val ingredientCount = ingredientDao.getCount()
            val recipeCount = recipeDao.getCount()
            val knowledgeCount = knowledgeCardDao.getCount()
            val allergenCount = allergenDao.getCount()
            
            if (ingredientCount > 0 && recipeCount > 0 && knowledgeCount > 0 && allergenCount > 0) {
                hasLoaded = true
                return@withContext
            }
            
            if (ingredientCount == 0) {
                loadIngredients()
            }
            
            if (recipeCount == 0) {
                loadRecipes()
            }
            
            if (knowledgeCount == 0) {
                loadKnowledgeCards()
            }
            
            if (allergenCount == 0) {
                loadAllergens()
            }
            
            hasLoaded = true
        } catch (e: Exception) {
            Log.e(TAG, "Error loading preloaded data", e)
        }
    }

    private suspend fun loadIngredients() {
        Log.d(TAG, "Loading ingredients from JSON...")
        try {
            val json = context.assets.open("ingredients.json").bufferedReader().use { it.readText() }
            val jsonObject = gson.fromJson(json, JsonObject::class.java)
            val dataArray = jsonObject.getAsJsonArray("data")
            val ingredients: List<IngredientJson> = gson.fromJson(dataArray, object : TypeToken<List<IngredientJson>>() {}.type)
            Log.d(TAG, "Parsed ${ingredients.size} ingredients from JSON")
            val entities = ingredients.map { it.toEntity() }
            ingredientDao.insertAll(entities)
            Log.d(TAG, "Successfully inserted ${entities.size} ingredients into database")
        } catch (e: Exception) {
            Log.e(TAG, "Error loading ingredients", e)
        }
    }

    private suspend fun loadRecipes() {
        Log.d(TAG, "Loading recipes from JSON...")
        try {
            val json = context.assets.open("recipes.json").bufferedReader().use { it.readText() }
            val jsonObject = gson.fromJson(json, JsonObject::class.java)
            val dataArray = jsonObject.getAsJsonArray("data")
            val recipes: List<RecipeJson> = gson.fromJson(dataArray, object : TypeToken<List<RecipeJson>>() {}.type)
            Log.d(TAG, "Parsed ${recipes.size} recipes from JSON")
            val entities = recipes.map { it.toEntity() }
            recipeDao.insertAll(entities)
            Log.d(TAG, "Successfully inserted ${entities.size} recipes into database")
        } catch (e: Exception) {
            Log.e(TAG, "Error loading recipes", e)
        }
    }

    private suspend fun loadKnowledgeCards() {
        Log.d(TAG, "Loading knowledge cards from JSON...")
        try {
            val json = context.assets.open("knowledge_cards.json").bufferedReader().use { it.readText() }
            val jsonObject = gson.fromJson(json, JsonObject::class.java)
            val dataArray = jsonObject.getAsJsonArray("data")
            val cards: List<KnowledgeCardJson> = gson.fromJson(dataArray, object : TypeToken<List<KnowledgeCardJson>>() {}.type)
            Log.d(TAG, "Parsed ${cards.size} knowledge cards from JSON")
            val entities = cards.map { it.toEntity() }
            knowledgeCardDao.insertAll(entities)
            Log.d(TAG, "Successfully inserted ${entities.size} knowledge cards into database")
        } catch (e: Exception) {
            Log.e(TAG, "Error loading knowledge cards", e)
        }
    }

    private suspend fun loadAllergens() {
        Log.d(TAG, "Loading allergens from JSON...")
        try {
            val json = context.assets.open("allergens.json").bufferedReader().use { it.readText() }
            val jsonObject = gson.fromJson(json, JsonObject::class.java)
            val dataArray = jsonObject.getAsJsonArray("data")
            val allergens: List<AllergenJson> = gson.fromJson(dataArray, object : TypeToken<List<AllergenJson>>() {}.type)
            Log.d(TAG, "Parsed ${allergens.size} allergens from JSON")
            val entities = allergens.map { it.toEntity() }
            allergenDao.insertAll(entities)
            Log.d(TAG, "Successfully inserted ${entities.size} allergens into database")
        } catch (e: Exception) {
            Log.e(TAG, "Error loading allergens", e)
        }
    }

    // JSON数据模型 - 使用snake_case匹配JSON字段名
    data class IngredientJson(
        val id: String,
        val name_zh: String,
        val name_en: String,
        val category: String,
        val subcategory: String?,
        val min_month: Int,
        val max_month: Int,
        val intro_month_suggest: Int,
        val texture_stage: String,
        val texture_adapt: List<String>,
        val allergen_risk: String,
        val allergen_type: String?,
        val iron_mg_per100g: Float,
        val zinc_mg_per100g: Float,
        val calcium_mg_per100g: Float,
        val protein_g_per100g: Float,
        val nutrition_highlight: String,
        val intro_tips: String,
        val prep_caution: String,
        val choke_risk: Boolean,
        val source_rating: String,
        val verify_status: String
    ) {
        fun toEntity() = IngredientEntity(
            id = id,
            nameZh = name_zh,
            nameEn = name_en,
            category = category,
            subcategory = subcategory,
            minMonth = min_month,
            maxMonth = max_month,
            introMonthSuggest = intro_month_suggest,
            textureStage = texture_stage,
            textureAdapt = Gson().toJson(texture_adapt),
            allergenRisk = allergen_risk,
            allergenType = allergen_type,
            ironMgPer100g = iron_mg_per100g,
            zincMgPer100g = zinc_mg_per100g,
            calciumMgPer100g = calcium_mg_per100g,
            proteinGPer100g = protein_g_per100g,
            nutritionHighlight = nutrition_highlight,
            introTips = intro_tips,
            prepCaution = prep_caution,
            chokeRisk = choke_risk,
            sourceRating = source_rating,
            verifyStatus = verify_status
        )
    }

    data class RecipeJson(
        val id: String,
        val name: String,
        val suitable_month_min: Int,
        val suitable_month_max: Int,
        val texture_level: String,
        val meal_type: String,
        val scene_tags: List<String>,
        val ingredients_list: List<IngredientItemJson>,
        val steps: List<String>,
        val prep_time: Int,
        val cook_time: Int,
        val nutrition_estimate: String,
        val allergen_alert: String,
        val source_rating: String
    ) {
        fun toEntity() = RecipeEntity(
            id = id,
            name = name,
            suitableMonthMin = suitable_month_min,
            suitableMonthMax = suitable_month_max,
            textureLevel = texture_level,
            mealType = meal_type,
            sceneTags = Gson().toJson(scene_tags),
            ingredientsList = Gson().toJson(ingredients_list),
            steps = Gson().toJson(steps),
            prepTime = prep_time,
            cookTime = cook_time,
            nutritionEstimate = nutrition_estimate,
            allergenAlert = allergen_alert,
            sourceRating = source_rating
        )
    }

    data class IngredientItemJson(
        val name: String,
        val amount: String
    )

    data class KnowledgeCardJson(
        val card_id: String,
        val title: String,
        val category: String,
        val priority: String,
        val content_summary: String,
        val key_points: List<String>,
        val recommended_foods: List<String>,
        val source_rating: String
    ) {
        fun toEntity() = KnowledgeCardEntity(
            cardId = card_id,
            title = title,
            category = category,
            priority = priority,
            contentSummary = content_summary,
            keyPoints = Gson().toJson(key_points),
            recommendedFoods = Gson().toJson(recommended_foods),
            sourceRating = source_rating
        )
    }

    data class AllergenJson(
        val allergen_id: String,
        val name: String,
        val name_en: String,
        val category: String,
        val prevalence_children_percent: Float,
        val risk_level: String,
        val intro_month_suggest: Int,
        val intro_strategy: String,
        val allergen_components: List<String>,
        val cross_reactions: List<String>,
        val typical_symptoms: List<String>,
        val emergency_signs: List<String>,
        val management: String,
        val source_rating: String
    ) {
        fun toEntity() = AllergenEntity(
            allergenId = allergen_id,
            name = name,
            nameEn = name_en,
            category = category,
            prevalencePercent = prevalence_children_percent,
            riskLevel = risk_level,
            introMonthSuggest = intro_month_suggest,
            introStrategy = intro_strategy,
            allergenComponents = Gson().toJson(allergen_components),
            crossReactions = Gson().toJson(cross_reactions),
            typicalSymptoms = Gson().toJson(typical_symptoms),
            emergencySigns = Gson().toJson(emergency_signs),
            management = management,
            sourceRating = source_rating
        )
    }
}
