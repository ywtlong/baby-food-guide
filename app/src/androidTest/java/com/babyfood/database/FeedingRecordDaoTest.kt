package com.babyfood.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.babyfood.data.database.BabyFoodDatabase
import com.babyfood.data.database.dao.FeedingRecordDao
import com.babyfood.data.database.entity.FeedingRecordEntity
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
 * FeedingRecordDao 集成测试
 * 使用 Room 内存数据库测试 DAO 操作
 */
@RunWith(AndroidJUnit4::class)
class FeedingRecordDaoTest {

    private lateinit var database: BabyFoodDatabase
    private lateinit var feedingRecordDao: FeedingRecordDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            BabyFoodDatabase::class.java
        ).allowMainThreadQueries().build()
        feedingRecordDao = database.feedingRecordDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    // ==================== insert 测试 ====================

    @Test
    fun `insert should insert record and return id`() = runTest {
        // Given
        val record = createTestRecordEntity(babyId = 1, date = "2024-06-01")

        // When
        val id = feedingRecordDao.insert(record)

        // Then
        assertEquals(1L, id)
    }

    @Test
    fun `insert should auto-generate id`() = runTest {
        // Given
        val record1 = createTestRecordEntity(babyId = 1, date = "2024-06-01", id = 0)
        val record2 = createTestRecordEntity(babyId = 1, date = "2024-06-02", id = 0)

        // When
        val id1 = feedingRecordDao.insert(record1)
        val id2 = feedingRecordDao.insert(record2)

        // Then
        assertEquals(1L, id1)
        assertEquals(2L, id2)
    }

    @Test
    fun `insert should replace existing record on conflict`() = runTest {
        // Given
        val record1 = createTestRecordEntity(id = 1, babyId = 1, reaction = "normal")
        val record2 = createTestRecordEntity(id = 1, babyId = 1, reaction = "allergy") // Same ID

        // When
        feedingRecordDao.insert(record1)
        feedingRecordDao.insert(record2)
        val result = feedingRecordDao.getRecordById(1)

        // Then
        assertEquals("allergy", result?.reaction)
    }

    // ==================== getRecordsByBabyId 测试 ====================

    @Test
    fun `getRecordsByBabyId should return empty list when no records`() = runTest {
        // When
        val result = feedingRecordDao.getRecordsByBabyId(1).first()

        // Then
        assertEquals(0, result.size)
    }

    @Test
    fun `getRecordsByBabyId should return records for specific baby`() = runTest {
        // Given
        val records = listOf(
            createTestRecordEntity(babyId = 1, date = "2024-06-01"),
            createTestRecordEntity(babyId = 1, date = "2024-06-02"),
            createTestRecordEntity(babyId = 2, date = "2024-06-01")
        )
        records.forEach { feedingRecordDao.insert(it) }

        // When
        val result = feedingRecordDao.getRecordsByBabyId(1).first()

        // Then
        assertEquals(2, result.size)
        assertEquals(1L, result[0].babyId)
    }

    @Test
    fun `getRecordsByBabyId should return records sorted by date DESC`() = runTest {
        // Given
        val records = listOf(
            createTestRecordEntity(babyId = 1, date = "2024-06-01", createdAt = 1000L),
            createTestRecordEntity(babyId = 1, date = "2024-06-03", createdAt = 2000L),
            createTestRecordEntity(babyId = 1, date = "2024-06-02", createdAt = 1500L)
        )
        records.forEach { feedingRecordDao.insert(it) }

        // When
        val result = feedingRecordDao.getRecordsByBabyId(1).first()

        // Then
        assertEquals(3, result.size)
        assertEquals("2024-06-03", result[0].date) // Most recent first
        assertEquals("2024-06-02", result[1].date)
        assertEquals("2024-06-01", result[2].date)
    }

    // ==================== getRecordsByDate 测试 ====================

    @Test
    fun `getRecordsByDate should return records for specific date`() = runTest {
        // Given
        val records = listOf(
            createTestRecordEntity(babyId = 1, date = "2024-06-01"),
            createTestRecordEntity(babyId = 1, date = "2024-06-02"),
            createTestRecordEntity(babyId = 1, date = "2024-06-01")
        )
        records.forEach { feedingRecordDao.insert(it) }

        // When
        val result = feedingRecordDao.getRecordsByDate(1, "2024-06-01").first()

        // Then
        assertEquals(2, result.size)
        assertEquals("2024-06-01", result[0].date)
    }

    @Test
    fun `getRecordsByDate should return empty list for date with no records`() = runTest {
        // Given
        val record = createTestRecordEntity(babyId = 1, date = "2024-06-01")
        feedingRecordDao.insert(record)

        // When
        val result = feedingRecordDao.getRecordsByDate(1, "2024-06-02").first()

        // Then
        assertEquals(0, result.size)
    }

    @Test
    fun `getRecordsByDate should filter by babyId`() = runTest {
        // Given
        val records = listOf(
            createTestRecordEntity(babyId = 1, date = "2024-06-01"),
            createTestRecordEntity(babyId = 2, date = "2024-06-01")
        )
        records.forEach { feedingRecordDao.insert(it) }

        // When
        val result = feedingRecordDao.getRecordsByDate(1, "2024-06-01").first()

        // Then
        assertEquals(1, result.size)
        assertEquals(1L, result[0].babyId)
    }

    // ==================== getRecordById 测试 ====================

    @Test
    fun `getRecordById should return record when found`() = runTest {
        // Given
        val record = createTestRecordEntity(babyId = 1, date = "2024-06-01")
        val id = feedingRecordDao.insert(record)

        // When
        val result = feedingRecordDao.getRecordById(id)

        // Then
        assertNotNull(result)
        assertEquals(id, result?.id)
    }

    @Test
    fun `getRecordById should return null when not found`() = runTest {
        // When
        val result = feedingRecordDao.getRecordById(999)

        // Then
        assertNull(result)
    }

    // ==================== getReactionRecords 测试 ====================

    @Test
    fun `getReactionRecords should return records with non-normal reaction`() = runTest {
        // Given
        val records = listOf(
            createTestRecordEntity(babyId = 1, reaction = "normal"),
            createTestRecordEntity(babyId = 1, reaction = "allergy"),
            createTestRecordEntity(babyId = 1, reaction = "dislike"),
            createTestRecordEntity(babyId = 1, reaction = "normal")
        )
        records.forEach { feedingRecordDao.insert(it) }

        // When
        val result = feedingRecordDao.getReactionRecords(1).first()

        // Then
        assertEquals(2, result.size)
    }

    @Test
    fun `getReactionRecords should return empty list when all reactions are normal`() = runTest {
        // Given
        val records = listOf(
            createTestRecordEntity(babyId = 1, reaction = "normal"),
            createTestRecordEntity(babyId = 1, reaction = "normal")
        )
        records.forEach { feedingRecordDao.insert(it) }

        // When
        val result = feedingRecordDao.getReactionRecords(1).first()

        // Then
        assertEquals(0, result.size)
    }

    @Test
    fun `getReactionRecords should filter by babyId`() = runTest {
        // Given
        val records = listOf(
            createTestRecordEntity(babyId = 1, reaction = "allergy"),
            createTestRecordEntity(babyId = 2, reaction = "allergy")
        )
        records.forEach { feedingRecordDao.insert(it) }

        // When
        val result = feedingRecordDao.getReactionRecords(1).first()

        // Then
        assertEquals(1, result.size)
        assertEquals(1L, result[0].babyId)
    }

    // ==================== update 测试 ====================

    @Test
    fun `update should update existing record`() = runTest {
        // Given
        val record = createTestRecordEntity(babyId = 1, reaction = "normal")
        val id = feedingRecordDao.insert(record)
        val updatedRecord = createTestRecordEntity(id = id, babyId = 1, reaction = "allergy")

        // When
        feedingRecordDao.update(updatedRecord)
        val result = feedingRecordDao.getRecordById(id)

        // Then
        assertEquals("allergy", result?.reaction)
    }

    @Test
    fun `update should not create new record`() = runTest {
        // Given
        val record = createTestRecordEntity(babyId = 1)
        feedingRecordDao.insert(record)

        // When - Try to update non-existent record
        val nonExistentRecord = createTestRecordEntity(id = 999, babyId = 1)
        feedingRecordDao.update(nonExistentRecord)
        val result = feedingRecordDao.getRecordById(999)

        // Then
        assertNull(result)
    }

    // ==================== delete 测试 ====================

    @Test
    fun `delete should remove record`() = runTest {
        // Given
        val record = createTestRecordEntity(babyId = 1)
        val id = feedingRecordDao.insert(record)
        val insertedRecord = feedingRecordDao.getRecordById(id)!!

        // When
        feedingRecordDao.delete(insertedRecord)
        val result = feedingRecordDao.getRecordById(id)

        // Then
        assertNull(result)
    }

    @Test
    fun `delete should not affect other records`() = runTest {
        // Given
        val record1 = createTestRecordEntity(babyId = 1, date = "2024-06-01")
        val record2 = createTestRecordEntity(babyId = 1, date = "2024-06-02")
        val id1 = feedingRecordDao.insert(record1)
        feedingRecordDao.insert(record2)
        val toDelete = feedingRecordDao.getRecordById(id1)!!

        // When
        feedingRecordDao.delete(toDelete)
        val result = feedingRecordDao.getRecordsByBabyId(1).first()

        // Then
        assertEquals(1, result.size)
    }

    // ==================== deleteAllByBabyId 测试 ====================

    @Test
    fun `deleteAllByBabyId should delete all records for a baby`() = runTest {
        // Given
        val records = listOf(
            createTestRecordEntity(babyId = 1, date = "2024-06-01"),
            createTestRecordEntity(babyId = 1, date = "2024-06-02"),
            createTestRecordEntity(babyId = 2, date = "2024-06-01")
        )
        records.forEach { feedingRecordDao.insert(it) }

        // When
        feedingRecordDao.deleteAllByBabyId(1)
        val result1 = feedingRecordDao.getRecordsByBabyId(1).first()
        val result2 = feedingRecordDao.getRecordsByBabyId(2).first()

        // Then
        assertEquals(0, result1.size)
        assertEquals(1, result2.size) // Baby 2's records remain
    }

    @Test
    fun `deleteAllByBabyId should handle non-existent babyId`() = runTest {
        // Given
        val record = createTestRecordEntity(babyId = 1)
        feedingRecordDao.insert(record)

        // When - Delete for non-existent baby
        feedingRecordDao.deleteAllByBabyId(999)
        val result = feedingRecordDao.getRecordsByBabyId(1).first()

        // Then
        assertEquals(1, result.size) // No change
    }

    // ==================== 边界情况测试 ====================

    @Test
    fun `should handle nullable fields correctly`() = runTest {
        // Given
        val record = FeedingRecordEntity(
            id = 0,
            babyId = 1,
            date = "2024-06-01",
            ingredientId = null,
            recipeId = null,
            reaction = "normal",
            reactionDetail = null,
            photoPath = null,
            notes = null,
            createdAt = System.currentTimeMillis()
        )

        // When
        val id = feedingRecordDao.insert(record)
        val result = feedingRecordDao.getRecordById(id)

        // Then
        assertNotNull(result)
        assertNull(result?.ingredientId)
        assertNull(result?.recipeId)
        assertNull(result?.reactionDetail)
        assertNull(result?.photoPath)
        assertNull(result?.notes)
    }

    @Test
    fun `should handle ingredient and recipe references`() = runTest {
        // Given
        val recordWithIngredient = createTestRecordEntity(
            babyId = 1,
            ingredientId = "ingredient-1",
            recipeId = null
        )
        val recordWithRecipe = createTestRecordEntity(
            babyId = 1,
            ingredientId = null,
            recipeId = "recipe-1"
        )

        // When
        feedingRecordDao.insert(recordWithIngredient)
        feedingRecordDao.insert(recordWithRecipe)
        val result = feedingRecordDao.getRecordsByBabyId(1).first()

        // Then
        assertEquals(2, result.size)
        assertEquals("ingredient-1", result[0].ingredientId)
        assertEquals("recipe-1", result[1].recipeId)
    }

    @Test
    fun `should handle reaction types correctly`() = runTest {
        // Given
        val reactions = listOf("normal", "allergy", "dislike", "like", "neutral")
        val records = reactions.map { reaction ->
            createTestRecordEntity(babyId = 1, reaction = reaction)
        }

        // When
        records.forEach { feedingRecordDao.insert(it) }
        val result = feedingRecordDao.getRecordsByBabyId(1).first()

        // Then
        assertEquals(5, result.size)
    }

    // ==================== 辅助方法 ====================

    private fun createTestRecordEntity(
        id: Long = 0,
        babyId: Long = 1,
        date: String = "2024-06-01",
        ingredientId: String? = null,
        recipeId: String? = null,
        reaction: String = "normal",
        reactionDetail: String? = null,
        photoPath: String? = null,
        notes: String? = null,
        createdAt: Long = System.currentTimeMillis()
    ): FeedingRecordEntity {
        return FeedingRecordEntity(
            id = id,
            babyId = babyId,
            date = date,
            ingredientId = ingredientId,
            recipeId = recipeId,
            reaction = reaction,
            reactionDetail = reactionDetail,
            photoPath = photoPath,
            notes = notes,
            createdAt = createdAt
        )
    }
}