package com.babyfood.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "knowledge_cards")
data class KnowledgeCardEntity(
    @PrimaryKey @ColumnInfo(name = "card_id") val cardId: String,
    val title: String,
    val category: String,
    val priority: String,
    @ColumnInfo(name = "content_summary") val contentSummary: String,
    @ColumnInfo(name = "key_points") val keyPoints: String,
    @ColumnInfo(name = "recommended_foods") val recommendedFoods: String,
    @ColumnInfo(name = "source_rating") val sourceRating: String
)
