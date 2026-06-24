package com.babyfood.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.babyfood.data.database.entity.BabyProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BabyProfileDao {
    @Query("SELECT * FROM baby_profiles ORDER BY created_at DESC")
    fun getAllProfiles(): Flow<List<BabyProfileEntity>>

    @Query("SELECT * FROM baby_profiles WHERE id = :id")
    suspend fun getProfileById(id: Long): BabyProfileEntity?

    @Query("SELECT * FROM baby_profiles LIMIT 1")
    suspend fun getFirstProfile(): BabyProfileEntity?

    @Query("SELECT * FROM baby_profiles LIMIT 1")
    fun getFirstProfileFlow(): Flow<BabyProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: BabyProfileEntity): Long

    @Update
    suspend fun update(profile: BabyProfileEntity)

    @Query("DELETE FROM baby_profiles WHERE id = :id")
    suspend fun deleteById(id: Long)
}
