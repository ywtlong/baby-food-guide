package com.babyfood.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.babyfood.data.database.entity.IngredientEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IngredientDao {
    @Query("SELECT * FROM ingredients ORDER BY name_zh ASC")
    fun getAllIngredients(): Flow<List<IngredientEntity>>

    @Query("SELECT * FROM ingredients WHERE id = :id")
    suspend fun getIngredientById(id: String): IngredientEntity?

    @Query("SELECT * FROM ingredients WHERE category = :category ORDER BY name_zh ASC")
    fun getIngredientsByCategory(category: String): Flow<List<IngredientEntity>>

    @Query("SELECT * FROM ingredients WHERE min_month <= :month AND max_month >= :month ORDER BY name_zh ASC")
    fun getIngredientsByMonth(month: Int): Flow<List<IngredientEntity>>

    @Query("SELECT * FROM ingredients WHERE allergen_risk = :risk ORDER BY name_zh ASC")
    fun getIngredientsByAllergenRisk(risk: String): Flow<List<IngredientEntity>>

    @Query("SELECT * FROM ingredients WHERE name_zh LIKE '%' || :query || '%' OR name_en LIKE '%' || :query || '%' ORDER BY name_zh ASC")
    fun searchIngredients(query: String): Flow<List<IngredientEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(ingredients: List<IngredientEntity>)

    @Query("SELECT COUNT(*) FROM ingredients")
    suspend fun getCount(): Int
}
