package com.babyfood.repository

import com.babyfood.data.database.dao.RecipeDao
import com.babyfood.data.database.entity.RecipeEntity
import com.babyfood.data.repository.RecipeRepository
import com.google.gson.Gson
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/**
 * RecipeRepository 单元测试
 * 测试 RecipeRepository 与 Mock DAO 的交互
 */
class RecipeRepositoryTest {

    private lateinit var recipeDao: RecipeDao
    private lateinit var gson: Gson
    private lateinit var repository: RecipeRepository

    @Before
    fun setup() {
        recipeDao = mockk()
        gson = Gson()
        repository = RecipeRepository(recipeDao, gson)
    }

    // ==================== getAllRecipes 测试 ====================

    @Test
    fun `getAllRecipes should return empty list when DAO returns empty`() = runTest {
        // Given
        every { recipeDao.getAllRecipes() } returns flowOf(emptyList())

        // When
        val result = repository.getAllRecipes()

        // Then
        result.collect { recipes ->
            assertEquals(0, recipes.size)
        }
    }

    @Test
    fun `getAllRecipes should return mapped recipes when DAO returns data`() = runTest {
        // Given
        val entities = listOf(createTestRecipeEntity("1", "胡萝卜泥"))
        every { recipeDao.getAllRecipes() } returns flowOf(entities)

        // When
        val result = repository.getAllRecipes()

        // Then
        result.collect { recipes ->
            assertEquals(1, recipes.size)
            assertEquals("1", recipes[0].id)
            assertEquals("胡萝卜泥", recipes[0].name)
        }
    }

    @Test
    fun `getAllRecipes should return multiple recipes`() = runTest {
        // Given
        val entities = listOf(
            createTestRecipeEntity("1", "胡萝卜泥"),
            createTestRecipeEntity("2", "南瓜泥"),
            createTestRecipeEntity("3", "土豆泥")
        )
        every { recipeDao.getAllRecipes() } returns flowOf(entities)

        // When
        val result = repository.getAllRecipes()

        // Then
        result.collect { recipes ->
            assertEquals(3, recipes.size)
        }
    }

    // ==================== getRecipeById 测试 ====================

    @Test
    fun `getRecipeById should return recipe when found`() = runTest {
        // Given
        val entity = createTestRecipeEntity("1", "胡萝卜泥")
        coEvery { recipeDao.getRecipeById("1") } returns entity

        // When
        val result = repository.getRecipeById("1")

        // Then
        assertNotNull(result)
        assertEquals("1", result?.id)
        assertEquals("胡萝卜泥", result?.name)
    }

    @Test
    fun `getRecipeById should return null when not found`() = runTest {
        // Given
        coEvery { recipeDao.getRecipeById("nonexistent") } returns null

        // When
        val result = repository.getRecipeById("nonexistent")

        // Then
        assertNull(result)
    }

    @Test
    fun `getRecipeById should handle empty id`() = runTest {
        // Given
        coEvery { recipeDao.getRecipeById("") } returns null

        // When
        val result = repository.getRecipeById("")

        // Then
        assertNull(result)
    }

    // ==================== getRecipesByMonth 测试 ====================

    @Test
    fun `getRecipesByMonth should return recipes for valid month`() = runTest {
        // Given
        val entities = listOf(
            createTestRecipeEntity("1", "胡萝卜泥", suitableMonthMin = 6, suitableMonthMax = 8)
        )
        every { recipeDao.getRecipesByMonth(7) } returns flowOf(entities)

        // When
        val result = repository.getRecipesByMonth(7)

        // Then
        result.collect { recipes ->
            assertEquals(1, recipes.size)
        }
    }

    @Test
    fun `getRecipesByMonth should return empty list for month with no recipes`() = runTest {
        // Given
        every { recipeDao.getRecipesByMonth(1) } returns flowOf(emptyList())

        // When
        val result = repository.getRecipesByMonth(1)

        // Then
        result.collect { recipes ->
            assertEquals(0, recipes.size)
        }
    }

    @Test
    fun `getRecipesByMonth should handle edge case month 6`() = runTest {
        // Given
        val entities = listOf(
            createTestRecipeEntity("1", "米粉糊", suitableMonthMin = 6, suitableMonthMax = 8)
        )
        every { recipeDao.getRecipesByMonth(6) } returns flowOf(entities)

        // When
        val result = repository.getRecipesByMonth(6)

        // Then
        result.collect { recipes ->
            assertEquals(1, recipes.size)
        }
    }

    @Test
    fun `getRecipesByMonth should handle month 12`() = runTest {
        // Given
        val entities = listOf(
            createTestRecipeEntity("1", "蔬菜粥", suitableMonthMin = 10, suitableMonthMax = 12)
        )
        every { recipeDao.getRecipesByMonth(12) } returns flowOf(entities)

        // When
        val result = repository.getRecipesByMonth(12)

        // Then
        result.collect { recipes ->
            assertEquals(1, recipes.size)
        }
    }

    // ==================== getRecipesByTexture 测试 ====================

    @Test
    fun `getRecipesByTexture should return recipes for T1 texture`() = runTest {
        // Given
        val entities = listOf(
            createTestRecipeEntity("1", "胡萝卜泥", textureLevel = "T1")
        )
        every { recipeDao.getRecipesByTexture("T1") } returns flowOf(entities)

        // When
        val result = repository.getRecipesByTexture("T1")

        // Then
        result.collect { recipes ->
            assertEquals(1, recipes.size)
            assertEquals("T1", recipes[0].textureLevel)
        }
    }

    @Test
    fun `getRecipesByTexture should return empty list for unknown texture`() = runTest {
        // Given
        every { recipeDao.getRecipesByTexture("T99") } returns flowOf(emptyList())

        // When
        val result = repository.getRecipesByTexture("T99")

        // Then
        result.collect { recipes ->
            assertEquals(0, recipes.size)
        }
    }

    @Test
    fun `getRecipesByTexture should handle all texture levels`() = runTest {
        // Given - T2 texture
        val entities = listOf(
            createTestRecipeEntity("1", "碎末食物", textureLevel = "T2")
        )
        every { recipeDao.getRecipesByTexture("T2") } returns flowOf(entities)

        // When
        val result = repository.getRecipesByTexture("T2")

        // Then
        result.collect { recipes ->
            assertEquals(1, recipes.size)
            assertEquals("T2", recipes[0].textureLevel)
        }
    }

    // ==================== searchRecipes 测试 ====================

    @Test
    fun `searchRecipes should return matching recipes`() = runTest {
        // Given
        val entities = listOf(
            createTestRecipeEntity("1", "胡萝卜泥")
        )
        every { recipeDao.searchRecipes("胡萝卜") } returns flowOf(entities)

        // When
        val result = repository.searchRecipes("胡萝卜")

        // Then
        result.collect { recipes ->
            assertEquals(1, recipes.size)
            assertEquals("胡萝卜泥", recipes[0].name)
        }
    }

    @Test
    fun `searchRecipes should return empty list for no matches`() = runTest {
        // Given
        every { recipeDao.searchRecipes("nonexistent") } returns flowOf(emptyList())

        // When
        val result = repository.searchRecipes("nonexistent")

        // Then
        result.collect { recipes ->
            assertEquals(0, recipes.size)
        }
    }

    @Test
    fun `searchRecipes should handle empty query`() = runTest {
        // Given
        every { recipeDao.searchRecipes("") } returns flowOf(emptyList())

        // When
        val result = repository.searchRecipes("")

        // Then
        result.collect { recipes ->
            assertEquals(0, recipes.size)
        }
    }

    @Test
    fun `searchRecipes should handle partial match`() = runTest {
        // Given
        val entities = listOf(
            createTestRecipeEntity("1", "胡萝卜泥"),
            createTestRecipeEntity("2", "胡萝卜粥")
        )
        every { recipeDao.searchRecipes("胡萝卜") } returns flowOf(entities)

        // When
        val result = repository.searchRecipes("胡萝卜")

        // Then
        result.collect { recipes ->
            assertEquals(2, recipes.size)
        }
    }

    // ==================== 数据映射测试 ====================

    @Test
    fun `toModel should correctly parse JSON arrays`() = runTest {
        // Given
        val entity = RecipeEntity(
            id = "1",
            name = "测试食谱",
            suitableMonthMin = 6,
            suitableMonthMax = 8,
            textureLevel = "T1",
            mealType = "主食",
            sceneTags = "[\"早餐\",\"午餐\"]",
            ingredientsList = "[{\"name\":\"胡萝卜\",\"amount\":\"50g\"}]",
            steps = "[\"步骤1\",\"步骤2\"]",
            prepTime = 10,
            cookTime = 20,
            nutritionEstimate = "热量: 100kcal",
            allergenAlert = "无",
            sourceRating = "A"
        )
        coEvery { recipeDao.getRecipeById("1") } returns entity

        // When
        val result = repository.getRecipeById("1")

        // Then
        assertNotNull(result)
        assertEquals(2, result?.sceneTags?.size)
        assertEquals("早餐", result?.sceneTags?.get(0))
        assertEquals(2, result?.steps?.size)
        assertEquals(1, result?.ingredientsList?.size)
        assertEquals("胡萝卜", result?.ingredientsList?.get(0)?.name)
    }

    // ==================== 辅助方法 ====================

    private fun createTestRecipeEntity(
        id: String,
        name: String,
        suitableMonthMin: Int = 6,
        suitableMonthMax: Int = 12,
        textureLevel: String = "T1"
    ): RecipeEntity {
        return RecipeEntity(
            id = id,
            name = name,
            suitableMonthMin = suitableMonthMin,
            suitableMonthMax = suitableMonthMax,
            textureLevel = textureLevel,
            mealType = "主食",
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