package com.babyfood.data.model

data class FeedingRecord(
    val id: Long = 0,
    val babyId: Long,
    val date: String,
    val ingredientId: String?,
    val recipeId: String?,
    val reaction: String,
    val reactionDetail: String?,
    val photoPath: String?,
    val notes: String?,
    val createdAt: Long
)
