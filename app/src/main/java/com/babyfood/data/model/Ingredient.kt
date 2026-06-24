package com.babyfood.data.model

data class Ingredient(
    val id: String,
    val nameZh: String,
    val nameEn: String,
    val category: String,
    val subcategory: String?,
    val minMonth: Int,
    val maxMonth: Int,
    val introMonthSuggest: Int,
    val textureStage: String,
    val textureAdapt: List<String>,
    val allergenRisk: String,
    val allergenType: String?,
    val ironMgPer100g: Float,
    val zincMgPer100g: Float,
    val calciumMgPer100g: Float,
    val proteinGPer100g: Float,
    val nutritionHighlight: String,
    val introTips: String,
    val prepCaution: String,
    val chokeRisk: Boolean,
    val sourceRating: String,
    val verifyStatus: String
) {
    val imagePath: String
        get() = "images/ingredients/${id}_main.png"
    
    val imagePathWebp: String
        get() = "images/ingredients/${id}_main.webp"
}
