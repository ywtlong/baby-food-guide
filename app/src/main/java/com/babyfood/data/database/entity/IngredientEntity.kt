package com.babyfood.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ingredients")
data class IngredientEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "name_zh") val nameZh: String,
    @ColumnInfo(name = "name_en") val nameEn: String,
    val category: String,
    val subcategory: String?,
    @ColumnInfo(name = "min_month") val minMonth: Int,
    @ColumnInfo(name = "max_month") val maxMonth: Int,
    @ColumnInfo(name = "intro_month_suggest") val introMonthSuggest: Int,
    @ColumnInfo(name = "texture_stage") val textureStage: String,
    @ColumnInfo(name = "texture_adapt") val textureAdapt: String,
    @ColumnInfo(name = "allergen_risk") val allergenRisk: String,
    @ColumnInfo(name = "allergen_type") val allergenType: String?,
    @ColumnInfo(name = "iron_mg_per_100g") val ironMgPer100g: Float,
    @ColumnInfo(name = "zinc_mg_per_100g") val zincMgPer100g: Float,
    @ColumnInfo(name = "calcium_mg_per_100g") val calciumMgPer100g: Float,
    @ColumnInfo(name = "protein_g_per_100g") val proteinGPer100g: Float,
    @ColumnInfo(name = "nutrition_highlight") val nutritionHighlight: String,
    @ColumnInfo(name = "intro_tips") val introTips: String,
    @ColumnInfo(name = "prep_caution") val prepCaution: String,
    @ColumnInfo(name = "choke_risk") val chokeRisk: Boolean,
    @ColumnInfo(name = "source_rating") val sourceRating: String,
    @ColumnInfo(name = "verify_status") val verifyStatus: String
)
