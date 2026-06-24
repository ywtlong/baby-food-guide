package com.babyfood.data.model

data class Recipe(
    val id: String,
    val name: String,
    val suitableMonthMin: Int,
    val suitableMonthMax: Int,
    val textureLevel: String,
    val mealType: String,
    val sceneTags: List<String>,
    val ingredientsList: List<RecipeIngredient>,
    val steps: List<String>,
    val prepTime: Int,
    val cookTime: Int,
    val nutritionEstimate: String,
    val allergenAlert: String,
    val sourceRating: String,
    val sourceRefs: List<String> = emptyList()
) {
    val imagePath: String
        get() = "images/recipes/${id}_final.png"
    
    val imagePathWebp: String
        get() = "images/recipes/${id}_final.webp"
    
    val totalTime: Int
        get() = prepTime + cookTime
}

data class RecipeIngredient(
    val name: String,
    val amount: String
)
