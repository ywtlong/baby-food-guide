package com.babyfood.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.babyfood.data.database.entity.AllergenEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AllergenDao {
    @Query("SELECT * FROM allergens ORDER BY name ASC")
    fun getAllAllergens(): Flow<List<AllergenEntity>>

    @Query("SELECT * FROM allergens WHERE allergen_id = :id")
    suspend fun getAllergenById(id: String): AllergenEntity?

    @Query("SELECT * FROM allergens WHERE category = :category ORDER BY name ASC")
    fun getAllergensByCategory(category: String): Flow<List<AllergenEntity>>

    @Query("SELECT * FROM allergens WHERE risk_level = :riskLevel ORDER BY name ASC")
    fun getAllergensByRiskLevel(riskLevel: String): Flow<List<AllergenEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(allergens: List<AllergenEntity>)

    @Query("SELECT COUNT(*) FROM allergens")
    suspend fun getCount(): Int
}
