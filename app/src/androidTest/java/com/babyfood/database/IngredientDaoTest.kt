package com.babyfood.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.babyfood.data.database.BabyFoodDatabase
import com.babyfood.data.database.dao.IngredientDao
import com.babyfood.data.database.entity.IngredientEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * IngredientDao 集成测试
 * 使用 Room 内存数据库测试 DAO 操作
 */
@RunWith(AndroidJUnit4::class)
class IngredientDaoTest {

    private lateinit var database: BabyFoodDatabase
    private lateinit var ingredientDao: IngredientDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            BabyFoodDatabase::class.java
        ).allowMainThreadQueries().build()
        ingredientDao = database.ingredientDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    // ==================== insertAll 测试 ====================

    @Test
    fun `insertAll should insert ingredients correctly`() = runTest {
        // Given
        val ingredients = listOf(
            createTestIngredientEntity("1", "胡萝卜", "Carrot"),
            createTestIngredientEntity("2", "南瓜", "Pumpkin")
        )

        // When
        ingredientDao.insertAll(ingredients)
        val count = ingredientDao.getCount()

        // Then
        assertEquals(2, count)
    }

    @Test
    fun `insertAll should replace existing ingredients on conflict`() = runTest {
        // Given
        val ingredient1 = createTestIngredientEntity("1", "胡萝卜", "Carrot")
        val ingredient2 = createTestIngredientEntity("1", "南瓜", "Pumpkin") // Same ID

        // When
        ingredientDao.insertAll(listOf(ingredient1))
        ingredientDao.insertAll(listOf(ingredient2))
        val result = ingredientDao.getIngredientById("1")

        // Then
        assertEquals("南瓜", result?.nameZh)
        assertEquals(1, ingredientDao.getCount())
    }

    @Test
    fun `insertAll should handle empty list`() = runTest {
        // Given
        val emptyList = emptyList<IngredientEntity>()

        // When
        ingredientDao.insertAll(emptyList)
        val count = ingredientDao.getCount()

        // Then
        assertEquals(0, count)
    }

    // ==================== getAllIngredients 测试 ====================

    @Test
    fun `getAllIngredients should return empty list when no data`() = runTest {
        // When
        val result = ingredientDao.getAllIngredients().first()

        // Then
        assertEquals(0, result.size)
    }

    @Test
    fun `getAllIngredients should return all ingredients sorted by name`() = runTest {
        // Given
        val ingredients = listOf(
            createTestIngredientEntity("1", "南瓜", "Pumpkin"),
            createTestIngredientEntity("2", "胡萝卜", "Carrot"),
            createTestIngredientEntity("3", "苹果", "Apple")
        )
        ingredientDao.insertAll(ingredients)

        // When
        val result = ingredientDao.getAllIngredients().first()

        // Then
        assertEquals(3, result.size)
        assertEquals("苹果", result[0].nameZh) // Alphabetically sorted
        assertEquals("南瓜", result[1].nameZh)
        assertEquals("胡萝卜", result[2].nameZh)
    }

    // ==================== getIngredientById 测试 ====================

    @Test
    fun `getIngredientById should return ingredient when found`() = runTest {
        // Given
        val ingredient = createTestIngredientEntity("test-id", "胡萝卜", "Carrot")
        ingredientDao.insertAll(listOf(ingredient))

        // When
        val result = ingredientDao.getIngredientById("test-id")

        // Then
        assertNotNull(result)
        assertEquals("test-id", result?.id)
        assertEquals("胡萝卜", result?.nameZh)
    }

    @Test
    fun `getIngredientById should return null when not found`() = runTest {
        // When
        val result = ingredientDao.getIngredientById("nonexistent")

        // Then
        assertNull(result)
    }

    @Test
    fun `getIngredientById should handle empty id`() = runTest {
        // When
        val result = ingredientDao.getIngredientById("")

        // Then
        assertNull(result)
    }

    // ==================== getIngredientsByCategory 测试 ====================

    @Test
    fun `getIngredientsByCategory should return filtered ingredients`() = runTest {
        // Given
        val ingredients = listOf(
            createTestIngredientEntity("1", "胡萝卜", "Carrot", category = "vegetables"),
            createTestIngredientEntity("2", "苹果", "Apple", category = "fruits"),
            createTestIngredientEntity("3", "南瓜", "Pumpkin", category = "vegetables")
        )
        ingredientDao.insertAll(ingredients)

        // When
        val result = ingredientDao.getIngredientsByCategory("vegetables").first()

        // Then
        assertEquals(2, result.size)
        assertEquals("vegetables", result[0].category)
    }

    @Test
    fun `getIngredientsByCategory should return empty list for unknown category`() = runTest {
        // Given
        val ingredient = createTestIngredientEntity("1", "胡萝卜", "Carrot", category = "vegetables")
        ingredientDao.insertAll(listOf(ingredient))

        // When
        val result = ingredientDao.getIngredientsByCategory("unknown").first()

        // Then
        assertEquals(0, result.size)
    }

    // ==================== getIngredientsByMonth 测试 ====================

    @Test
    fun `getIngredientsByMonth should return ingredients within month range`() = runTest {
        // Given
        val ingredients = listOf(
            createTestIngredientEntity("1", "米粉", "Rice Cereal", minMonth = 6, maxMonth = 8),
            createTestIngredientEntity("2", "胡萝卜", "Carrot", minMonth = 6, maxMonth = 12),
            createTestIngredientEntity("3", "牛肉", "Beef", minMonth = 8, maxMonth = 12)
        )
        ingredientDao.insertAll(ingredients)

        // When - Query for month 7
        val result = ingredientDao.getIngredientsByMonth(7).first()

        // Then
        assertEquals(2, result.size) // Rice Cereal and Carrot are suitable for month 7
    }

    @Test
    fun `getIngredientsByMonth should return empty list for month with no ingredients`() = runTest {
        // Given
        val ingredient = createTestIngredientEntity("1", "胡萝卜", "Carrot", minMonth = 6, maxMonth = 12)
        ingredientDao.insertAll(listOf(ingredient))

        // When - Query for month 1 (before any ingredient is suitable)
        val result = ingredientDao.getIngredientsByMonth(1).first()

        // Then
        assertEquals(0, result.size)
    }

    @Test
    fun `getIngredientsByMonth should handle edge cases`() = runTest {
        // Given
        val ingredients = listOf(
            createTestIngredientEntity("1", "米粉", "Rice Cereal", minMonth = 6, maxMonth = 6)
        )
        ingredientDao.insertAll(ingredients)

        // When - Query for exact boundary month
        val result = ingredientDao.getIngredientsByMonth(6).first()

        // Then
        assertEquals(1, result.size)
    }

    // ==================== getIngredientsByAllergenRisk 测试 ====================

    @Test
    fun `getIngredientsByAllergenRisk should return filtered ingredients`() = runTest {
        // Given
        val ingredients = listOf(
            createTestIngredientEntity("1", "胡萝卜", "Carrot", allergenRisk = "none"),
            createTestIngredientEntity("2", "鸡蛋", "Egg", allergenRisk = "high"),
            createTestIngredientEntity("3", "南瓜", "Pumpkin", allergenRisk = "none")
        )
        ingredientDao.insertAll(ingredients)

        // When
        val result = ingredientDao.getIngredientsByAllergenRisk("none").first()

        // Then
        assertEquals(2, result.size)
    }

    @Test
    fun `getIngredientsByAllergenRisk should return empty list for unknown risk`() = runTest {
        // Given
        val ingredient = createTestIngredientEntity("1", "胡萝卜", "Carrot", allergenRisk = "none")
        ingredientDao.insertAll(listOf(ingredient))

        // When
        val result = ingredientDao.getIngredientsByAllergenRisk("unknown").first()

        // Then
        assertEquals(0, result.size)
    }

    // ==================== searchIngredients 测试 ====================

    @Test
    fun `searchIngredients should return matching ingredients by Chinese name`() = runTest {
        // Given
        val ingredients = listOf(
            createTestIngredientEntity("1", "胡萝卜", "Carrot"),
            createTestIngredientEntity("2", "南瓜", "Pumpkin")
        )
        ingredientDao.insertAll(ingredients)

        // When
        val result = ingredientDao.searchIngredients("胡萝卜").first()

        // Then
        assertEquals(1, result.size)
        assertEquals("胡萝卜", result[0].nameZh)
    }

    @Test
    fun `searchIngredients should return empty list for no matches`() = runTest {
        // Given
        val ingredient = createTestIngredientEntity("1", "胡萝卜", "Carrot")
        ingredientDao.insertAll(listOf(ingredient))

        // When
        val result = ingredientDao.searchIngredients("nonexistent").first()

        // Then
        assertEquals(0, result.size)
    }

    @Test
    fun `searchIngredients should handle empty query`() = runTest {
        // Given
        val ingredient = createTestIngredientEntity("1", "胡萝卜", "Carrot")
        ingredientDao.insertAll(listOf(ingredient))

        // When
        val result = ingredientDao.searchIngredients("").first()

        // Then
        // Empty query should return all ingredients (LIKE '%' || '' || '%' matches everything)
        assertEquals(1, result.size)
    }

    // ==================== getCount 测试 ====================

    @Test
    fun `getCount should return 0 for empty database`() = runTest {
        // When
        val count = ingredientDao.getCount()

        // Then
        assertEquals(0, count)
    }

    @Test
    fun `getCount should return correct count after insert`() = runTest {
        // Given
        val ingredients = listOf(
            createTestIngredientEntity("1", "胡萝卜", "Carrot"),
            createTestIngredientEntity("2", "南瓜", "Pumpkin"),
            createTestIngredientEntity("3", "苹果", "Apple")
        )
        ingredientDao.insertAll(ingredients)

        // When
        val count = ingredientDao.getCount()

        // Then
        assertEquals(3, count)
    }

    // ==================== 辅助方法 ====================

    private fun createTestIngredientEntity(
        id: String,
        nameZh: String,
        nameEn: String,
        category: String = "vegetables",
        minMonth: Int = 6,
        maxMonth: Int = 12,
        allergenRisk: String = "none"
    ): IngredientEntity {
        return IngredientEntity(
            id = id,
            nameZh = nameZh,
            nameEn = nameEn,
            category = category,
            subcategory = null,
            minMonth = minMonth,
            maxMonth = maxMonth,
            introMonthSuggest = 6,
            textureStage = "T1",
            textureAdapt = "[\"T1\",\"T2\"]",
            allergenRisk = allergenRisk,
            allergenType = null,
            ironMgPer100g = 0.5f,
            zincMgPer100g = 0.3f,
            calciumMgPer100g = 30f,
            proteinGPer100g = 1f,
            nutritionHighlight = "富含维生素A",
            introTips = "蒸熟后打成泥",
            prepCaution = "注意去皮",
            chokeRisk = false,
            sourceRating = "A",
            verifyStatus = "verified"
        )
    }
}