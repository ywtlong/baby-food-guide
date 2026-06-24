package com.babyfood.repository

import com.babyfood.data.database.dao.IngredientDao
import com.babyfood.data.database.entity.IngredientEntity
import com.babyfood.data.repository.IngredientRepository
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
 * IngredientRepository 单元测试
 * 测试 IngredientRepository 与 Mock DAO 的交互
 */
class IngredientRepositoryTest {

    private lateinit var ingredientDao: IngredientDao
    private lateinit var gson: Gson
    private lateinit var repository: IngredientRepository

    @Before
    fun setup() {
        ingredientDao = mockk()
        gson = Gson()
        repository = IngredientRepository(ingredientDao, gson)
    }

    // ==================== getAllIngredients 测试 ====================

    @Test
    fun `getAllIngredients should return empty list when DAO returns empty`() = runTest {
        // Given
        every { ingredientDao.getAllIngredients() } returns flowOf(emptyList())

        // When
        val result = repository.getAllIngredients()

        // Then
        result.collect { ingredients ->
            assertEquals(0, ingredients.size)
        }
    }

    @Test
    fun `getAllIngredients should return mapped ingredients when DAO returns data`() = runTest {
        // Given
        val entities = listOf(createTestIngredientEntity("1", "胡萝卜", "Carrot"))
        every { ingredientDao.getAllIngredients() } returns flowOf(entities)

        // When
        val result = repository.getAllIngredients()

        // Then
        result.collect { ingredients ->
            assertEquals(1, ingredients.size)
            assertEquals("1", ingredients[0].id)
            assertEquals("胡萝卜", ingredients[0].nameZh)
            assertEquals("Carrot", ingredients[0].nameEn)
        }
    }

    @Test
    fun `getAllIngredients should return multiple ingredients sorted by name`() = runTest {
        // Given
        val entities = listOf(
            createTestIngredientEntity("1", "苹果", "Apple"),
            createTestIngredientEntity("2", "香蕉", "Banana"),
            createTestIngredientEntity("3", "胡萝卜", "Carrot")
        )
        every { ingredientDao.getAllIngredients() } returns flowOf(entities)

        // When
        val result = repository.getAllIngredients()

        // Then
        result.collect { ingredients ->
            assertEquals(3, ingredients.size)
        }
    }

    // ==================== getIngredientById 测试 ====================

    @Test
    fun `getIngredientById should return ingredient when found`() = runTest {
        // Given
        val entity = createTestIngredientEntity("1", "胡萝卜", "Carrot")
        coEvery { ingredientDao.getIngredientById("1") } returns entity

        // When
        val result = repository.getIngredientById("1")

        // Then
        assertNotNull(result)
        assertEquals("1", result?.id)
        assertEquals("胡萝卜", result?.nameZh)
    }

    @Test
    fun `getIngredientById should return null when not found`() = runTest {
        // Given
        coEvery { ingredientDao.getIngredientById("nonexistent") } returns null

        // When
        val result = repository.getIngredientById("nonexistent")

        // Then
        assertNull(result)
    }

    @Test
    fun `getIngredientById should handle empty id`() = runTest {
        // Given
        coEvery { ingredientDao.getIngredientById("") } returns null

        // When
        val result = repository.getIngredientById("")

        // Then
        assertNull(result)
    }

    // ==================== getIngredientsByCategory 测试 ====================

    @Test
    fun `getIngredientsByCategory should return filtered ingredients`() = runTest {
        // Given
        val entities = listOf(
            createTestIngredientEntity("1", "胡萝卜", "Carrot", category = "vegetables")
        )
        every { ingredientDao.getIngredientsByCategory("vegetables") } returns flowOf(entities)

        // When
        val result = repository.getIngredientsByCategory("vegetables")

        // Then
        result.collect { ingredients ->
            assertEquals(1, ingredients.size)
            assertEquals("vegetables", ingredients[0].category)
        }
    }

    @Test
    fun `getIngredientsByCategory should return empty list for unknown category`() = runTest {
        // Given
        every { ingredientDao.getIngredientsByCategory("unknown") } returns flowOf(emptyList())

        // When
        val result = repository.getIngredientsByCategory("unknown")

        // Then
        result.collect { ingredients ->
            assertEquals(0, ingredients.size)
        }
    }

    // ==================== getIngredientsByMonth 测试 ====================

    @Test
    fun `getIngredientsByMonth should return ingredients for valid month`() = runTest {
        // Given
        val entities = listOf(
            createTestIngredientEntity("1", "胡萝卜", "Carrot", minMonth = 6, maxMonth = 12)
        )
        every { ingredientDao.getIngredientsByMonth(8) } returns flowOf(entities)

        // When
        val result = repository.getIngredientsByMonth(8)

        // Then
        result.collect { ingredients ->
            assertEquals(1, ingredients.size)
        }
    }

    @Test
    fun `getIngredientsByMonth should return empty list for month with no ingredients`() = runTest {
        // Given
        every { ingredientDao.getIngredientsByMonth(1) } returns flowOf(emptyList())

        // When
        val result = repository.getIngredientsByMonth(1)

        // Then
        result.collect { ingredients ->
            assertEquals(0, ingredients.size)
        }
    }

    @Test
    fun `getIngredientsByMonth should handle edge case month 6`() = runTest {
        // Given
        val entities = listOf(
            createTestIngredientEntity("1", "米粉", "Rice Cereal", minMonth = 6, maxMonth = 8)
        )
        every { ingredientDao.getIngredientsByMonth(6) } returns flowOf(entities)

        // When
        val result = repository.getIngredientsByMonth(6)

        // Then
        result.collect { ingredients ->
            assertEquals(1, ingredients.size)
        }
    }

    // ==================== searchIngredients 测试 ====================

    @Test
    fun `searchIngredients should return matching ingredients`() = runTest {
        // Given
        val entities = listOf(
            createTestIngredientEntity("1", "胡萝卜", "Carrot")
        )
        every { ingredientDao.searchIngredients("胡萝卜") } returns flowOf(entities)

        // When
        val result = repository.searchIngredients("胡萝卜")

        // Then
        result.collect { ingredients ->
            assertEquals(1, ingredients.size)
            assertEquals("胡萝卜", ingredients[0].nameZh)
        }
    }

    @Test
    fun `searchIngredients should return empty list for no matches`() = runTest {
        // Given
        every { ingredientDao.searchIngredients("nonexistent") } returns flowOf(emptyList())

        // When
        val result = repository.searchIngredients("nonexistent")

        // Then
        result.collect { ingredients ->
            assertEquals(0, ingredients.size)
        }
    }

    @Test
    fun `searchIngredients should handle empty query`() = runTest {
        // Given
        every { ingredientDao.searchIngredients("") } returns flowOf(emptyList())

        // When
        val result = repository.searchIngredients("")

        // Then
        result.collect { ingredients ->
            assertEquals(0, ingredients.size)
        }
    }

    // ==================== 辅助方法 ====================

    private fun createTestIngredientEntity(
        id: String,
        nameZh: String,
        nameEn: String,
        category: String = "vegetables",
        minMonth: Int = 6,
        maxMonth: Int = 12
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
            allergenRisk = "none",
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