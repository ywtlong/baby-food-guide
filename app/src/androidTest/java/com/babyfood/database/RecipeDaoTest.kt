package com.babyfood.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.babyfood.data.database.BabyFoodDatabase
import com.babyfood.data.database.dao.RecipeDao
import com.babyfood.data.database.entity.RecipeEntity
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
 * RecipeDao 集成测试
 * 使用 Room 内存数据库测试 DAO 操作
 */
@RunWith(AndroidJUnit4::class)
class RecipeDaoTest {

    private lateinit var database: BabyFoodDatabase
    private lateinit var recipeDao: RecipeDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            BabyFoodDatabase::class.java
        ).allowMainThreadQueries().build()
        recipeDao = database.recipeDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    // ==================== insertAll 测试 ====================

    @Test
    fun `insertAll should insert recipes correctly`() = runTest {
        // Given
        val recipes = listOf(
            createTestRecipeEntity("1", "胡萝卜泥"),
            createTestRecipeEntity("2", "南瓜泥")
        )

        // When
        recipeDao.insertAll(recipes)
        val count = recipeDao.getCount()

        // Then
        assertEquals(2, count)
    }

    @Test
    fun `insertAll should replace existing recipes on conflict`() = runTest {
        // Given
        val recipe1 = createTestRecipeEntity("1", "胡萝卜泥")
        val recipe2 = createTestRecipeEntity("1", "南瓜泥") // Same ID

        // When
        recipeDao.insertAll(listOf(recipe1))
        recipeDao.insertAll(listOf(recipe2))
        val result = recipeDao.getRecipeById("1")

        // Then
        assertEquals("南瓜泥", result?.name)
        assertEquals(1, recipeDao.getCount())
    }

    @Test
    fun `insertAll should handle empty list`() = runTest {
        // Given
        val emptyList = emptyList<RecipeEntity>()

        // When
        recipeDao.insertAll(emptyList)
        val count = recipeDao.getCount()

        // Then
        assertEquals(0, count)
    }

    // ==================== getAllRecipes 测试 ====================

    @Test
    fun `getAllRecipes should return empty list when no data`() = runTest {
        // When
        val result = recipeDao.getAllRecipes().first()

        // Then
        assertEquals(0, result.size)
    }

    @Test
    fun `getAllRecipes should return all recipes sorted by name`() = runTest {
        // Given
        val recipes = listOf(
            createTestRecipeEntity("1", "南瓜泥"),
            createTestRecipeEntity("2", "胡萝卜泥"),
            createTestRecipeEntity("3", "苹果泥")
        )
        recipeDao.insertAll(recipes)

        // When
        val result = recipeDao.getAllRecipes().first()

        // Then
        assertEquals(3, result.size)
        assertEquals("苹果泥", result[0].name) // Alphabetically sorted
        assertEquals("南瓜泥", result[1].name)
        assertEquals("胡萝卜泥", result[2].name)
    }

    // ==================== getRecipeById 测试 ====================

    @Test
    fun `getRecipeById should return recipe when found`() = runTest {
        // Given
        val recipe = createTestRecipeEntity("test-id", "胡萝卜泥")
        recipeDao.insertAll(listOf(recipe))

        // When
        val result = recipeDao.getRecipeById("test-id")

        // Then
        assertNotNull(result)
        assertEquals("test-id", result?.id)
        assertEquals("胡萝卜泥", result?.name)
    }

    @Test
    fun `getRecipeById should return null when not found`() = runTest {
        // When
        val result = recipeDao.getRecipeById("nonexistent")

        // Then
        assertNull(result)
    }

    @Test
    fun `getRecipeById should handle empty id`() = runTest {
        // When
        val result = recipeDao.getRecipeById("")

        // Then
        assertNull(result)
    }

    // ==================== getRecipesByMonth 测试 ====================

    @Test
    fun `getRecipesByMonth should return recipes within month range`() = runTest {
        // Given
        val recipes = listOf(
            createTestRecipeEntity("1", "米粉糊", suitableMonthMin = 6, suitableMonthMax = 8),
            createTestRecipeEntity("2", "胡萝卜泥", suitableMonthMin = 6, suitableMonthMax = 12),
            createTestRecipeEntity("3", "蔬菜粥", suitableMonthMin = 10, suitableMonthMax = 12)
        )
        recipeDao.insertAll(recipes)

        // When - Query for month 7
        val result = recipeDao.getRecipesByMonth(7).first()

        // Then
        assertEquals(2, result.size) // Rice paste and carrot puree are suitable for month 7
    }

    @Test
    fun `getRecipesByMonth should return empty list for month with no recipes`() = runTest {
        // Given
        val recipe = createTestRecipeEntity("1", "胡萝卜泥", suitableMonthMin = 6, suitableMonthMax = 12)
        recipeDao.insertAll(listOf(recipe))

        // When - Query for month 1
        val result = recipeDao.getRecipesByMonth(1).first()

        // Then
        assertEquals(0, result.size)
    }

    @Test
    fun `getRecipesByMonth should handle edge cases`() = runTest {
        // Given
        val recipes = listOf(
            createTestRecipeEntity("1", "米粉糊", suitableMonthMin = 6, suitableMonthMax = 6)
        )
        recipeDao.insertAll(recipes)

        // When - Query for exact boundary month
        val result = recipeDao.getRecipesByMonth(6).first()

        // Then
        assertEquals(1, result.size)
    }

    @Test
    fun `getRecipesByMonth should handle month 12`() = runTest {
        // Given
        val recipes = listOf(
            createTestRecipeEntity("1", "蔬菜粥", suitableMonthMin = 10, suitableMonthMax = 12),
            createTestRecipeEntity("2", "肉末粥", suitableMonthMin = 12, suitableMonthMax = 15)
        )
        recipeDao.insertAll(recipes)

        // When
        val result = recipeDao.getRecipesByMonth(12).first()

        // Then
        assertEquals(2, result.size)
    }

    // ==================== getRecipesByTexture 测试 ====================

    @Test
    fun `getRecipesByTexture should return recipes with matching texture`() = runTest {
        // Given
        val recipes = listOf(
            createTestRecipeEntity("1", "胡萝卜泥", textureLevel = "T1"),
            createTestRecipeEntity("2", "南瓜碎末", textureLevel = "T2"),
            createTestRecipeEntity("3", "苹果泥", textureLevel = "T1")
        )
        recipeDao.insertAll(recipes)

        // When
        val result = recipeDao.getRecipesByTexture("T1").first()

        // Then
        assertEquals(2, result.size)
        assertEquals("T1", result[0].textureLevel)
    }

    @Test
    fun `getRecipesByTexture should return empty list for unknown texture`() = runTest {
        // Given
        val recipe = createTestRecipeEntity("1", "胡萝卜泥", textureLevel = "T1")
        recipeDao.insertAll(listOf(recipe))

        // When
        val result = recipeDao.getRecipesByTexture("T99").first()

        // Then
        assertEquals(0, result.size)
    }

    @Test
    fun `getRecipesByTexture should handle all texture levels`() = runTest {
        // Given
        val recipes = listOf(
            createTestRecipeEntity("1", "泥糊", textureLevel = "T1"),
            createTestRecipeEntity("2", "碎末", textureLevel = "T2"),
            createTestRecipeEntity("3", "小颗粒", textureLevel = "T3"),
            createTestRecipeEntity("4", "大颗粒", textureLevel = "T4"),
            createTestRecipeEntity("5", "块状", textureLevel = "T5")
        )
        recipeDao.insertAll(recipes)

        // When & Then
        assertEquals(1, recipeDao.getRecipesByTexture("T1").first().size)
        assertEquals(1, recipeDao.getRecipesByTexture("T2").first().size)
        assertEquals(1, recipeDao.getRecipesByTexture("T3").first().size)
        assertEquals(1, recipeDao.getRecipesByTexture("T4").first().size)
        assertEquals(1, recipeDao.getRecipesByTexture("T5").first().size)
    }

    // ==================== getRecipesByMealType 测试 ====================

    @Test
    fun `getRecipesByMealType should return recipes with matching meal type`() = runTest {
        // Given
        val recipes = listOf(
            createTestRecipeEntity("1", "早餐粥", mealType = "早餐"),
            createTestRecipeEntity("2", "午餐蔬菜", mealType = "午餐"),
            createTestRecipeEntity("3", "早餐水果泥", mealType = "早餐")
        )
        recipeDao.insertAll(recipes)

        // When
        val result = recipeDao.getRecipesByMealType("早餐").first()

        // Then
        assertEquals(2, result.size)
    }

    @Test
    fun `getRecipesByMealType should return empty list for unknown meal type`() = runTest {
        // Given
        val recipe = createTestRecipeEntity("1", "胡萝卜泥", mealType = "主食")
        recipeDao.insertAll(listOf(recipe))

        // When
        val result = recipeDao.getRecipesByMealType("unknown").first()

        // Then
        assertEquals(0, result.size)
    }

    // ==================== searchRecipes 测试 ====================

    @Test
    fun `searchRecipes should return matching recipes`() = runTest {
        // Given
        val recipes = listOf(
            createTestRecipeEntity("1", "胡萝卜泥"),
            createTestRecipeEntity("2", "南瓜泥")
        )
        recipeDao.insertAll(recipes)

        // When
        val result = recipeDao.searchRecipes("胡萝卜").first()

        // Then
        assertEquals(1, result.size)
        assertEquals("胡萝卜泥", result[0].name)
    }

    @Test
    fun `searchRecipes should return empty list for no matches`() = runTest {
        // Given
        val recipe = createTestRecipeEntity("1", "胡萝卜泥")
        recipeDao.insertAll(listOf(recipe))

        // When
        val result = recipeDao.searchRecipes("nonexistent").first()

        // Then
        assertEquals(0, result.size)
    }

    @Test
    fun `searchRecipes should handle empty query`() = runTest {
        // Given
        val recipe = createTestRecipeEntity("1", "胡萝卜泥")
        recipeDao.insertAll(listOf(recipe))

        // When
        val result = recipeDao.searchRecipes("").first()

        // Then
        assertEquals(1, result.size)
    }

    @Test
    fun `searchRecipes should handle partial match`() = runTest {
        // Given
        val recipes = listOf(
            createTestRecipeEntity("1", "胡萝卜泥"),
            createTestRecipeEntity("2", "胡萝卜粥"),
            createTestRecipeEntity("3", "南瓜泥")
        )
        recipeDao.insertAll(recipes)

        // When
        val result = recipeDao.searchRecipes("胡萝卜").first()

        // Then
        assertEquals(2, result.size)
    }

    // ==================== getCount 测试 ====================

    @Test
    fun `getCount should return 0 for empty database`() = runTest {
        // When
        val count = recipeDao.getCount()

        // Then
        assertEquals(0, count)
    }

    @Test
    fun `getCount should return correct count after insert`() = runTest {
        // Given
        val recipes = listOf(
            createTestRecipeEntity("1", "胡萝卜泥"),
            createTestRecipeEntity("2", "南瓜泥"),
            createTestRecipeEntity("3", "苹果泥")
        )
        recipeDao.insertAll(recipes)

        // When
        val count = recipeDao.getCount()

        // Then
        assertEquals(3, count)
    }

    // ==================== 辅助方法 ====================

    private fun createTestRecipeEntity(
        id: String,
        name: String,
        suitableMonthMin: Int = 6,
        suitableMonthMax: Int = 12,
        textureLevel: String = "T1",
        mealType: String = "主食"
    ): RecipeEntity {
        return RecipeEntity(
            id = id,
            name = name,
            suitableMonthMin = suitableMonthMin,
            suitableMonthMax = suitableMonthMax,
            textureLevel = textureLevel,
            mealType = mealType,
            sceneTags = "[\"早餐\"]",
            ingredientsList = "[{\"name\":\"胡萝卜\",\"amount\":\"50g\"}]",
            steps = "[\"蒸熟\",\"打泥\"]",
            prepTime = 10,
            cookTime = 20,
            nutritionEstimate = "热量: 100kcal",
            allergenAlert = "无",
            sourceRating = "A"
        )
    }
}