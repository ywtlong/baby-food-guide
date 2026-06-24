package com.babyfood.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: String,
    val name: String,
    @ColumnInfo(name = "suitable_month_min") val suitableMonthMin: Int,
    @ColumnInfo(name = "suitable_month_max") val suitableMonthMax: Int,
    @ColumnInfo(name = "texture_level") val textureLevel: String,
    @ColumnInfo(name = "meal_type") val mealType: String,
    @ColumnInfo(name = "scene_tags") val sceneTags: String,
    @ColumnInfo(name = "ingredients_list") val ingredientsList: String,
    val steps: String,
    @ColumnInfo(name = "prep_time") val prepTime: Int,
    @ColumnInfo(name = "cook_time") val cookTime: Int,
    @ColumnInfo(name = "nutrition_estimate") val nutritionEstimate: String,
    @ColumnInfo(name = "allergen_alert") val allergenAlert: String,
    @ColumnInfo(name = "source_rating") val sourceRating: String
)
