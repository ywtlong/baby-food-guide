package com.babyfood.data.model

data class KnowledgeCard(
    val cardId: String,
    val title: String,
    val category: String,
    val priority: String,
    val contentSummary: String,
    val keyPoints: List<String>,
    val recommendedFoods: List<String>,
    val sourceRating: String
)
