package com.babyfood.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.babyfood.data.database.entity.RecipeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
    @Query("SELECT * FROM recipes ORDER BY name ASC")
    fun getAllRecipes(): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE id = :id")
    suspend fun getRecipeById(id: String): RecipeEntity?

    @Query("SELECT * FROM recipes WHERE suitable_month_min <= :month AND suitable_month_max >= :month ORDER BY name ASC")
    fun getRecipesByMonth(month: Int): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE texture_level = :texture ORDER BY name ASC")
    fun getRecipesByTexture(texture: String): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE meal_type = :mealType ORDER BY name ASC")
    fun getRecipesByMealType(mealType: String): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchRecipes(query: String): Flow<List<RecipeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(recipes: List<RecipeEntity>)

    @Query("SELECT COUNT(*) FROM recipes")
    suspend fun getCount(): Int
}
