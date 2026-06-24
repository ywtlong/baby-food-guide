package com.babyfood.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "allergens")
data class AllergenEntity(
    @PrimaryKey @ColumnInfo(name = "allergen_id") val allergenId: String,
    val name: String,
    @ColumnInfo(name = "name_en") val nameEn: String,
    val category: String,
    @ColumnInfo(name = "prevalence_percent") val prevalencePercent: Float,
    @ColumnInfo(name = "risk_level") val riskLevel: String,
    @ColumnInfo(name = "intro_month_suggest") val introMonthSuggest: Int,
    @ColumnInfo(name = "intro_strategy") val introStrategy: String,
    @ColumnInfo(name = "allergen_components") val allergenComponents: String,
    @ColumnInfo(name = "cross_reactions") val crossReactions: String,
    @ColumnInfo(name = "typical_symptoms") val typicalSymptoms: String,
    @ColumnInfo(name = "emergency_signs") val emergencySigns: String,
    val management: String,
    @ColumnInfo(name = "source_rating") val sourceRating: String
)
