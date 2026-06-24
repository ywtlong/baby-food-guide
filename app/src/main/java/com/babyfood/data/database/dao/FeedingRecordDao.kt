package com.babyfood.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.babyfood.data.database.entity.FeedingRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedingRecordDao {
    @Query("SELECT * FROM feeding_records WHERE baby_id = :babyId ORDER BY date DESC, created_at DESC")
    fun getRecordsByBabyId(babyId: Long): Flow<List<FeedingRecordEntity>>

    @Query("SELECT * FROM feeding_records WHERE baby_id = :babyId AND date = :date ORDER BY created_at DESC")
    fun getRecordsByDate(babyId: Long, date: String): Flow<List<FeedingRecordEntity>>

    @Query("SELECT * FROM feeding_records WHERE id = :id")
    suspend fun getRecordById(id: Long): FeedingRecordEntity?

    @Query("SELECT * FROM feeding_records WHERE baby_id = :babyId AND reaction != 'normal' ORDER BY date DESC")
    fun getReactionRecords(babyId: Long): Flow<List<FeedingRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: FeedingRecordEntity): Long

    @Update
    suspend fun update(record: FeedingRecordEntity)

    @Delete
    suspend fun delete(record: FeedingRecordEntity)

    @Query("DELETE FROM feeding_records WHERE baby_id = :babyId")
    suspend fun deleteAllByBabyId(babyId: Long)
}
