package com.babyfood.data.model

data class Allergen(
    val allergenId: String,
    val name: String,
    val nameEn: String,
    val category: String,
    val prevalencePercent: Float,
    val riskLevel: String,
    val introMonthSuggest: Int,
    val introStrategy: String,
    val allergenComponents: List<String>,
    val crossReactions: List<String>,
    val typicalSymptoms: List<String>,
    val emergencySigns: List<String>,
    val management: String,
    val sourceRating: String
)
