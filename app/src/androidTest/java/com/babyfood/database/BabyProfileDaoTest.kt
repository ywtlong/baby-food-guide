package com.babyfood.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.babyfood.data.database.BabyFoodDatabase
import com.babyfood.data.database.dao.BabyProfileDao
import com.babyfood.data.database.entity.BabyProfileEntity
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
 * BabyProfileDao 集成测试
 * 使用 Room 内存数据库测试 DAO 操作
 */
@RunWith(AndroidJUnit4::class)
class BabyProfileDaoTest {

    private lateinit var database: BabyFoodDatabase
    private lateinit var babyProfileDao: BabyProfileDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            BabyFoodDatabase::class.java
        ).allowMainThreadQueries().build()
        babyProfileDao = database.babyProfileDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    // ==================== insert 测试 ====================

    @Test
    fun `insert should insert profile and return id`() = runTest {
        // Given
        val profile = createTestProfileEntity(name = "小明")

        // When
        val id = babyProfileDao.insert(profile)

        // Then
        assertEquals(1L, id)
    }

    @Test
    fun `insert should auto-generate id`() = runTest {
        // Given
        val profile1 = createTestProfileEntity(name = "小明", id = 0)
        val profile2 = createTestProfileEntity(name = "小红", id = 0)

        // When
        val id1 = babyProfileDao.insert(profile1)
        val id2 = babyProfileDao.insert(profile2)

        // Then
        assertEquals(1L, id1)
        assertEquals(2L, id2)
    }

    @Test
    fun `insert should replace existing profile on conflict`() = runTest {
        // Given
        val profile1 = createTestProfileEntity(id = 1, name = "小明")
        val profile2 = createTestProfileEntity(id = 1, name = "小红") // Same ID

        // When
        babyProfileDao.insert(profile1)
        babyProfileDao.insert(profile2)
        val result = babyProfileDao.getProfileById(1)

        // Then
        assertEquals("小红", result?.name)
    }

    // ==================== getAllProfiles 测试 ====================

    @Test
    fun `getAllProfiles should return empty list when no data`() = runTest {
        // When
        val result = babyProfileDao.getAllProfiles().first()

        // Then
        assertEquals(0, result.size)
    }

    @Test
    fun `getAllProfiles should return all profiles sorted by created_at DESC`() = runTest {
        // Given
        val profile1 = createTestProfileEntity(name = "小明", createdAt = 1000L)
        val profile2 = createTestProfileEntity(name = "小红", createdAt = 2000L)
        val profile3 = createTestProfileEntity(name = "小华", createdAt = 1500L)
        babyProfileDao.insert(profile1)
        babyProfileDao.insert(profile2)
        babyProfileDao.insert(profile3)

        // When
        val result = babyProfileDao.getAllProfiles().first()

        // Then
        assertEquals(3, result.size)
        assertEquals("小红", result[0].name) // Most recent first
        assertEquals("小华", result[1].name)
        assertEquals("小明", result[2].name)
    }

    // ==================== getProfileById 测试 ====================

    @Test
    fun `getProfileById should return profile when found`() = runTest {
        // Given
        val profile = createTestProfileEntity(id = 1, name = "小明")
        babyProfileDao.insert(profile)

        // When
        val result = babyProfileDao.getProfileById(1)

        // Then
        assertNotNull(result)
        assertEquals(1L, result?.id)
        assertEquals("小明", result?.name)
    }

    @Test
    fun `getProfileById should return null when not found`() = runTest {
        // When
        val result = babyProfileDao.getProfileById(999)

        // Then
        assertNull(result)
    }

    // ==================== getFirstProfile 测试 ====================

    @Test
    fun `getFirstProfile should return null when no profiles`() = runTest {
        // When
        val result = babyProfileDao.getFirstProfile()

        // Then
        assertNull(result)
    }

    @Test
    fun `getFirstProfile should return first profile when exists`() = runTest {
        // Given
        val profile = createTestProfileEntity(name = "小明")
        babyProfileDao.insert(profile)

        // When
        val result = babyProfileDao.getFirstProfile()

        // Then
        assertNotNull(result)
        assertEquals("小明", result?.name)
    }

    @Test
    fun `getFirstProfile should return first inserted profile`() = runTest {
        // Given
        val profile1 = createTestProfileEntity(name = "小明")
        val profile2 = createTestProfileEntity(name = "小红")
        babyProfileDao.insert(profile1)
        babyProfileDao.insert(profile2)

        // When
        val result = babyProfileDao.getFirstProfile()

        // Then
        assertNotNull(result)
        // Returns the first one (by insertion order, which is id order)
        assertEquals("小明", result?.name)
    }

    // ==================== getFirstProfileFlow 测试 ====================

    @Test
    fun `getFirstProfileFlow should return null when no profiles`() = runTest {
        // When
        val result = babyProfileDao.getFirstProfileFlow().first()

        // Then
        assertNull(result)
    }

    @Test
    fun `getFirstProfileFlow should return first profile`() = runTest {
        // Given
        val profile = createTestProfileEntity(name = "小明")
        babyProfileDao.insert(profile)

        // When
        val result = babyProfileDao.getFirstProfileFlow().first()

        // Then
        assertNotNull(result)
        assertEquals("小明", result?.name)
    }

    // ==================== update 测试 ====================

    @Test
    fun `update should update existing profile`() = runTest {
        // Given
        val profile = createTestProfileEntity(name = "小明")
        val id = babyProfileDao.insert(profile)
        val updatedProfile = createTestProfileEntity(id = id, name = "小明更新", updatedAt = System.currentTimeMillis())

        // When
        babyProfileDao.update(updatedProfile)
        val result = babyProfileDao.getProfileById(id)

        // Then
        assertEquals("小明更新", result?.name)
    }

    @Test
    fun `update should not create new profile`() = runTest {
        // Given
        val profile = createTestProfileEntity(name = "小明")
        babyProfileDao.insert(profile)

        // When - Try to update a non-existent profile
        val nonExistentProfile = createTestProfileEntity(id = 999, name = "不存在")
        babyProfileDao.update(nonExistentProfile)
        val result = babyProfileDao.getProfileById(999)

        // Then
        assertNull(result) // Update doesn't create new entries
    }

    @Test
    fun `update should preserve id`() = runTest {
        // Given
        val profile = createTestProfileEntity(name = "小明")
        val id = babyProfileDao.insert(profile)
        val updatedProfile = createTestProfileEntity(id = id, name = "小红")

        // When
        babyProfileDao.update(updatedProfile)
        val result = babyProfileDao.getProfileById(id)

        // Then
        assertEquals(id, result?.id)
    }

    // ==================== deleteById 测试 ====================

    @Test
    fun `deleteById should delete profile`() = runTest {
        // Given
        val profile = createTestProfileEntity(name = "小明")
        val id = babyProfileDao.insert(profile)

        // When
        babyProfileDao.deleteById(id)
        val result = babyProfileDao.getProfileById(id)

        // Then
        assertNull(result)
    }

    @Test
    fun `deleteById should not affect other profiles`() = runTest {
        // Given
        val profile1 = createTestProfileEntity(name = "小明")
        val profile2 = createTestProfileEntity(name = "小红")
        val id1 = babyProfileDao.insert(profile1)
        val id2 = babyProfileDao.insert(profile2)

        // When
        babyProfileDao.deleteById(id1)
        val result = babyProfileDao.getAllProfiles().first()

        // Then
        assertEquals(1, result.size)
        assertEquals("小红", result[0].name)
    }

    @Test
    fun `deleteById should handle non-existent id`() = runTest {
        // Given
        val profile = createTestProfileEntity(name = "小明")
        babyProfileDao.insert(profile)

        // When - Delete non-existent id
        babyProfileDao.deleteById(999)
        val result = babyProfileDao.getAllProfiles().first()

        // Then
        assertEquals(1, result.size) // No change
    }

    // ==================== 边界情况测试 ====================

    @Test
    fun `should handle gender values correctly`() = runTest {
        // Given - Gender: 0 for male, 1 for female
        val maleProfile = createTestProfileEntity(name = "小明", gender = 0)
        val femaleProfile = createTestProfileEntity(name = "小红", gender = 1)

        // When
        babyProfileDao.insert(maleProfile)
        babyProfileDao.insert(femaleProfile)
        val result = babyProfileDao.getAllProfiles().first()

        // Then
        assertEquals(0, result[0].gender)
        assertEquals(1, result[1].gender)
    }

    @Test
    fun `should handle birth date format correctly`() = runTest {
        // Given
        val profile = createTestProfileEntity(name = "小明", birthDate = "2024-01-15")

        // When
        babyProfileDao.insert(profile)
        val result = babyProfileDao.getFirstProfile()

        // Then
        assertEquals("2024-01-15", result?.birthDate)
    }

    // ==================== 辅助方法 ====================

    private fun createTestProfileEntity(
        id: Long = 0,
        name: String = "测试宝宝",
        birthDate: String = "2024-06-01",
        gender: Int = 0,
        createdAt: Long = System.currentTimeMillis(),
        updatedAt: Long = System.currentTimeMillis()
    ): BabyProfileEntity {
        return BabyProfileEntity(
            id = id,
            name = name,
            birthDate = birthDate,
            gender = gender,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}