package com.babyfood.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feeding_records")
data class FeedingRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "baby_id") val babyId: Long,
    val date: String,
    @ColumnInfo(name = "ingredient_id") val ingredientId: String?,
    @ColumnInfo(name = "recipe_id") val recipeId: String?,
    val reaction: String,
    @ColumnInfo(name = "reaction_detail") val reactionDetail: String?,
    @ColumnInfo(name = "photo_path") val photoPath: String?,
    val notes: String?,
    @ColumnInfo(name = "created_at") val createdAt: Long
)
