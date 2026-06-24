package com.babyfood.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.babyfood.data.database.dao.AllergenDao
import com.babyfood.data.database.dao.BabyProfileDao
import com.babyfood.data.database.dao.FeedingRecordDao
import com.babyfood.data.database.dao.IngredientDao
import com.babyfood.data.database.dao.KnowledgeCardDao
import com.babyfood.data.database.dao.RecipeDao
import com.babyfood.data.database.entity.AllergenEntity
import com.babyfood.data.database.entity.BabyProfileEntity
import com.babyfood.data.database.entity.FeedingRecordEntity
import com.babyfood.data.database.entity.IngredientEntity
import com.babyfood.data.database.entity.KnowledgeCardEntity
import com.babyfood.data.database.entity.RecipeEntity

@Database(
    entities = [
        IngredientEntity::class,
        RecipeEntity::class,
        FeedingRecordEntity::class,
        BabyProfileEntity::class,
        KnowledgeCardEntity::class,
        AllergenEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class BabyFoodDatabase : RoomDatabase() {
    abstract fun ingredientDao(): IngredientDao
    abstract fun recipeDao(): RecipeDao
    abstract fun feedingRecordDao(): FeedingRecordDao
    abstract fun babyProfileDao(): BabyProfileDao
    abstract fun knowledgeCardDao(): KnowledgeCardDao
    abstract fun allergenDao(): AllergenDao
}
